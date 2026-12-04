package ua.morozova.popcorntime.domain.movies

data class MovieDetails(
    val runtimeMinutes: Int?,
    val certification: String?,
    val trailerUrl: String?,
    val providers: List<String>,
    val cast: List<CastMember>,
    val reviews: List<AudienceReview>,
    val similar: List<Movie>
)

data class CastMember(
    val name: String,
    val role: String,
    val photoUrl: String?,
    val isDirector: Boolean = false
)

data class AudienceReview(
    val author: String,
    val date: String,
    val score: Double?,
    val text: String
)