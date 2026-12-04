package ua.morozova.popcorntime.ui.home

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ua.morozova.popcorntime.domain.movies.Movie
import ua.morozova.popcorntime.domain.usecase.movies.GetMoviesPageUseCase

class MoviesPagingSource(
    private val getMoviesPage: GetMoviesPageUseCase,
    private val query: String = "",
    private val genreId: Int? = null
) : PagingSource<Int, Movie>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        val page = params.key ?: FIRST_PAGE

        return getMoviesPage(page, query, genreId).fold(
            onSuccess = { result ->
                LoadResult.Page(
                    data = result.items,
                    prevKey = if (page == FIRST_PAGE) null else page - 1,
                    nextKey = if (result.hasMore) page + 1 else null
                )
            },
            onFailure = { error -> LoadResult.Error(error) }
        )
    }

    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? = null

    private companion object {
        const val FIRST_PAGE = 1
    }
}