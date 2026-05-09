package com.example.leveluplife.data.model

enum class TaskDifficulty(val displayName: String, val multiplier: Float) {
    EASY("Usor",    0.75f),
    NORMAL("Normal", 1.0f),
    HARD("Dificil", 1.5f)
}
