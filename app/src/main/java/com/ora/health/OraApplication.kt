package com.ora.health

import android.app.Application
import com.ora.health.notification.createNotificationChannels
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class OraApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        createNotificationChannels(this)
    }
}
