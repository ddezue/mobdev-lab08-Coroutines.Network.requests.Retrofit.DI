package com.example.rickandmorty.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

interface CharactersRepository {
    fun characters(): Flow<PagingData<Character>>
    suspend fun getCharacter(id: Int): Character
}

class NetworkCharactersRepository(private val api: RickAndMortyApi) : CharactersRepository {
    override fun characters(): Flow<PagingData<Character>> = Pager(
        config = PagingConfig(pageSize = 20, enablePlaceholders = false),
        pagingSourceFactory = { CharactersPagingSource(api) },
    ).flow

    override suspend fun getCharacter(id: Int): Character = api.getCharacter(id)
}

interface EpisodesRepository {
    suspend fun getEpisodes(urls: List<String>): List<Episode>
}

class NetworkEpisodesRepository(private val api: RickAndMortyApi) : EpisodesRepository {
    override suspend fun getEpisodes(urls: List<String>): List<Episode> {
        val ids = urls.map { it.trimEnd('/').substringAfterLast('/').toInt() }.distinct()
        return when (ids.size) {
            0 -> emptyList()
            1 -> listOf(api.getEpisode(ids.single()))
            else -> {
                val episodes = api.getEpisodes(ids.joinToString(",")).associateBy(Episode::id)
                ids.map(episodes::getValue)
            }
        }
    }
}

private class CharactersPagingSource(
    private val api: RickAndMortyApi,
) : PagingSource<Int, Character>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Character> {
        val page = params.key ?: 1
        return try {
            val response = api.getCharacters(page)
            LoadResult.Page(
                data = response.results,
                prevKey = (page - 1).takeIf { page > 1 },
                nextKey = response.info.next?.let { page + 1 },
            )
        } catch (error: IOException) {
            LoadResult.Error(error)
        } catch (error: HttpException) {
            LoadResult.Error(error)
        } catch (error: SerializationException) {
            LoadResult.Error(error)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Character>): Int? {
        val page = state.anchorPosition?.let(state::closestPageToPosition)
        return page?.prevKey?.plus(1) ?: page?.nextKey?.minus(1)
    }
}
