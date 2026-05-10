package com.example.leveluplife.data.model

import kotlin.math.roundToInt

data class RewardResult(val xpEarned: Int, val updatedStats: UserStats)

object RewardCalculator {

    fun apply(stats: UserStats, category: TaskCategory, difficulty: TaskDifficulty): RewardResult {
        val xpEarned = (category.xpReward * difficulty.multiplier).roundToInt()
        val (xp, level, maxXp) = GamificationRules.applyLevelUp(
            stats.currentXp + xpEarned, stats.level, stats.maxXp
        )
        val intelligence = stats.intelligence + if (category.statBonus == StatType.INTELLIGENCE) category.statBonusValue else 0
        val strength     = stats.strength     + if (category.statBonus == StatType.STRENGTH)     category.statBonusValue else 0
        val health       = stats.health       + if (category.statBonus == StatType.HEALTH)        category.statBonusValue else 0
        val newMaxHp     = GamificationRules.computeMaxHp(level, health)
        val newHp        = minOf(newMaxHp, stats.hp + category.hpRestore)
        return RewardResult(
            xpEarned    = xpEarned,
            updatedStats = stats.copy(
                level        = level,
                currentXp    = xp,
                maxXp        = maxXp,
                intelligence = intelligence,
                strength     = strength,
                health       = health,
                maxHp        = newMaxHp,
                hp           = newHp
            )
        )
    }
}
