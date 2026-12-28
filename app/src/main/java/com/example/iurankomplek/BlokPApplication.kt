package com.example.iurankomplek

import android.app.Application

/**
 * Application class with Hilt dependency injection support.
 * This is the entry point for the app's dependency injection graph.
 * 
 * Also loads SQLCipher native library for encrypted database support.
 */
class BlokPApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Load SQLCipher native library for encrypted Room database
        System.loadLibrary("sqlcipher")
    }
}
