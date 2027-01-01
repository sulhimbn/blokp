package com.example.iurankomplek

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class with Hilt dependency injection support.
 * This is the entry point for the app's dependency injection graph.
 * 
 * Also loads SQLCipher native library for encrypted database support.
 */
@HiltAndroidApp
class BlokPApplication : Application() {
    // SQLCipher's native library is loaded lazily by TransactionDatabase when the
    // encrypted transaction database is first opened. Loading it at startup is
    // unnecessary for code paths that never touch the transaction database.
}
