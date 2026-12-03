package com.example.rickandmorty.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.rickandmorty.R

internal const val CHARACTER_ID = "characterId"

@Composable
fun RickAndMortyApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "characters") {
        composable("characters") {
            val model: CharactersViewModel = viewModel(factory = CharactersViewModel.Factory)
            val characters = model.uiState.characters.collectAsLazyPagingItems()
            ScreenLayout(title = stringResource(R.string.characters)) { modifier ->
                CharactersScreen(characters, modifier) { id ->
                    navController.navigate("character/$id") {
                        launchSingleTop = true
                    }
                }
            }
        }

        composable(
            route = "character/{$CHARACTER_ID}",
            arguments = listOf(navArgument(CHARACTER_ID) { type = NavType.IntType }),
        ) {
            val model: CharacterViewModel = viewModel(factory = CharacterViewModel.Factory)
            val state by model.uiState.collectAsStateWithLifecycle()
            ScreenLayout(
                title = stringResource(R.string.character),
                onBack = { navController.popBackStack() },
            ) { modifier ->
                CharacterScreen(state, model::load, modifier)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScreenLayout(
    title: String,
    onBack: (() -> Unit)? = null,
    content: @Composable (Modifier) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (onBack != null) {
                        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        },
    ) { padding ->
        content(Modifier.fillMaxSize().padding(padding))
    }
}
