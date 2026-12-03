package com.example.rickandmorty.data

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

interface AppContainer {
    val charactersRepository: CharactersRepository
    val episodesRepository: EpisodesRepository
}

class DefaultAppContainer : AppContainer {
    private val json = Json { ignoreUnknownKeys = true }

    private val api by lazy {
        Retrofit.Builder()
            .baseUrl("https://rickandmortyapi.com/api/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(RickAndMortyApi::class.java)
    }

    override val charactersRepository: CharactersRepository by lazy {
        NetworkCharactersRepository(api)
    }

    override val episodesRepository: EpisodesRepository by lazy {
        NetworkEpisodesRepository(api)
    }
}
