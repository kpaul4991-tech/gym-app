package com.kanai.gymapp

import android.content.Context

class Progress(context: Context) {
    private val prefs = context.getSharedPreferences("gym", Context.MODE_PRIVATE)

    private fun key(day: Int, date: String) = "done_${date}_$day"

    fun getDone(day: Int, date: String): Int = prefs.getInt(key(day, date), 0)

    fun setDone(day: Int, date: String, value: Int) {
        prefs.edit().putInt(key(day, date), value).apply()
    }
}
