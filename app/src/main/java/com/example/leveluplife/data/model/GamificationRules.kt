package com.example.leveluplife.data.model

object GamificationRules {

    fun maxXpForLevel(level: Int): Int = level * GameBalance.XP_PER_LEVEL

    fun computeMaxHp(level: Int, vitality: Int): Int =
        GameBalance.BASE_HP +
        (level - 1) * GameBalance.HP_PER_LEVEL +
        (vitality - GameBalance.BASE_VITALITY) * GameBalance.HP_PER_VITALITY

    /** Scade XP si avanseaza level-ul pana cand xp < maxXp. Returneaza (xp, level, maxXp). */
    fun applyLevelUp(xp: Int, level: Int, maxXp: Int): Triple<Int, Int, Int> {
        var x = xp; var l = level; var m = maxXp
        while (x >= m) { x -= m; l++; m = maxXpForLevel(l) }
        return Triple(x, l, m)
    }
}
