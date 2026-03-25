package com.example.watchmovie.network

import retrofit2.http.GET
import retrofit2.http.Query

// Ответ на поиск фильмов
data class SearchResponse(
    val Search: List<MovieSearchResult>?,
    val Response: String,
    val Error: String?
)

// Результат поиска (краткая информация)
data class MovieSearchResult(
    val Title: String,
    val Year: String,
    val imdbID: String,
    val Type: String,
    val Poster: String
)

// Полная информация о фильме
data class MovieDetailsResponse(
    val Title: String,
    val Year: String,
    val Poster: String,
    val Genre: String,
    val imdbID: String
)

// Интерфейс API
interface OmdbApi {
    @GET("/")
    suspend fun searchMovies(
        @Query("apikey") apiKey: String,
        @Query("s") title: String,
        @Query("y") year: String? = null
    ): SearchResponse

    @GET("/")
    suspend fun getMovieDetails(
        @Query("apikey") apiKey: String,
        @Query("i") imdbID: String
    ): MovieDetailsResponse
}