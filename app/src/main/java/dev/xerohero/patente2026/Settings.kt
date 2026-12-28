package dev.xerohero.patente2026

import android.content.Context

/** App preferences. Kept apart from [Progress] so that a progress reset leaves them alone. */
class Settings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var showExplanations: Boolean
        get() = prefs.getBoolean("explanations", true)
        set(value) = prefs.edit().putBoolean("explanations", value).apply()
}
