package com.example.leveluplife.data.model

enum class TaskCategory(
    val displayName: String,
    val xpReward: Int,
    val statBonus: StatType,
    val statBonusValue: Int,
    val hpPenalty: Int = 10,
    val hpRestore: Int = 0
) {
    LEARNING("Invatare", xpReward = 30, statBonus = StatType.INTELLIGENCE, statBonusValue = 3),
    SPORT("Sport",       xpReward = 25, statBonus = StatType.STRENGTH,     statBonusValue = 3),
    HEALTH("Sanatate",   xpReward = 20, statBonus = StatType.HEALTH,       statBonusValue = 3, hpRestore = 15),
    WORK("Munca",        xpReward = 35, statBonus = StatType.INTELLIGENCE, statBonusValue = 2),
    CREATIVE("Creatie",  xpReward = 20, statBonus = StatType.HEALTH,       statBonusValue = 2),
    OTHER("Altele",      xpReward = 10, statBonus = StatType.STRENGTH,     statBonusValue = 1)
}
