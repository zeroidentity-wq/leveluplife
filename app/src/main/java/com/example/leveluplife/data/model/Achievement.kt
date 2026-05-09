package com.example.leveluplife.data.model

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: String
)

object Achievements {
    val FIRST_QUEST     = Achievement("first_quest",     "PRIMUL QUEST",  "Completeaza primul quest",              "[*]")
    val VETERAN         = Achievement("quests_10",       "VETERAN",       "10 quest-uri completate",               "[**]")
    val CHAMPION        = Achievement("quests_50",       "CAMPION",       "50 quest-uri completate",               "[***]")
    val LEVEL_5         = Achievement("level_5",         "EROU NASCUT",   "Atinge nivelul 5",                      "[^]")
    val LEVEL_10        = Achievement("level_10",        "LEGENDA",       "Atinge nivelul 10",                     "[^^]")
    val STREAK_3        = Achievement("streak_3",        "CONSECVENT",    "Mentine un streak de 3 zile",           "[!]")
    val STREAK_7        = Achievement("streak_7",        "DEDICAT",       "Mentine un streak de 7 zile",           "[!!]")
    val STREAK_14       = Achievement("streak_14",       "FANATIST",      "Mentine un streak de 14 zile",          "[!!!]")
    val HARD_QUEST      = Achievement("hard_quest",      "CURAJOS",       "Completeaza un quest dificil",          "[#]")
    val ALL_CATEGORIES  = Achievement("all_categories",  "JACK OF ALL",   "Quest din fiecare categorie",           "[~]")

    val ALL = listOf(FIRST_QUEST, VETERAN, CHAMPION, LEVEL_5, LEVEL_10,
                     STREAK_3, STREAK_7, STREAK_14, HARD_QUEST, ALL_CATEGORIES)
}
