package com.example.leveluplife.data.prefs

import android.content.Context

class AchievementsPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("achievements", Context.MODE_PRIVATE)

    fun getUnlocked(): Set<String> =
        prefs.getStringSet(KEY_UNLOCKED, emptySet()) ?: emptySet()

    /** Returneaza true daca realizarea a fost deblocata acum (era inchisa inainte). */
    fun unlock(id: String): Boolean {
        val current = getUnlocked().toMutableSet()
        if (id in current) return false
        current.add(id)
        prefs.edit().putStringSet(KEY_UNLOCKED, current).apply()
        return true
    }

    companion object {
        private const val KEY_UNLOCKED = "unlocked_achievements"
    }
}
