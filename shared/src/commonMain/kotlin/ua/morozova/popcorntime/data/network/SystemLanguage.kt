package ua.morozova.popcorntime.data.network

/** Код мови системи: "uk", "en", "de"… (реалізація на кожній платформі) */
expect fun systemLanguageCode(): String

/**
 * Мова для TMDB. Збігається з мовою інтерфейсу: ресурси є тільки для uk та en,
 * для решти мов застосунок показує англійську.
 */
fun tmdbLanguage(): String =
    if (systemLanguageCode() == "uk") "uk-UA" else "en-US"