package com.example.demo.data.local

import android.app.Application
import io.realm.Realm
import io.realm.RealmConfiguration

object RealmHelper {

    fun init(application: Application) {
        Realm.init(application)
        val config = RealmConfiguration.Builder()
            .name("movies.realm")
            .schemaVersion(1)
            .deleteRealmIfMigrationNeeded()
            .build()
        Realm.setDefaultConfiguration(config)
    }

    fun getInstance(): Realm {
        return Realm.getDefaultInstance()
    }
}

