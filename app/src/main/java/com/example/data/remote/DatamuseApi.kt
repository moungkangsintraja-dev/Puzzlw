package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class DatamuseWordDto(
    val word: String,
    val score: Int? = null,
    val numSyllables: Int? = null,
    val tags: List<String>? = null
)

interface DatamuseApi {
    @GET("words")
    suspend fun getPerfectRhymes(
        @Query("rel_rhy") word: String,
        @Query("md") metadata: String = "s",
        @Query("max") max: Int = 40
    ): List<DatamuseWordDto>

    @GET("words")
    suspend fun getNearRhymes(
        @Query("rel_nry") word: String,
        @Query("md") metadata: String = "s",
        @Query("max") max: Int = 30
    ): List<DatamuseWordDto>

    @GET("words")
    suspend fun getSoundsLike(
        @Query("sl") word: String,
        @Query("md") metadata: String = "s",
        @Query("max") max: Int = 25
    ): List<DatamuseWordDto>

    @GET("words")
    suspend fun getConsonantMatches(
        @Query("rel_cns") word: String,
        @Query("md") metadata: String = "s",
        @Query("max") max: Int = 25
    ): List<DatamuseWordDto>
}
