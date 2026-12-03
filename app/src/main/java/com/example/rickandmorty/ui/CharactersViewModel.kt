package com.example.rickandmorty.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.rickandmorty.RickAndMortyApplication
import com.example.rickandmorty.data.Character
import com.example.rickandmorty.data.CharactersRepository
import kotlinx.coroutines.flow.Flow

data class CharactersUiState(val characters: Flow<PagingData<Character>>)

class CharactersViewModel(repository: CharactersRepository) : ViewModel() {
    val uiState = CharactersUiState(repository.characters().cachedIn(viewModelScope))

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as RickAndMortyApplication
                CharactersViewModel(application.container.charactersRepository)
            }
        }
    }
}
