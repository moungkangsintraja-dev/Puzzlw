package com.example.data.repository

import android.util.Log
import com.example.data.curated.LiteraryCuratedCatalog
import com.example.data.model.DictionaryEntry
import com.example.data.model.DictionaryMeaning
import com.example.data.model.RhymeCategory
import com.example.data.model.RhymeSearchResult
import com.example.data.model.RhymeWord
import com.example.data.model.RichTextCodec
import com.example.data.remote.DatamuseApi
import com.example.data.remote.DictionaryApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

private const val TAG = "WordCompanionRepo"

class WordCompanionRepository(
    private val aiRepository: AiLiteraryRepository
) {
    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val dictionaryApi: DictionaryApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.dictionaryapi.dev/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(DictionaryApi::class.java)
    }

    private val datamuseApi: DatamuseApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.datamuse.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(DatamuseApi::class.java)
    }

    suspend fun lookupDictionary(rawWord: String, enrichWithAi: Boolean = true): Result<DictionaryEntry> {
        val word = rawWord.trim().lowercase().replace(Regex("[^a-z'-]"), "")
        if (word.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter an English word to look up."))
        }

        // Check curated rare lexicon first for instant baseline
        val curatedMatch = LiteraryCuratedCatalog.rareWords.find { it.word.equals(word, ignoreCase = true) }

        val apiEntry: DictionaryEntry? = try {
            val responses = dictionaryApi.lookupWord(word)
            val first = responses.firstOrNull()
            if (first != null) {
                val phonetic = first.phonetic?.takeIf { it.isNotBlank() }
                    ?: first.phonetics.firstNotNullOfOrNull { it.text?.takeIf { t -> t.isNotBlank() } }
                    ?: ""
                val meanings = first.meanings.map { m ->
                    val defs = m.definitions.mapNotNull { it.definition }.take(5)
                    val examples = m.definitions.mapNotNull { it.example?.takeIf { ex -> ex.isNotBlank() } }.take(3)
                    val syns = (m.synonyms + m.definitions.flatMap { it.synonyms }).distinct().take(12)
                    val ants = (m.antonyms + m.definitions.flatMap { it.antonyms }).distinct().take(10)
                    DictionaryMeaning(
                        partOfSpeech = m.partOfSpeech ?: "word",
                        definitions = defs,
                        examples = examples,
                        synonyms = syns,
                        antonyms = ants
                    )
                }
                DictionaryEntry(
                    word = first.word ?: word,
                    phonetic = phonetic,
                    etymology = first.origin.orEmpty(),
                    meanings = meanings,
                    sourceNote = "Free Dictionary API"
                )
            } else null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Dictionary API lookup failed for '$word': ${e.message}")
            null
        }

        val baseline = apiEntry ?: curatedMatch?.let {
            DictionaryEntry(
                word = it.word,
                phonetic = it.phonetic,
                etymology = it.etymology,
                meanings = listOf(
                    DictionaryMeaning(
                        partOfSpeech = it.partOfSpeech,
                        definitions = listOf(it.definition),
                        examples = listOf(it.literaryExample),
                        synonyms = emptyList(),
                        antonyms = emptyList()
                    )
                ),
                literaryUsage = it.literaryExample,
                sourceNote = "Sintraverse Curated Lexicon"
            )
        }

        if (enrichWithAi) {
            val aiResult = aiRepository.enrichDictionaryWord(word, baseline)
            if (aiResult.isSuccess) {
                val enriched = aiResult.getOrThrow()
                return Result.success(
                    enriched.copy(
                        sourceNote = if (apiEntry != null) {
                            "Free Dictionary API + Literary AI Depth"
                        } else {
                            enriched.sourceNote.ifBlank { "Literary AI Lexicon" }
                        }
                    )
                )
            }
        }

        return if (baseline != null) {
            Result.success(baseline)
        } else {
            Result.failure(IllegalStateException("Could not find \"$word\" right now. Check your connection and try again."))
        }
    }

    suspend fun findRhymes(rawWord: String, includeAiEnrichment: Boolean = true): Result<RhymeSearchResult> =
        coroutineScope {
            val word = rawWord.trim().lowercase().replace(Regex("[^a-z'-]"), "")
            if (word.isBlank()) {
                return@coroutineScope Result.failure(IllegalArgumentException("Enter a word to explore rhymes."))
            }

            val perfectDeferred = async {
                runCatching { datamuseApi.getPerfectRhymes(word) }.getOrElse { emptyList() }
            }
            val nearDeferred = async {
                runCatching { datamuseApi.getNearRhymes(word) }.getOrElse { emptyList() }
            }
            val soundsDeferred = async {
                runCatching { datamuseApi.getSoundsLike(word) }.getOrElse { emptyList() }
            }
            val consonantDeferred = async {
                runCatching { datamuseApi.getConsonantMatches(word) }.getOrElse { emptyList() }
            }
            val aiDeferred = if (includeAiEnrichment) {
                async { aiRepository.generatePoeticRhymes(word).getOrNull() }
            } else null

            val perfect = perfectDeferred.await()
            val near = nearDeferred.await()
            val soundsLike = soundsDeferred.await()
            val consonants = consonantDeferred.await()
            val aiResult = aiDeferred?.await()

            val combined = mutableListOf<RhymeWord>()

            perfect.forEach { dto ->
                val syl = dto.numSyllables ?: RichTextCodec.countSyllablesInWord(dto.word).coerceAtLeast(1)
                combined.add(RhymeWord(dto.word, syl, RhymeCategory.PERFECT, "Exact rhyme"))
                combined.add(RhymeWord(dto.word, syl, RhymeCategory.END, "Line-end cadence"))
                if (syl >= 2) {
                    combined.add(RhymeWord(dto.word, syl, RhymeCategory.MULTISYLLABIC, "$syl syllables"))
                }
            }

            near.forEach { dto ->
                val syl = dto.numSyllables ?: RichTextCodec.countSyllablesInWord(dto.word).coerceAtLeast(1)
                combined.add(RhymeWord(dto.word, syl, RhymeCategory.NEAR, "Slant / near echo"))
            }

            consonants.forEach { dto ->
                val syl = dto.numSyllables ?: RichTextCodec.countSyllablesInWord(dto.word).coerceAtLeast(1)
                combined.add(RhymeWord(dto.word, syl, RhymeCategory.CONSONANCE, "Consonant spine"))
            }

            if (aiResult != null) {
                combined.addAll(aiResult.rhymes)
            }

            val deduped = combined
                .filter { !it.word.equals(word, ignoreCase = true) }
                .distinctBy { "${it.category.name}:${it.word.lowercase()}" }

            val similarSounds = soundsLike
                .map { it.word }
                .filter { !it.equals(word, ignoreCase = true) }
                .distinct()
                .take(16)

            if (deduped.isEmpty() && similarSounds.isEmpty()) {
                Result.failure(IllegalStateException("No rhymes retrieved for \"$word\". Check your internet connection."))
            } else {
                Result.success(
                    RhymeSearchResult(
                        targetWord = word,
                        rhymes = deduped,
                        suggestedPhrases = aiResult?.suggestedPhrases.orEmpty(),
                        similarSoundWords = similarSounds,
                        isAiEnriched = aiResult != null
                    )
                )
            }
        }
}
