package ua.morozova.popcorntime.ui.components

data class StubCartoon(val title: String, val genres: String, val duration: String)

data class StubSeries(
    val title: String,
    val episode: String,
    val next: String,
    val remaining: String,
    val progress: Float
)

data class StubPerson(val name: String, val role: String, val highlighted: Boolean = false)

data class StubReview(
    val author: String,
    val whenText: String,
    val score: Int,
    val text: String,
    val tags: List<String>,
    val likes: Int
)

object HomeStubs {
    val cartoons = listOf(
        StubCartoon("Spirited Away", "Fantasy • Adventure", "2h 05m"),
        StubCartoon("Howl's Moving Castle", "Family • Romance", "1h 59m")
    )

    val series = listOf(
        StubSeries("House of the Dragon", "S2 • E4", "Next: \"The Red Dragon and the Gold\"", "38m remaining", 0.65f),
        StubSeries("The Last of Us", "S1 • E9", "Season Finale • \"Look for the Light\"", "42m remaining", 0.20f)
    )

    val genres = "SCI-FI • ADVENTURE • DRAMA"
    val infoChips = listOf("PG-13", "4K HDR", "DOLBY ATMOS")
    val duration = "2h 49m"
    val ratingsCount = "62.8k"
    val loggedDate = "Oct 24, 2024"

    val reactions = listOf(
        "🤯" to "Mind-Bending",
        "😭" to "Tearjerker",
        "✨" to "Visually Stunning",
        "🔥" to "Edge of Seat"
    )

    val cast = listOf(
        StubPerson("McConaughey", "Cooper"),
        StubPerson("Hathaway", "Brand"),
        StubPerson("C. Nolan", "Director", highlighted = true),
        StubPerson("J. Chastain", "Murph")
    )

    val reviews = listOf(
        StubReview(
            "Elena Vance", "Watched 2 days ago", 10,
            "The docking scene coupled with Hans Zimmer's organ score is still one of the single greatest theater experiences of all time. Absolute cinematic perfection.",
            listOf("🤯 Mind-Bending", "✨ Visually Stunning"), 342
        ),
        StubReview(
            "Marcus Thorne", "Watched 1 week ago", 9,
            "The time dilation on Miller's planet still gives me goosebumps every time Cooper realizes how much time has passed back home. Bring tissues.",
            listOf("😭 Tearjerker"), 189
        )
    )
}