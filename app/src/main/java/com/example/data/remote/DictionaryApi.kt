package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class FreeDictionaryResponseDto(
    val word: String? = null,
    val phonetic: String? = null,
    val phonetics: List<PhoneticDto> = emptyList(),
    val origin: String? = null,
    val meanings: List<MeaningDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class PhoneticDto(
    val text: String? = null,
    val audio: String? = null
)

@JsonClass(generateAdapter = true)
data class MeaningDto(
    val partOfSpeech: String? = null,
    val definitions: List<DefinitionDto> = emptyList(),
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class DefinitionDto(
    val definition: String? = null,
    val example: String? = null,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList()
)

interface DictionaryApi {
    @GET("api/v2/entries/en/{word}")
    suspend fun lookupWord(@Path("word") word: String): List<FreeDictionaryResponseDto>
}
