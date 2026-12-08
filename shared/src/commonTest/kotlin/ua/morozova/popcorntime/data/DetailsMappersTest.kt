package ua.morozova.popcorntime.data

import ua.morozova.popcorntime.data.movies.model.AuthorDetailsDto
import ua.morozova.popcorntime.data.movies.model.CastDto
import ua.morozova.popcorntime.data.movies.model.CreditsDto
import ua.morozova.popcorntime.data.movies.model.CrewDto
import ua.morozova.popcorntime.data.movies.model.MovieDetailsResponse
import ua.morozova.popcorntime.data.movies.model.MovieResponse
import ua.morozova.popcorntime.data.movies.model.ProviderDto
import ua.morozova.popcorntime.data.movies.model.ProviderRegionDto
import ua.morozova.popcorntime.data.movies.model.ProvidersDto
import ua.morozova.popcorntime.data.movies.model.ReleaseCountryDto
import ua.morozova.popcorntime.data.movies.model.ReleaseDateDto
import ua.morozova.popcorntime.data.movies.model.ReleaseDatesDto
import ua.morozova.popcorntime.data.movies.model.ReviewDto
import ua.morozova.popcorntime.data.movies.model.ReviewsDto
import ua.morozova.popcorntime.data.movies.model.SeriesResponse
import ua.morozova.popcorntime.data.movies.model.SimilarDto
import ua.morozova.popcorntime.data.movies.model.VideoDto
import ua.morozova.popcorntime.data.movies.model.VideosDto
import ua.morozova.popcorntime.data.network.ApiConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DetailsMappersTest {

    private val response = MovieDetailsResponse(
        runtime = 169,
        credits = CreditsDto(
            cast = listOf(CastDto("Matthew McConaughey", "Cooper", "/m.jpg")),
            crew = listOf(
                CrewDto("Hans Zimmer", "Composer"),
                CrewDto("Christopher Nolan", "Director", "/n.jpg")
            )
        ),
        videos = VideosDto(
            listOf(
                VideoDto("teaser", "YouTube", "Teaser"),
                VideoDto("vimeoKey", "Vimeo", "Trailer"),
                VideoDto("trailerKey", "YouTube", "Trailer", official = true)
            )
        ),
        similar = SimilarDto(listOf(MovieResponse(id = 2, title = "Gravity"))),
        watchProviders = ProvidersDto(
            mapOf(
                "UA" to ProviderRegionDto(
                    flatrate = listOf(ProviderDto("Netflix"), ProviderDto("Netflix"), ProviderDto("Megogo"))
                ),
                "US" to ProviderRegionDto(flatrate = listOf(ProviderDto("Hulu")))
            )
        ),
        releaseDates = ReleaseDatesDto(
            listOf(
                ReleaseCountryDto("UA", listOf(ReleaseDateDto(""))),
                ReleaseCountryDto("US", listOf(ReleaseDateDto(""), ReleaseDateDto("PG-13")))
            )
        )
    )

    private val reviews = ReviewsDto(
        listOf(
            ReviewDto("Ann", "Great film", "2024-05-01T10:00:00.000Z", AuthorDetailsDto(8.0)),
            ReviewDto("Bob", "   ", "2024-05-02T10:00:00.000Z", null)
        )
    )

    @Test
    fun details_runtimeAndCertification() {
        val details = response.toDomain(reviews)
        assertEquals(169, details.runtimeMinutes)
        // у UA сертифікації порожні, тому береться перша непорожня з US
        assertEquals("PG-13", details.certification)
    }

    @Test
    fun details_zeroRuntime_becomesNull() {
        assertNull(MovieDetailsResponse(runtime = 0).toDomain().runtimeMinutes)
    }

    @Test
    fun details_trailerIsOfficialYouTubeTrailer() {
        assertEquals("https://www.youtube.com/watch?v=trailerKey", response.toDomain(reviews).trailerUrl)
    }

    @Test
    fun details_providersAreFromUaRegionWithoutDuplicates() {
        assertEquals(listOf("Netflix", "Megogo"), response.toDomain(reviews).providers)
    }

    @Test
    fun details_directorGoesFirstAndIsMarked() {
        val cast = response.toDomain(reviews).cast
        assertEquals(2, cast.size)
        assertEquals("Christopher Nolan", cast[0].name)
        assertTrue(cast[0].isDirector)
        assertEquals(ApiConfig.TMDB_IMAGE_URL + "/n.jpg", cast[0].photoUrl)
        assertEquals("Matthew McConaughey", cast[1].name)
        assertEquals("Cooper", cast[1].role)
    }

    @Test
    fun details_reviewsSkipBlankTextAndMapFields() {
        val result = response.toDomain(reviews).reviews
        assertEquals(1, result.size)
        assertEquals("Ann", result[0].author)
        assertEquals("2024-05-01", result[0].date)
        assertEquals(8.0, result[0].score)
        assertEquals("Great film", result[0].text)
    }

    @Test
    fun details_similarMoviesAreMapped() {
        assertEquals(listOf(2), response.toDomain(reviews).similar.map { it.id })
    }

    @Test
    fun details_emptyResponseGivesEmptyDetails() {
        val details = MovieDetailsResponse().toDomain()
        assertNull(details.runtimeMinutes)
        assertNull(details.certification)
        assertNull(details.trailerUrl)
        assertTrue(details.providers.isEmpty())
        assertTrue(details.cast.isEmpty())
        assertTrue(details.reviews.isEmpty())
        assertTrue(details.similar.isEmpty())
    }

    @Test
    fun series_mapsFields() {
        val series = SeriesResponse(
            id = 70523, name = "Dark", overview = "Time", posterPath = "/d.jpg",
            voteAverage = 8.4, firstAirDate = "2017-12-01"
        ).toDomain()

        assertEquals(70523, series.id)
        assertEquals("Dark", series.title)
        assertEquals(ApiConfig.TMDB_IMAGE_URL + "/d.jpg", series.posterUrl)
        assertEquals(8.4, series.rating)
        assertEquals("2017", series.year)
    }
}