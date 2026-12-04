package ua.morozova.popcorntime.data.movies.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ua.morozova.popcorntime.data.network.ApiConfig
import ua.morozova.popcorntime.domain.movies.AudienceReview
import ua.morozova.popcorntime.domain.movies.CastMember
import ua.morozova.popcorntime.domain.movies.MovieDetails

// регіон для стрімінгових платформ
private const val PROVIDERS_REGION = "UA"

private fun String?.toImageUrl() = this?.let { ApiConfig.TMDB_IMAGE_URL + it }

@Serializable
data class MovieDetailsResponse(
    val runtime: Int? = null,
    val credits: CreditsDto? = null,
    val videos: VideosDto? = null,
    val similar: SimilarDto? = null,
    @SerialName("watch/providers") val watchProviders: ProvidersDto? = null,
    @SerialName("release_dates") val releaseDates: ReleaseDatesDto? = null
) {
    fun toDomain(reviewsDto: ReviewsDto? = null): MovieDetails {
        val director = credits?.crew?.firstOrNull { it.job == "Director" }
        val cast = buildList {
            director?.let {
                add(CastMember(it.name, role = "", photoUrl = it.profilePath.toImageUrl(), isDirector = true))
            }
            credits?.cast.orEmpty().take(30).forEach {
                add(CastMember(it.name, it.character, it.profilePath.toImageUrl()))
            }
        }

        val trailer = videos?.results.orEmpty()
            .filter { it.site == "YouTube" }
            .sortedWith(
                compareByDescending<VideoDto> { it.type == "Trailer" }
                    .thenByDescending { it.official }
            )
            .firstOrNull()

        val region = watchProviders?.results?.get(PROVIDERS_REGION)
        val providers = region?.flatrate.orEmpty()
            .ifEmpty { region?.rent.orEmpty() }
            .ifEmpty { region?.buy.orEmpty() }
            .map { it.name }
            .distinct()

        fun certificationFor(country: String): String? =
            releaseDates?.results.orEmpty()
                .firstOrNull { it.country == country }
                ?.dates.orEmpty()
                .map { it.certification }
                .firstOrNull { it.isNotBlank() }

        return MovieDetails(
            runtimeMinutes = runtime?.takeIf { it > 0 },
            certification = certificationFor("UA") ?: certificationFor("US"),
            trailerUrl = trailer?.let { "https://www.youtube.com/watch?v=${it.key}" },
            providers = providers,
            cast = cast,
            reviews = reviewsDto?.results.orEmpty()
                .filter { it.content.isNotBlank() }
                .take(10)
                .map {
                    AudienceReview(
                        author = it.author.ifBlank { "Anonymous" },
                        date = it.createdAt.take(10),
                        score = it.authorDetails?.rating,
                        text = it.content.trim()
                    )
                },
            similar = similar?.results.orEmpty().map { it.toDomain() }
        )
    }
}

@Serializable
data class CreditsDto(
    val cast: List<CastDto> = emptyList(),
    val crew: List<CrewDto> = emptyList()
)

@Serializable
data class CastDto(
    val name: String,
    val character: String = "",
    @SerialName("profile_path") val profilePath: String? = null
)

@Serializable
data class CrewDto(
    val name: String,
    val job: String = "",
    @SerialName("profile_path") val profilePath: String? = null
)

@Serializable
data class VideosDto(val results: List<VideoDto> = emptyList())

@Serializable
data class VideoDto(
    val key: String,
    val site: String = "",
    val type: String = "",
    val official: Boolean = false
)

@Serializable
data class ReviewsDto(val results: List<ReviewDto> = emptyList())

@Serializable
data class ReviewDto(
    val author: String = "",
    val content: String = "",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("author_details") val authorDetails: AuthorDetailsDto? = null
)

@Serializable
data class AuthorDetailsDto(val rating: Double? = null)

@Serializable
data class SimilarDto(val results: List<MovieResponse> = emptyList())

@Serializable
data class ProvidersDto(val results: Map<String, ProviderRegionDto> = emptyMap())

@Serializable
data class ProviderRegionDto(
    val flatrate: List<ProviderDto> = emptyList(),
    val rent: List<ProviderDto> = emptyList(),
    val buy: List<ProviderDto> = emptyList()
)

@Serializable
data class ProviderDto(@SerialName("provider_name") val name: String)

@Serializable
data class ReleaseDatesDto(val results: List<ReleaseCountryDto> = emptyList())

@Serializable
data class ReleaseCountryDto(
    @SerialName("iso_3166_1") val country: String,
    @SerialName("release_dates") val dates: List<ReleaseDateDto> = emptyList()
)

@Serializable
data class ReleaseDateDto(val certification: String = "")