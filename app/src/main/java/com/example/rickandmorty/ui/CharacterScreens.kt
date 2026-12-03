package com.example.rickandmorty.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.rickandmorty.R
import com.example.rickandmorty.data.Character

@Composable
fun CharactersScreen(
    characters: LazyPagingItems<Character>,
    modifier: Modifier = Modifier,
    onCharacterClick: (Int) -> Unit,
) {
    if (characters.itemCount == 0) {
        when (characters.loadState.refresh) {
            is LoadState.Loading -> Loading(modifier)
            is LoadState.Error -> LoadError(R.string.characters_load_error, characters::retry, modifier)
            is LoadState.NotLoading -> Box(modifier, contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.no_characters))
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(characters.itemCount, key = characters.itemKey { it.id }) { index ->
            val character = characters[index]
            if (character != null) {
                Card(onClick = { onCharacterClick(character.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Portrait(character, Modifier.size(72.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(character.name, style = MaterialTheme.typography.titleMedium)
                            Text(character.species, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        when (characters.loadState.append) {
            is LoadState.Loading -> item { Loading(Modifier.fillMaxWidth().heightIn(min = 64.dp)) }
            is LoadState.Error -> item {
                LoadError(R.string.next_page_error, characters::retry, Modifier.fillMaxWidth())
            }
            is LoadState.NotLoading -> Unit
        }
    }
}

@Composable
fun CharacterScreen(
    state: CharacterUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        CharacterUiState.Loading -> Loading(modifier)
        CharacterUiState.Error -> LoadError(R.string.character_load_error, onRetry, modifier)
        is CharacterUiState.Success -> CharacterDetails(state, modifier)
    }
}

@Composable
private fun CharacterDetails(state: CharacterUiState.Success, modifier: Modifier) {
    val character = state.character
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Portrait(character, Modifier.size(180.dp))
                Text(character.name, style = MaterialTheme.typography.headlineSmall)
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(stringResource(R.string.species, character.species))
                    if (character.type.isNotBlank()) {
                        Text(stringResource(R.string.type, character.type))
                    }
                    Text(stringResource(R.string.status, character.status))
                    Text(stringResource(R.string.gender, character.gender))
                    Text(stringResource(R.string.origin, character.origin.name))
                    Text(stringResource(R.string.location, character.location.name))
                }
            }
        }

        item { Text(stringResource(R.string.episodes), style = MaterialTheme.typography.titleLarge) }
        if (state.episodes.isEmpty()) {
            item { Text(stringResource(R.string.no_episodes)) }
        }

        items(state.episodes, key = { it.id }) { episode ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        stringResource(R.string.episode_title, episode.code, episode.name),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(episode.airDate, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun Portrait(character: Character, modifier: Modifier) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(character.image)
            .crossfade(true)
            .build(),
        contentDescription = null,
        placeholder = painterResource(R.drawable.portrait_placeholder),
        error = painterResource(R.drawable.portrait_placeholder),
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(12.dp)),
    )
}

@Composable
private fun Loading(modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun LoadError(message: Int, onRetry: () -> Unit, modifier: Modifier) {
    Box(modifier.padding(16.dp), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(message))
            Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
        }
    }
}
