package com.example.fe_mtsproject

import android.app.Application
import com.example.fe_mtsproject.data.remote.ApiClient

class MixNMatchApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiClient.init(this)
    }
}
