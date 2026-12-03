package com.example.ui

import android.content.Context
import android.content.pm.ActivityInfo

enum class ScreenOrientationMode(
    val id: String,
    val labelFr: String,
    val androidOrientation: Int
) {
    AUTO("auto", "Auto", ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR),
    LANDSCAPE("landscape", "Paysage", ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE),
    PORTRAIT("portrait", "Portrait", ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT);

    fun next(): ScreenOrientationMode = when (this) {
        AUTO -> LANDSCAPE
        LANDSCAPE -> PORTRAIT
        PORTRAIT -> AUTO
    }

    companion object {
        fun fromId(id: String?): ScreenOrientationMode {
            return entries.firstOrNull { it.id == id } ?: AUTO
        }
    }
}

object OrientationPrefs {
    private const val PREF_NAME = "apex_orientation_prefs"
    private const val KEY_MODE = "screen_orientation_mode"

    fun load(context: Context): ScreenOrientationMode {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return ScreenOrientationMode.fromId(prefs.getString(KEY_MODE, ScreenOrientationMode.AUTO.id))
    }

    fun save(context: Context, mode: ScreenOrientationMode) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MODE, mode.id)
            .apply()
    }
}
