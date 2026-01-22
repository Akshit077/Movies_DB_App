package com.example.demo.repository

import com.example.demo.data.HomeData
import com.example.demo.data.MovieDetailResponse
import com.example.demo.data.MovieItem
import com.example.demo.data.RetrofitClient
import com.example.demo.data.UiState
import com.example.demo.data.local.BookmarkEntity
import com.example.demo.data.local.MovieEntity
import com.example.demo.data.local.RealmHelper
import com.example.demo.data.toMovieItems
import com.example.demo.data.toNowPlayingMovieItems
import com.example.demo.data.toSearchMovieItems
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MovieRepository {

    private val apiService = RetrofitClient.tmdbApiService

    suspend fun getHomeData(): UiState<HomeData> {
        return withContext(Dispatchers.IO) {
            try {
                val trendingResponse = apiService.getTrendingMovies()
                val trending = if (trendingResponse.isSuccessful) {
                    trendingResponse.body()?.results?.toMovieItems() ?: emptyList()
                } else {
                    emptyList()
                }

                val nowPlayingResponse = apiService.getNowPlayingMovies()
                val nowPlaying = if (nowPlayingResponse.isSuccessful) {
                    nowPlayingResponse.body()?.results?.toNowPlayingMovieItems() ?: emptyList()
                } else {
                    emptyList()
                }

                if (trending.isNotEmpty() || nowPlaying.isNotEmpty()) {
                    saveMoviesToDb(trending, "trending")
                    saveMoviesToDb(nowPlaying, "now_playing")

                    val bookmarkedIds = getBookmarkedIds()
                    val trendingWithBookmarks = trending.map { it.copy(isBookmarked = bookmarkedIds.contains(it.id)) }
                    val nowPlayingWithBookmarks = nowPlaying.map { it.copy(isBookmarked = bookmarkedIds.contains(it.id)) }

                    UiState.Success(HomeData(trendingWithBookmarks, nowPlayingWithBookmarks))
                } else {
                    // Fallback to cached data
                    val localData = getHomeDataFromDb()
                    if (localData.trendingMovies.isNotEmpty() || localData.nowPlayingMovies.isNotEmpty()) {
                        UiState.Success(localData)
                    } else {
                        UiState.Error("Failed to load movies")
                    }
                }
            } catch (e: Exception) {
                // Fallback to cached data when offline
                val localData = getHomeDataFromDb()
                if (localData.trendingMovies.isNotEmpty() || localData.nowPlayingMovies.isNotEmpty()) {
                    UiState.Success(localData)
                } else {
                    UiState.Error(e.message ?: "Something went wrong")
                }
            }
        }
    }

    suspend fun searchMovies(query: String): UiState<List<MovieItem>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.searchMovies(query)
                if (response.isSuccessful && response.body() != null) {
                    val movies = response.body()!!.results.toSearchMovieItems()
                    val bookmarkedIds = getBookmarkedIds()
                    val moviesWithBookmarks = movies.map { it.copy(isBookmarked = bookmarkedIds.contains(it.id)) }
                    UiState.Success(moviesWithBookmarks)
                } else {
                    UiState.Error("No results found")
                }
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Search failed")
            }
        }
    }

    suspend fun getMovieDetails(movieId: Int): UiState<MovieDetailResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getMovieDetails(movieId)
                if (response.isSuccessful && response.body() != null) {
                    UiState.Success(response.body()!!)
                } else {
                    UiState.Error("Failed to load movie details")
                }
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    private fun saveMoviesToDb(movies: List<MovieItem>, category: String) {
        val realm = RealmHelper.getInstance()
        realm.executeTransaction { r ->
            r.where(MovieEntity::class.java)
                .equalTo("category", category)
                .findAll()
                .deleteAllFromRealm()

            movies.forEach { movie ->
                val entity = MovieEntity(
                    id = movie.id,
                    title = movie.title,
                    overview = movie.overview,
                    posterPath = movie.posterPath,
                    backdropPath = movie.backdropPath,
                    releaseDate = movie.releaseDate,
                    voteAverage = movie.voteAverage,
                    voteCount = movie.voteCount,
                    popularity = movie.popularity,
                    category = category
                )
                r.insertOrUpdate(entity)
            }
        }
        realm.close()
    }

    private fun getHomeDataFromDb(): HomeData {
        val realm = RealmHelper.getInstance()
        val bookmarkedIds = getBookmarkedIds()

        val trending = realm.where(MovieEntity::class.java)
            .equalTo("category", "trending")
            .findAll()
            .map { it.toMovieItem(bookmarkedIds.contains(it.id)) }

        val nowPlaying = realm.where(MovieEntity::class.java)
            .equalTo("category", "now_playing")
            .findAll()
            .map { it.toMovieItem(bookmarkedIds.contains(it.id)) }

        realm.close()
        return HomeData(trending, nowPlaying)
    }

    private fun getBookmarkedIds(): Set<Int> {
        val realm = RealmHelper.getInstance()
        val ids = realm.where(BookmarkEntity::class.java)
            .findAll()
            .map { it.id }
            .toSet()
        realm.close()
        return ids
    }

    private fun MovieEntity.toMovieItem(isBookmarked: Boolean = false) = MovieItem(
        id = id,
        title = title,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseDate = releaseDate,
        voteAverage = voteAverage,
        voteCount = voteCount,
        popularity = popularity,
        isBookmarked = isBookmarked
    )
}

