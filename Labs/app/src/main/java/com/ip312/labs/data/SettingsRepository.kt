package com.ip312.labs.data

import android.content.Context

data class GameSettings(
    val speedProgress: Int = 1,
    val maxBugsProgress: Int = 4,
    val bonusProgress: Int = 14,
    val roundProgress: Int = 4,
    val sizeProgress: Int = 4,
    val arachnophobia: Boolean = false
) {
    val maxBugs: Int get() = maxBugsProgress + 1
    val bonusIntervalSeconds: Int get() = bonusProgress + 1
    val roundMinutes: Int get() = roundProgress + 1

    val speedMultiplier: Float get() = 0.5f + (speedProgress + 1) * 0.15f
    val sizeMultiplier: Float get() = 0.5f + (sizeProgress + 1) * 0.1f
}

class SettingsRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("game_settings", Context.MODE_PRIVATE)

    fun load(): GameSettings {
        val defaults = GameSettings()

        return GameSettings(
            speedProgress = prefs.getInt(KEY_SPEED, defaults.speedProgress),
            maxBugsProgress = prefs.getInt(KEY_BUGS, defaults.maxBugsProgress),
            bonusProgress = prefs.getInt(KEY_BONUS, defaults.bonusProgress),
            roundProgress = prefs.getInt(KEY_ROUND, defaults.roundProgress),
            sizeProgress = prefs.getInt(KEY_SIZE, defaults.sizeProgress),
            arachnophobia = prefs.getBoolean(KEY_ARACHNO, defaults.arachnophobia)
        )
    }

    fun update(transform: (GameSettings) -> GameSettings) {
        val s = transform(load())

        prefs.edit()
            .putInt(KEY_SPEED, s.speedProgress)
            .putInt(KEY_BUGS, s.maxBugsProgress)
            .putInt(KEY_BONUS, s.bonusProgress)
            .putInt(KEY_ROUND, s.roundProgress)
            .putInt(KEY_SIZE, s.sizeProgress)
            .putBoolean(KEY_ARACHNO, s.arachnophobia)
            .apply()
    }

    private companion object {
        const val KEY_SPEED = "speed"
        const val KEY_BUGS = "cockroaches"
        const val KEY_BONUS = "bonus"
        const val KEY_ROUND = "round"
        const val KEY_SIZE = "bugSize"
        const val KEY_ARACHNO = "arachnophobia"
    }
}
