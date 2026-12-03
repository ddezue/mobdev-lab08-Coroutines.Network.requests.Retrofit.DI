package com.example.rickandmorty.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.rickandmorty.RickAndMortyApplication
import com.example.rickandmorty.data.Character
import com.example.rickandmorty.data.CharactersRepository
import com.example.rickandmorty.data.Episode
import com.example.rickandmorty.data.EpisodesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CharacterUiState {
    data object Loading : CharacterUiState
    data object Error : CharacterUiState
    data class Success(val character: Character, val episodes: List<Episode>) : CharacterUiState
}

class CharacterViewModel(
    private val id: Int,
    private val characters: CharactersRepository,
    private val episodes: EpisodesRepository,
) : ViewModel() {
    private val state = MutableStateFlow<CharacterUiState>(CharacterUiState.Loading)
    val uiState = state.asStateFlow()

    private var request: Job? = null

    init {
        load()
    }

    fun load() {
        if (request?.isActive == true) return
        request = viewModelScope.launch {
            state.value = CharacterUiState.Loading
            try {
                val character = characters.getCharacter(id)
                state.value = CharacterUiState.Success(character, episodes.getEpisodes(character.episodeUrls))
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                state.value = CharacterUiState.Error
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as RickAndMortyApplication
                val id = checkNotNull(createSavedStateHandle().get<Int>(CHARACTER_ID))
                CharacterViewModel(
                    id,
                    application.container.charactersRepository,
                    application.container.episodesRepository,
                )
            }
        }
    }
}
