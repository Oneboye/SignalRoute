package com.example.signalroute

import android.app.Application

class MonApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        setupGlobalUncaughtExceptionHandler()
    }

    private fun setupGlobalUncaughtExceptionHandler() {
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            throwable.printStackTrace()
            System.exit(1)
        }
    }
}