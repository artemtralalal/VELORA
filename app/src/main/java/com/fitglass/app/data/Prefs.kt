package com.fitglass.app.data

import android.content.Context
import java.time.LocalDate

class Prefs(ctx: Context) {
    private val p = ctx.getSharedPreferences("fitglass", Context.MODE_PRIVATE)

    var onboarded: Boolean
        get() = p.getBoolean("onboarded", false)
        set(v) = p.edit().putBoolean("onboarded", v).apply()

    var name: String
        get() = p.getString("name", "") ?: ""
        set(v) = p.edit().putString("name", v).apply()

    var surname: String
        get() = p.getString("surname", "") ?: ""
        set(v) = p.edit().putString("surname", v).apply()

    var age: Int
        get() = p.getInt("age", 18)
        set(v) = p.edit().putInt("age", v).apply()

    var heightCm: Float
        get() = p.getFloat("height", 170f)
        set(v) = p.edit().putFloat("height", v).apply()

    var currentWeight: Float
        get() = p.getFloat("currentWeight", 70f)
        set(v) = p.edit().putFloat("currentWeight", v).apply()

    var targetWeight: Float
        get() = p.getFloat("targetWeight", 70f)
        set(v) = p.edit().putFloat("targetWeight", v).apply()

    var stars: Int
        get() = p.getInt("stars", 0)
        set(v) = p.edit().putInt("stars", v).apply()

    var theme: String
        get() = p.getString("theme", "orange") ?: "orange"
        set(v) = p.edit().putString("theme", v).apply()

    var notificationsEnabled: Boolean
        get() = p.getBoolean("notifications", true)
        set(v) = p.edit().putBoolean("notifications", v).apply()

    var soundsEnabled: Boolean
        get() = p.getBoolean("sounds", true)
        set(v) = p.edit().putBoolean("sounds", v).apply()

    var animationsEnabled: Boolean
        get() = p.getBoolean("animations", true)
        set(v) = p.edit().putBoolean("animations", v).apply()

    var lastSeenVersion: String
        get() = p.getString("lastSeenVersion", "") ?: ""
        set(v) = p.edit().putString("lastSeenVersion", v).apply()

    var avatarEmoji: String
        get() = p.getString("avatar", "🙂") ?: "🙂"
        set(v) = p.edit().putString("avatar", v).apply()

    var dailyExerciseDate: String
        get() = p.getString("dailyExerciseDate", "") ?: ""
        set(v) = p.edit().putString("dailyExerciseDate", v).apply()

    var dailyExerciseDone: String
        get() = p.getString("dailyExerciseDone", "") ?: ""
        set(v) = p.edit().putString("dailyExerciseDone", v).apply()

    fun isMinor(): Boolean = age < 18

    fun addStars(amount: Int) { stars = stars + amount }

    fun ensureDailyReset() {
        val today = LocalDate.now().toString()
        if (dailyExerciseDate != today) {
            dailyExerciseDate = today
            dailyExerciseDone = ""
        }
    }

    fun markExerciseDone(id: String) {
        ensureDailyReset()
        val set = dailyExerciseDone.split(',').filter { it.isNotBlank() }.toMutableSet()
        set.add(id)
        dailyExerciseDone = set.joinToString(",")
    }

    fun isExerciseDone(id: String): Boolean {
        ensureDailyReset()
        return dailyExerciseDone.split(',').contains(id)
    }

    fun clearAll() = p.edit().clear().apply()
}
