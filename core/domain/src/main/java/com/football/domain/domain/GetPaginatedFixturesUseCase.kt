package com.football.domain.domain

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.football.domain.repository.MatchRepository
import com.football.model.FixtureQuery
import com.football.model.ListItem
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Clean Architecture Use Case for fetching paginated fixtures.
 *
 * Encapsulates Paging 3 query orchestration and provides a reactive Flow of PagingData
 * to presentation layer ViewModels, strictly separating pagination logic from UI.
 */
class GetPaginatedFixturesUseCase @Inject constructor(
    private val matchRepository: MatchRepository
) {
    operator fun invoke(query: FixtureQuery): Flow<PagingData<ListItem>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { MatchesPagingSource(matchRepository, query) }
        ).flow
    }
}

/** One season per page, newest first, going back a year at a time. */
internal class MatchesPagingSource(
    private val matchRepository: MatchRepository,
    private val query: FixtureQuery
) : PagingSource<Int, ListItem>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ListItem> {
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        return try {
            val page = params.key ?: query.season ?: currentYear
            val newQuery = query.copy(season = page)

            val response = matchRepository.getFixtures(newQuery)
            val updatedList =
                response.response.sortedByDescending { it.fixture?.timestamp ?: 0L }

            LoadResult.Page(
                data = updatedList as List<ListItem>,
                prevKey = if (page == currentYear) null else page - 1,
                nextKey = if (!updatedList.isNotEmpty() && page != currentYear && page < 2020) null else page - 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, ListItem>): Int? {
        return state.anchorPosition?.let { position ->
            state.closestPageToPosition(position)?.prevKey?.minus(1)
                ?: state.closestPageToPosition(position)?.nextKey?.plus(1)
        }
    }
}
