package ua.morozova.popcorntime.ui.components

import ua.morozova.popcorntime.data.network.systemLanguageCode

private val genreNamesEn = mapOf(
    28 to "Action", 12 to "Adventure", 16 to "Animation", 35 to "Comedy",
    80 to "Crime", 99 to "Documentary", 18 to "Drama", 10751 to "Family",
    14 to "Fantasy", 36 to "History", 27 to "Horror", 10402 to "Music",
    9648 to "Mystery", 10749 to "Romance", 878 to "Sci-Fi", 10770 to "TV Movie",
    53 to "Thriller", 10752 to "War", 37 to "Western"
)

private val genreNamesUk = mapOf(
    28 to "Бойовик", 12 to "Пригоди", 16 to "Мультфільм", 35 to "Комедія",
    80 to "Кримінал", 99 to "Документальний", 18 to "Драма", 10751 to "Сімейний",
    14 to "Фентезі", 36 to "Історія", 27 to "Жахи", 10402 to "Музика",
    9648 to "Детектив", 10749 to "Мелодрама", 878 to "Фантастика", 10770 to "Телефільм",
    53 to "Трилер", 10752 to "Воєнний", 37 to "Вестерн"
)

private fun currentGenreNames(): Map<Int, String> =
    if (systemLanguageCode() == "uk") genreNamesUk else genreNamesEn

fun genreName(id: Int): String? = currentGenreNames()[id]

fun genreList(): List<Pair<Int, String>> = currentGenreNames().toList()