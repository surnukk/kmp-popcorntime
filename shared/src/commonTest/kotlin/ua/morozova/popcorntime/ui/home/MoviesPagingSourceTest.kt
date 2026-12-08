package ua.morozova.popcorntime.ui.home

import androidx.paging.PagingSource
import kotlinx.coroutines.test.runTest
import ua.morozova.popcorntime.domain.movies.MoviesPage
import ua.morozova.popcorntime.domain.usecase.movies.GetMoviesPageUseCase
import ua.morozova.popcorntime.fakes.FakeMoviesRepository
import ua.morozova.popcorntime.fakes.testMovie
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class MoviesPagingSourceTest {

    private fun repo(hasMore: Boolean) = FakeMoviesRepository().apply {
        pageResult = Result.success(MoviesPage(listOf(testMovie(1), testMovie(2)), total = 40, hasMore = hasMore))
    }

    private fun source(repo: FakeMoviesRepository, query: String = "", genreId: Int? = null) =
        MoviesPagingSource(GetMoviesPageUseCase(repo), query, genreId)

    @Test
    fun refresh_returnsItemsAndNextKey() = runTest {
        val repo = repo(hasMore = true)
        val result = source(repo, query = "dune", genreId = 878)
            .load(PagingSource.LoadParams.Refresh<Int>(null, 20, false))

        val page = assertIs<PagingSource.LoadResult.Page<Int, ua.morozova.popcorntime.domain.movies.Movie>>(result)
        assertEquals(listOf(1, 2), page.data.map { it.id })
        assertNull(page.prevKey)
        assertEquals(2, page.nextKey)
        assertEquals(listOf(Triple<Int, String, Int?>(1, "dune", 878)), repo.pageRequests)
    }

    @Test
    fun lastPage_hasNoNextKey() = runTest {
        val result = source(repo(hasMore = false))
            .load(PagingSource.LoadParams.Refresh<Int>(null, 20, false))

        val page = assertIs<PagingSource.LoadResult.Page<Int, ua.morozova.popcorntime.domain.movies.Movie>>(result)
        assertNull(page.nextKey)
    }

    @Test
    fun append_secondPage_hasPrevAndNextKeys() = runTest {
        val repo = repo(hasMore = true)
        val result = source(repo).load(PagingSource.LoadParams.Append<Int>(2, 20, false))

        val page = assertIs<PagingSource.LoadResult.Page<Int, ua.morozova.popcorntime.domain.movies.Movie>>(result)
        assertEquals(1, page.prevKey)
        assertEquals(3, page.nextKey)
        assertEquals(2, repo.pageRequests.single().first)
    }

    @Test
    fun failure_returnsLoadResultError() = runTest {
        val repo = FakeMoviesRepository().apply { pageResult = Result.failure(RuntimeException("network")) }
        val result = source(repo).load(PagingSource.LoadParams.Refresh<Int>(null, 20, false))

        val error = assertIs<PagingSource.LoadResult.Error<Int, ua.morozova.popcorntime.domain.movies.Movie>>(result)
        assertEquals("network", error.throwable.message)
    }
}