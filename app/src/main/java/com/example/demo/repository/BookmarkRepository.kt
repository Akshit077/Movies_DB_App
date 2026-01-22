package com.example.demo.repository

import com.example.demo.data.MovieItem
import com.example.demo.data.local.BookmarkEntity
import com.example.demo.data.local.RealmHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BookmarkRepository {

    // Add movie to bookmarks
    suspend fun addBookmark(movie: MovieItem) {
        withContext(Dispatchers.IO) {
            val realm = RealmHelper.getInstance()
            realm.executeTransaction { r ->
                val entity = BookmarkEntity(
                    id = movie.id,
                    title = movie.title,
                    overview = movie.overview,
                    posterPath = movie.posterPath,
                    backdropPath = movie.backdropPath,
                    releaseDate = movie.releaseDate,
                    voteAverage = movie.voteAverage,
                    voteCount = movie.voteCount,
                    bookmarkedAt = System.currentTimeMillis()
                )
                r.insertOrUpdate(entity)
            }
            realm.close()
        }
    }

    // Remove movie from bookmarks
    suspend fun removeBookmark(movieId: Int) {
        withContext(Dispatchers.IO) {
            val realm = RealmHelper.getInstance()
            realm.executeTransaction { r ->
                r.where(BookmarkEntity::class.java)
                    .equalTo("id", movieId)
                    .findFirst()
                    ?.deleteFromRealm()
            }
            realm.close()
        }
    }

    // Toggle bookmark
    suspend fun toggleBookmark(movie: MovieItem): Boolean {
        return withContext(Dispatchers.IO) {
            val realm = RealmHelper.getInstance()
            val existing = realm.where(BookmarkEntity::class.java)
                .equalTo("id", movie.id)
                .findFirst()

            val isBookmarked = if (existing != null) {
                realm.executeTransaction { r ->
                    r.where(BookmarkEntity::class.java)
                        .equalTo("id", movie.id)
                        .findFirst()
                        ?.deleteFromRealm()
                }
                false
            } else {
                realm.executeTransaction { r ->
                    val entity = BookmarkEntity(
                        id = movie.id,
                        title = movie.title,
                        overview = movie.overview,
                        posterPath = movie.posterPath,
                        backdropPath = movie.backdropPath,
                        releaseDate = movie.releaseDate,
                        voteAverage = movie.voteAverage,
                        voteCount = movie.voteCount,
                        bookmarkedAt = System.currentTimeMillis()
                    )
                    r.insertOrUpdate(entity)
                }
                true
            }
            realm.close()
            isBookmarked
        }
    }

    // Get all bookmarked movies
    suspend fun getBookmarks(): List<MovieItem> {
        return withContext(Dispatchers.IO) {
            val realm = RealmHelper.getInstance()
            val bookmarks = realm.where(BookmarkEntity::class.java)
                .sort("bookmarkedAt", io.realm.Sort.DESCENDING)
                .findAll()
                .map { it.toMovieItem() }
            realm.close()
            bookmarks
        }
    }

    // Check if movie is bookmarked
    suspend fun isBookmarked(movieId: Int): Boolean {
        return withContext(Dispatchers.IO) {
            val realm = RealmHelper.getInstance()
            val exists = realm.where(BookmarkEntity::class.java)
                .equalTo("id", movieId)
                .findFirst() != null
            realm.close()
            exists
        }
    }

    private fun BookmarkEntity.toMovieItem() = MovieItem(
        id = id,
        title = title,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseDate = releaseDate,
        voteAverage = voteAverage,
        voteCount = voteCount,
        isBookmarked = true
    )
}

