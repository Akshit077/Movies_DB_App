package com.example.demo.data

// Common UI model for displaying movies
data class MovieItem(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: String,
    val voteAverage: Double,
    val voteCount: Int,
    val popularity: Double = 0.0,
    var isBookmarked: Boolean = false
) {
    fun getPosterUrl(): String {
        return if (posterPath != null) {
            "https://image.tmdb.org/t/p/w500$posterPath"
        } else {
            ""
        }
    }

    fun getBackdropUrl(): String {
        return if (backdropPath != null) {
            "https://image.tmdb.org/t/p/w780$backdropPath"
        } else {
            ""
        }
    }
}

// Extension functions to convert API responses to common MovieItem
fun Movie.toMovieItem() = MovieItem(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    voteCount = voteCount,
    popularity = popularity
)

fun NowPlayingMovie.toMovieItem() = MovieItem(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    voteCount = voteCount,
    popularity = popularity
)

fun SearchMovie.toMovieItem() = MovieItem(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate ?: "",
    voteAverage = voteAverage,
    voteCount = voteCount,
    popularity = popularity
)

fun List<Movie>.toMovieItems() = map { it.toMovieItem() }
fun List<NowPlayingMovie>.toNowPlayingMovieItems() = map { it.toMovieItem() }
fun List<SearchMovie>.toSearchMovieItems() = map { it.toMovieItem() }

