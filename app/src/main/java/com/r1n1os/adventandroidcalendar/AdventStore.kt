package com.r1n1os.adventandroidcalendar

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.time.Month

/** Keeps track of opened doors (saved on the device) and decides which doors may be opened. */
class AdventStore(context: Context) {
    private val prefs = context.getSharedPreferences("advent", Context.MODE_PRIVATE)

    var opened by mutableStateOf(
        prefs.getStringSet("opened", emptySet())!!.mapNotNull { it.toIntOrNull() }.toSet()
    )
        private set

    /** Preview mode unlocks every door so the app can be tried outside of December. */
    var preview by mutableStateOf(prefs.getBoolean("preview", false))
        private set

    fun open(day: Int) {
        opened = opened + day
        prefs.edit().putStringSet("opened", opened.map { it.toString() }.toSet()).apply()
    }

    fun setPreview(value: Boolean) {
        preview = value
        prefs.edit().putBoolean("preview", value).apply()
    }

    fun reset() {
        opened = emptySet()
        prefs.edit().remove("opened").apply()
    }

    /** A door can be opened from its own day onward during December. */
    fun isUnlocked(day: Int): Boolean {
        if (preview) return true
        val today = LocalDate.now()
        return today.month == Month.DECEMBER && today.dayOfMonth >= day
    }
}
