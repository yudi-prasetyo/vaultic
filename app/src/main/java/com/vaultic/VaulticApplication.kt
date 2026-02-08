package com.vaultic

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class VaulticApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
    }
}
