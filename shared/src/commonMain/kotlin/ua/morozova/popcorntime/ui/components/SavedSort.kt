package ua.morozova.popcorntime.ui.components

import ua.morozova.popcorntime.domain.movies.Movie

enum class SavedSort {
    NEWEST, OLDEST, RATING, TITLE;

    // список з БД уже відсортований за saved_at DESC, тому NEWEST — це як є
    fun apply(list: List<Movie>): List<Movie> = when (this) {
        NEWEST -> list
        OLDEST -> list.asReversed()
        RATING -> list.sortedByDescending { it.rating }
        TITLE -> list.sortedBy { it.title.lowercase() }
    }
}