package com.example.leveluplife.data.model

object StreakCalculator {

    fun compute(currentStreak: Int, lastStreakDate: String, today: String, yesterday: String): Int =
        when (lastStreakDate) {
            today     -> currentStreak
            yesterday -> currentStreak + 1
            else      -> 1
        }
}
