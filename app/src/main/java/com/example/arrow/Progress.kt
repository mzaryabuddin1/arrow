package com.example.arrow

import android.content.Context

/** Saves the highest cleared level. Levels unlock one after another. */
class Progress(context: Context) {
    private val prefs = context.getSharedPreferences("arrow_progress", Context.MODE_PRIVATE)

    var cleared: Int
        get() = prefs.getInt("cleared", 0)
        private set(v) = prefs.edit().putInt("cleared", v).apply()

    fun markCleared(level: Int): Int {
        if (level > cleared) cleared = level
        return cleared
    }
}
