package com.abood.store

import android.app.Application
import com.cloudinary.android.MediaManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MyApplication : Application(){

    override fun onCreate() {
        super.onCreate()
        MediaManager.init(this, mapOf(
            "cloud_name" to "dx5mwu081",
            "api_key" to "875989622847592",
            "api_secret" to "1f0JzWRVA6ulc2l3rkIUpvcYc10"
        ))
    }
}

