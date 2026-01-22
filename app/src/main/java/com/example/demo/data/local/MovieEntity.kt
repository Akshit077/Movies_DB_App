package com.example.demo.data.local

import io.realm.RealmObject
import io.realm.annotations.PrimaryKey

open class MovieEntity(
    @PrimaryKey
    var id: Int = 0,
    var title: String = "",
    var overview: String = "",
    var posterPath: String? = null,
    var backdropPath: String? = null,
    var releaseDate: String = "",
    var voteAverage: Double = 0.0,
    var voteCount: Int = 0,
    var popularity: Double = 0.0,
    var originalLanguage: String = "",
    var category: String = "" // "trending" or "now_playing"
) : RealmObject()

open class BookmarkEntity(
    @PrimaryKey
    var id: Int = 0,
    var title: String = "",
    var overview: String = "",
    var posterPath: String? = null,
    var backdropPath: String? = null,
    var releaseDate: String = "",
    var voteAverage: Double = 0.0,
    var voteCount: Int = 0,
    var bookmarkedAt: Long = System.currentTimeMillis()
) : RealmObject()

