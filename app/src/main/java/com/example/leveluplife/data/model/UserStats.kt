package com.example.leveluplife.data.model

data class UserStats(
    val level: Int = 1,
    val currentXp: Int = 0,
    val maxXp: Int = 100,
    val hp: Int = 100,
    val maxHp: Int = 100,
    val intelligence: Int = 10,
    val strength: Int = 10,
    val health: Int = 10,
    val currentStreak: Int = 0,
    val lastStreakDate: String = "",
    val bestStreak: Int = 0
)

data class PenaltyInfo(val hpLost: Int, val missedTasks: Int)
