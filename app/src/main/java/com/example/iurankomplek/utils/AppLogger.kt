package com.example.iurankomplek.utils

import android.util.Log

/**
 * Application-wide logging facade.
 *
 * Delegates to android.util.Log on real devices so Logcat behavior is preserved. Every call is
 * wrapped in a try/catch so unit tests running on a plain JVM (without Robolectric shadows for
 * android.util.Log) do not crash on the "Method ... not mocked" RuntimeException.
 */
object AppLogger {
    private fun safe(block: () -> Int): Int = try { block() } catch (_: Throwable) { -1 }

    fun d(tag: String, msg: String) = safe { Log.d(tag, msg) }
    fun d(tag: String, msg: String, tr: Throwable) = safe { Log.d(tag, msg, tr) }
    fun i(tag: String, msg: String) = safe { Log.i(tag, msg) }
    fun w(tag: String, msg: String) = safe { Log.w(tag, msg) }
    fun w(tag: String, msg: String, tr: Throwable?) = safe { Log.w(tag, msg, tr) }
    fun e(tag: String, msg: String, tr: Throwable?) = safe { Log.e(tag, msg, tr) }
    fun v(tag: String, msg: String) = safe { Log.v(tag, msg) }
}
