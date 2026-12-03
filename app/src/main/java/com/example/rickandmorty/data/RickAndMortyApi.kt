package com.example.rickandmorty.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RickAndMortyApi {
    @GET("character")
    suspend fun getCharacters(@Query("page") page: Int): CharactersPage

    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): Character

    @GET("episode/{id}")
    suspend fun getEpisode(@Path("id") id: Int): Episode

    @GET("episode/{ids}")
    suspend fun getEpisodes(@Path("ids") ids: String): List<Episode>
}

@Serializable
data class CharactersPage(val info: PageInfo, val results: List<Character>)

@Serializable
data class PageInfo(val next: String?)

@Serializable
data class Character(
    val id: Int,
    val name: String,
    val species: String,
    val type: String,
    val image: String,
    val status: String,
    val gender: String,
    val origin: Place,
    val location: Place,
    @SerialName("episode") val episodeUrls: List<String>,
)

@Serializable
data class Place(val name: String)

@Serializable
data class Episode(
    val id: Int,
    val name: String,
    @SerialName("episode") val code: String,
    @SerialName("air_date") val airDate: String,
)
