package com.example.data.repository

import android.util.Log
import com.example.data.model.BeatDecision
import com.example.data.model.CharacterProfile
import com.example.data.model.DictionaryEntry
import com.example.data.model.DictionaryMeaning
import com.example.data.model.EditingMode
import com.example.data.model.GrammarAnalysisResult
import com.example.data.model.GrammarSuggestion
import com.example.data.model.PlotBeat
import com.example.data.model.PlotOutline
import com.example.data.model.PoemAnalysisResult
import com.example.data.model.RepetitiveWordHint
import com.example.data.model.RhymeCategory
import com.example.data.model.RhymeSearchResult
import com.example.data.model.RhymeWord
import com.example.data.model.RichTextCodec
import com.example.data.model.SuggestionDecision
import com.example.data.model.WeakExpressionHint
import com.example.data.model.WorldLore
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private const val TAG = "AiLiteraryRepository"
private const val GEMINI_MODEL = "gemini-3.8-flash"
private const val AI_TIMEOUT_MS = 60_000L

class AiLiteraryRepository {

    // 1. Grammar & Literary Editing Schema
    private val grammarSchema = Schema.obj(
        properties = mapOf(
            "editorialOverview" to Schema.string("Brief encouraging summary of the piece's strengths and editorial direction"),
            "readabilityNote" to Schema.string("Assessment of clarity, pacing, and readability"),
            "voicePreservationNote" to Schema.string("Note on how the author's unique voice and emotional cadence are preserved"),
            "suggestions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "category" to Schema.string("Grammar, Spelling, Punctuation, Structure, Vocabulary, Clarity, or Literary Style"),
                        "originalSnippet" to Schema.string("Exact short excerpt from the user's text to refine"),
                        "suggestedReplacement" to Schema.string("Optional improved phrasing preserving voice"),
                        "explanation" to Schema.string("Clear literary explanation of why this refinement helps")
                    )
                ),
                description = "Individual optional suggestions for the writer to accept or reject"
            ),
            "repetitiveWords" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "word" to Schema.string("Repeated word"),
                        "count" to Schema.integer("Approximate occurrences"),
                        "alternatives" to Schema.array(Schema.string(), "Nuanced literary synonyms")
                    )
                )
            ),
            "weakExpressions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "original" to Schema.string("Weak verb, adverb-heavy phrase, or redundant adjective"),
                        "reason" to Schema.string("Why it weakens impact"),
                        "strongerOptions" to Schema.array(Schema.string(), "Stronger evocative alternatives")
                    )
                )
            )
        )
    )

    // 2. Plot Outline Schema
    private val plotSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Evocative working title for the story"),
            "logline" to Schema.string("Compelling one-to-two sentence premise"),
            "voiceNote" to Schema.string("Advice on preserving the writer's distinctive tone and creative control"),
            "beats" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "actLabel" to Schema.string("Act or structural stage, e.g. Act I — Inciting Spark"),
                        "title" to Schema.string("Beat title"),
                        "description" to Schema.string("Rich optional scene beat description"),
                        "thematicTie" to Schema.string("How this beat deepens the requested themes")
                    )
                ),
                description = "6 to 8 optional multi-point plot beats"
            )
        )
    )

    // 3. Character Profile Schema
    private val characterSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string("Character full name"),
            "role" to Schema.string("Narrative role"),
            "archetype" to Schema.string("Literary archetype or nuance"),
            "coreMotivation" to Schema.string("Deepest desire driving decisions"),
            "internalConflict" to Schema.string("Central moral or emotional flaw or contradiction"),
            "backstory" to Schema.string("Formative history"),
            "voiceAndMannerisms" to Schema.string("Speech cadence, physical habits, and diction"),
            "keyRelationships" to Schema.array(Schema.string(), "3 to 4 compelling relational tensions")
        )
    )

    // 4. World-Building Schema
    private val worldSchema = Schema.obj(
        properties = mapOf(
            "realmName" to Schema.string("Name of the world, city, or setting"),
            "eraAndAtmosphere" to Schema.string("Historical or speculative era and atmospheric mood"),
            "sensoryPalette" to Schema.string("Sights, sounds, scents, textures, and light"),
            "culturalAndSocialRules" to Schema.array(Schema.string(), "4 to 5 customs, taboos, or social structures"),
            "magicOrSystemNotes" to Schema.string("Rules, metaphysics, technology, or institutional power"),
            "loreHooks" to Schema.array(Schema.string(), "3 to 4 intriguing unresolved mysteries or story hooks")
        )
    )

    // 5. Literary Dictionary Enrichment Schema
    private val dictionaryEnrichSchema = Schema.obj(
        properties = mapOf(
            "phonetic" to Schema.string("IPA phonetic transcription"),
            "etymology" to Schema.string("Word origins and historical root development"),
            "formalUsage" to Schema.string("How the word functions in formal/academic prose"),
            "informalUsage" to Schema.string("Colloquial or everyday nuance"),
            "literaryUsage" to Schema.string("Poetic, figurative, or classical literary resonance"),
            "fallbackPartOfSpeech" to Schema.string("Part of speech"),
            "fallbackDefinition" to Schema.string("Accurate definition"),
            "fallbackExample" to Schema.string("Literary example sentence"),
            "synonyms" to Schema.array(Schema.string(), "Nuanced synonyms"),
            "antonyms" to Schema.array(Schema.string(), "Nuanced antonyms")
        )
    )

    // 6. Advanced Poet's Rhyme Schema
    private val rhymeSchema = Schema.obj(
        properties = mapOf(
            "feminineRhymes" to Schema.array(Schema.string(), "Stressed + unstressed rhymes"),
            "masculineRhymes" to Schema.array(Schema.string(), "Final stressed syllable rhymes"),
            "eyeRhymes" to Schema.array(Schema.string(), "Words spelled similarly but pronounced differently"),
            "assonance" to Schema.array(Schema.string(), "Words sharing prominent internal vowel sound"),
            "consonance" to Schema.array(Schema.string(), "Words echoing consonant structure"),
            "rareAndArchaic" to Schema.array(Schema.string(), "Classical, poetic, or archaic rhyming vocabulary"),
            "multisyllabic" to Schema.array(Schema.string(), "Rich multisyllabic rhymes"),
            "suggestedPhrases" to Schema.array(Schema.string(), "4 to 6 poetic phrases or half-lines incorporating rhymes")
        )
    )

    // 7. Poem Structure Schema
    private val poemAnalysisSchema = Schema.obj(
        properties = mapOf(
            "rhymeScheme" to Schema.string("Detected rhyme scheme pattern, e.g., ABAB CDCD or Free Verse"),
            "meterAssessment" to Schema.string("Metrical cadence analysis"),
            "detectedDevices" to Schema.array(Schema.string(), "Literary devices present in the poem"),
            "structuralNotes" to Schema.string("Constructive appreciation and rhythmic observations")
        )
    )

    private val grammarModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = grammarSchema
                temperature = 0.4f
            }
        )
    }

    private val plotModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = plotSchema
                temperature = 0.8f
            }
        )
    }

    private val characterModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = characterSchema
                temperature = 0.8f
            }
        )
    }

    private val worldModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = worldSchema
                temperature = 0.8f
            }
        )
    }

    private val dictionaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = dictionaryEnrichSchema
                temperature = 0.3f
            }
        )
    }

    private val rhymeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = rhymeSchema
                temperature = 0.6f
            }
        )
    }

    private val poemModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = poemAnalysisSchema
                temperature = 0.4f
            }
        )
    }

    suspend fun analyzeGrammar(text: String, mode: EditingMode): Result<GrammarAnalysisResult> {
        if (text.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter or import text before analyzing."))
        }
        val prompt = """
            You are a distinguished literary editor inside Sintraverse.
            Editing Mode: ${mode.title} — ${mode.description}.

            Analyze the author's text carefully while STRICTLY preserving their personal voice, emotional tone, and creative intent.
            Detect grammatical errors, spelling mistakes, punctuation issues, awkward phrasing, repetitive words, weak verbs, and unnecessary adjectives.
            Make sure every `originalSnippet` appears verbatim in the input text so the author can accept or reject each suggestion individually.

            Author's Text:
            \"\"\"
            ${text.take(12_000)}
            \"\"\"
        """.trimIndent()

        return runAiCall("Grammar analysis") {
            val response = withTimeout(AI_TIMEOUT_MS) { grammarModel.generateContent(prompt) }
            val json = JSONObject(response.text ?: throw IllegalStateException("Model returned an empty response."))

            val suggestionsArr = json.optJSONArray("suggestions") ?: JSONArray()
            val suggestions = buildList {
                for (i in 0 until suggestionsArr.length()) {
                    val o = suggestionsArr.getJSONObject(i)
                    add(
                        GrammarSuggestion(
                            id = UUID.randomUUID().toString(),
                            category = o.optString("category", "Style"),
                            originalSnippet = o.optString("originalSnippet", ""),
                            suggestedReplacement = o.optString("suggestedReplacement", ""),
                            explanation = o.optString("explanation", ""),
                            decision = SuggestionDecision.PENDING
                        )
                    )
                }
            }.filter { it.originalSnippet.isNotBlank() && it.suggestedReplacement.isNotBlank() }

            val repArr = json.optJSONArray("repetitiveWords") ?: JSONArray()
            val repetitive = buildList {
                for (i in 0 until repArr.length()) {
                    val o = repArr.getJSONObject(i)
                    add(
                        RepetitiveWordHint(
                            word = o.optString("word", ""),
                            count = o.optInt("count", 2),
                            alternatives = o.optJSONArray("alternatives").toStringList()
                        )
                    )
                }
            }.filter { it.word.isNotBlank() }

            val weakArr = json.optJSONArray("weakExpressions") ?: JSONArray()
            val weak = buildList {
                for (i in 0 until weakArr.length()) {
                    val o = weakArr.getJSONObject(i)
                    add(
                        WeakExpressionHint(
                            original = o.optString("original", ""),
                            reason = o.optString("reason", ""),
                            strongerOptions = o.optJSONArray("strongerOptions").toStringList()
                        )
                    )
                }
            }.filter { it.original.isNotBlank() }

            GrammarAnalysisResult(
                editorialOverview = json.optString("editorialOverview", ""),
                readabilityNote = json.optString("readabilityNote", ""),
                voicePreservationNote = json.optString("voicePreservationNote", ""),
                suggestions = suggestions,
                repetitiveWords = repetitive,
                weakExpressions = weak
            )
        }
    }

    suspend fun generatePlotOutline(
        genre: String,
        themes: List<String>,
        premise: String,
        formatLabel: String
    ): Result<PlotOutline> {
        val safeGenre = genre.ifBlank { "Literary Fiction" }
        val themeText = if (themes.isEmpty()) "Memory, Transformation" else themes.joinToString(", ")
        val prompt = """
            You are a master literary story architect inside Sintraverse.
            Generate an optional, inspiring multi-point plot outline for an author.
            Genre: $safeGenre
            Key Themes: $themeText
            Format: $formatLabel
            Author's Seed Premise / Voice Notes: ${premise.ifBlank { "Open to original literary exploration" }}

            Present 6 to 8 distinct, vivid plot beats across structural acts (Inciting Spark, Rising Complication, Midpoint Reversal, Crisis, Climax, Resolution).
            Treat every beat as an optional creative suggestion that preserves the author's creative sovereignty.
        """.trimIndent()

        return runAiCall("Plot outline generation") {
            val response = withTimeout(AI_TIMEOUT_MS) { plotModel.generateContent(prompt) }
            val json = JSONObject(response.text ?: throw IllegalStateException("Model returned an empty response."))
            val beatsArr = json.optJSONArray("beats") ?: JSONArray()
            val beats = buildList {
                for (i in 0 until beatsArr.length()) {
                    val o = beatsArr.getJSONObject(i)
                    add(
                        PlotBeat(
                            id = UUID.randomUUID().toString(),
                            actLabel = o.optString("actLabel", "Beat ${i + 1}"),
                            title = o.optString("title", "Untitled Beat"),
                            description = o.optString("description", ""),
                            thematicTie = o.optString("thematicTie", ""),
                            decision = BeatDecision.SUGGESTED
                        )
                    )
                }
            }
            PlotOutline(
                title = json.optString("title", "Untitled Outline"),
                genre = safeGenre,
                themes = themes.ifEmpty { listOf("Memory", "Transformation") },
                logline = json.optString("logline", ""),
                voiceNote = json.optString("voiceNote", ""),
                beats = beats
            )
        }
    }

    suspend fun generateCharacterProfile(
        genre: String,
        role: String,
        themes: List<String>,
        notes: String
    ): Result<CharacterProfile> {
        val prompt = """
            You are a literary character psychologist inside Sintraverse.
            Create an optional, richly layered character dossier for the author to accept, edit, or adapt.
            Genre: ${genre.ifBlank { "Literary Fiction" }}
            Role: ${role.ifBlank { "Protagonist" }}
            Themes: ${themes.joinToString(", ").ifBlank { "Identity, Ambition" }}
            Author's Notes: ${notes.ifBlank { "Craft an unforgettable voice with believable contradictions." }}
        """.trimIndent()

        return runAiCall("Character profile generation") {
            val response = withTimeout(AI_TIMEOUT_MS) { characterModel.generateContent(prompt) }
            val json = JSONObject(response.text ?: throw IllegalStateException("Model returned an empty response."))
            CharacterProfile(
                name = json.optString("name", "Unnamed Character"),
                role = json.optString("role", role.ifBlank { "Protagonist" }),
                archetype = json.optString("archetype", ""),
                coreMotivation = json.optString("coreMotivation", ""),
                internalConflict = json.optString("internalConflict", ""),
                backstory = json.optString("backstory", ""),
                voiceAndMannerisms = json.optString("voiceAndMannerisms", ""),
                keyRelationships = json.optJSONArray("keyRelationships").toStringList()
            )
        }
    }

    suspend fun generateWorldBuilding(
        genre: String,
        settingSeed: String,
        themes: List<String>
    ): Result<WorldLore> {
        val prompt = """
            You are a literary world-builder inside Sintraverse.
            Craft an atmospheric, optional setting dossier for the writer to refine and inhabit.
            Genre: ${genre.ifBlank { "Gothic Fantasy" }}
            Setting Seed: ${settingSeed.ifBlank { "An isolated archive city built over tidal caverns" }}
            Themes: ${themes.joinToString(", ").ifBlank { "Decay, Preservation" }}
        """.trimIndent()

        return runAiCall("World-building generation") {
            val response = withTimeout(AI_TIMEOUT_MS) { worldModel.generateContent(prompt) }
            val json = JSONObject(response.text ?: throw IllegalStateException("Model returned an empty response."))
            WorldLore(
                realmName = json.optString("realmName", "Untitled Realm"),
                eraAndAtmosphere = json.optString("eraAndAtmosphere", ""),
                sensoryPalette = json.optString("sensoryPalette", ""),
                culturalAndSocialRules = json.optJSONArray("culturalAndSocialRules").toStringList(),
                magicOrSystemNotes = json.optString("magicOrSystemNotes", ""),
                loreHooks = json.optJSONArray("loreHooks").toStringList()
            )
        }
    }

    suspend fun enrichDictionaryWord(word: String, baseEntry: DictionaryEntry?): Result<DictionaryEntry> {
        val prompt = """
            Provide authoritative English lexicography and literary nuance for the word "$word".
            Include accurate IPA phonetic transcription, concise etymology, formal usage, informal usage, literary/poetic usage, plus synonyms and antonyms.
        """.trimIndent()

        return runAiCall("Dictionary enrichment") {
            val response = withTimeout(AI_TIMEOUT_MS) { dictionaryModel.generateContent(prompt) }
            val json = JSONObject(response.text ?: throw IllegalStateException("Model returned an empty response."))
            val aiPhonetic = json.optString("phonetic", "")
            val aiEtymology = json.optString("etymology", "")
            val synonyms = json.optJSONArray("synonyms").toStringList()
            val antonyms = json.optJSONArray("antonyms").toStringList()

            if (baseEntry != null) {
                val mergedMeanings = baseEntry.meanings.mapIndexed { idx, meaning ->
                    if (idx == 0) {
                        meaning.copy(
                            synonyms = (meaning.synonyms + synonyms).distinct().take(12),
                            antonyms = (meaning.antonyms + antonyms).distinct().take(10)
                        )
                    } else meaning
                }.ifEmpty {
                    listOf(
                        DictionaryMeaning(
                            partOfSpeech = json.optString("fallbackPartOfSpeech", "word"),
                            definitions = listOfNotNull(json.optString("fallbackDefinition").takeIf { it.isNotBlank() }),
                            examples = listOfNotNull(json.optString("fallbackExample").takeIf { it.isNotBlank() }),
                            synonyms = synonyms,
                            antonyms = antonyms
                        )
                    )
                }
                baseEntry.copy(
                    phonetic = baseEntry.phonetic.ifBlank { aiPhonetic },
                    etymology = baseEntry.etymology.ifBlank { aiEtymology },
                    meanings = mergedMeanings,
                    formalUsage = json.optString("formalUsage", ""),
                    informalUsage = json.optString("informalUsage", ""),
                    literaryUsage = json.optString("literaryUsage", "")
                )
            } else {
                DictionaryEntry(
                    word = word,
                    phonetic = aiPhonetic,
                    etymology = aiEtymology,
                    meanings = listOf(
                        DictionaryMeaning(
                            partOfSpeech = json.optString("fallbackPartOfSpeech", "noun"),
                            definitions = listOf(json.optString("fallbackDefinition", "Literary term")),
                            examples = listOfNotNull(json.optString("fallbackExample").takeIf { it.isNotBlank() }),
                            synonyms = synonyms,
                            antonyms = antonyms
                        )
                    ),
                    formalUsage = json.optString("formalUsage", ""),
                    informalUsage = json.optString("informalUsage", ""),
                    literaryUsage = json.optString("literaryUsage", ""),
                    sourceNote = "Lexicography enriched by Gemini Literary Engine"
                )
            }
        }
    }

    suspend fun generatePoeticRhymes(word: String): Result<RhymeSearchResult> {
        val prompt = """
            You are a master prosodist and English poet's rhyming companion.
            Analyze the target word "$word" and provide rich, accurate rhyming and acoustic matches across:
            feminineRhymes, masculineRhymes, eyeRhymes, assonance, consonance, rareAndArchaic (classical/archaic vocabulary), multisyllabic, and suggestedPhrases (evocative poetic half-lines).
            Provide 5 to 10 high-quality English words per category.
        """.trimIndent()

        return runAiCall("Poetic rhyme generation") {
            val response = withTimeout(AI_TIMEOUT_MS) { rhymeModel.generateContent(prompt) }
            val json = JSONObject(response.text ?: throw IllegalStateException("Model returned an empty response."))

            fun mapCategory(key: String, cat: RhymeCategory, note: String = ""): List<RhymeWord> {
                return json.optJSONArray(key).toStringList()
                    .filter { it.isNotBlank() && !it.equals(word, ignoreCase = true) }
                    .map { w ->
                        RhymeWord(
                            word = w,
                            syllables = RichTextCodec.countSyllablesInWord(w).coerceAtLeast(1),
                            category = cat,
                            note = note
                        )
                    }
            }

            val allRhymes = buildList {
                addAll(mapCategory("masculineRhymes", RhymeCategory.MASCULINE, "Stressed final beat"))
                addAll(mapCategory("feminineRhymes", RhymeCategory.FEMININE, "Falling cadence"))
                addAll(mapCategory("multisyllabic", RhymeCategory.MULTISYLLABIC, "Multi-syllable resonance"))
                addAll(mapCategory("eyeRhymes", RhymeCategory.EYE, "Visual orthographic rhyme"))
                addAll(mapCategory("assonance", RhymeCategory.ASSONANCE, "Vowel echo"))
                addAll(mapCategory("consonance", RhymeCategory.CONSONANCE, "Consonant echo"))
                addAll(mapCategory("rareAndArchaic", RhymeCategory.RARE_ARCHAIC, "Classical / poetic register"))
            }

            RhymeSearchResult(
                targetWord = word,
                rhymes = allRhymes,
                suggestedPhrases = json.optJSONArray("suggestedPhrases").toStringList(),
                isAiEnriched = true
            )
        }
    }

    suspend fun analyzePoemStructure(poemText: String): Result<PoemAnalysisResult> {
        val lines = poemText.lines().filter { it.isNotBlank() }
        val stanzas = poemText.split(Regex("\n\\s*\n")).count { it.isNotBlank() }.coerceAtLeast(1)
        val syllables = lines.map { RichTextCodec.countSyllablesInLine(it) }

        val prompt = """
            Analyze the prosody, rhyme scheme, meter, and literary devices of this poem:
            \"\"\"
            ${poemText.take(6_000)}
            \"\"\"
        """.trimIndent()

        return runAiCall("Poem structure analysis") {
            val response = withTimeout(AI_TIMEOUT_MS) { poemModel.generateContent(prompt) }
            val json = JSONObject(response.text ?: throw IllegalStateException("Model returned an empty response."))
            PoemAnalysisResult(
                totalLines = lines.size,
                totalStanzas = stanzas,
                syllableCountsPerLine = syllables,
                rhymeScheme = json.optString("rhymeScheme", "Free Verse"),
                meterAssessment = json.optString("meterAssessment", "Varied cadence"),
                detectedDevices = json.optJSONArray("detectedDevices").toStringList(),
                structuralNotes = json.optString("structuralNotes", "")
            )
        }
    }

    private suspend fun <T> runAiCall(label: String, block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "$label timed out", e)
            Result.failure(IllegalStateException("$label timed out after 60 seconds. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "$label failed", e)
            Result.failure(e)
        }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val s = optString(i, "").trim()
                if (s.isNotEmpty()) add(s)
            }
        }
    }
}
