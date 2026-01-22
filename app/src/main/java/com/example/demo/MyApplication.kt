package com.example.demo

import android.app.Application
import com.example.demo.data.local.RealmHelper

class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        RealmHelper.init(this)
    }
}

