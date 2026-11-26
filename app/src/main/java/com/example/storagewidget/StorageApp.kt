package com.example.storagewidget

import android.app.Application
import android.content.ComponentCallbacks
import android.content.res.Configuration

class StorageApp : Application() {
    override fun onCreate() {
        super.onCreate()
        registerComponentCallbacks(object : ComponentCallbacks {
            override fun onConfigurationChanged(newConfig: Configuration) {
                StorageWidgetProvider.refreshAll(this@StorageApp)
            }

            override fun onLowMemory() = Unit
        })
    }
}
