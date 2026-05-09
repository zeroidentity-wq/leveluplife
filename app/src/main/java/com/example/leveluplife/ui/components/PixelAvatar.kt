package com.example.leveluplife.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leveluplife.ui.theme.PixelBlood
import com.example.leveluplife.ui.theme.PixelCyan
import com.example.leveluplife.ui.theme.PixelGold
import com.example.leveluplife.ui.theme.PixelGreen
import com.example.leveluplife.ui.theme.PixelLightGray
import com.example.leveluplife.ui.theme.PixelOrange
import com.example.leveluplife.ui.theme.PixelPurple
import com.example.leveluplife.ui.theme.PixelRed
import com.example.leveluplife.ui.theme.PixelYellow
import kotlinx.coroutines.delay

// ─────────────────────────────────────────────────────────────────────────────
// Model intern
// ─────────────────────────────────────────────────────────────────────────────

private data class SpriteData(
    /** Lista de cadre — fiecare cadru e o lista de linii text. */
    val frames: List<List<String>>,
    val color: Color,
    /** Milisecunde intre cadre. */
    val frameDelayMs: Long
)

// ─────────────────────────────────────────────────────────────────────────────
// Composable principal
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Sprite animat al personajului.
 *
 * Ciclul de frame-uri este coordonat de un [LaunchedEffect] cu `while(true)` +
 * `delay()`. Viteza animatiei variaza per clasa:
 *   - NOVICE:    1000ms (bored idle)
 *   - AVENTURIER: 500ms (active walk)
 *   - BERSERKER:  250ms (rage — cel mai rapid)
 *   - ARHMAG:    280ms (magie intensa)
 *
 * Cadrele se reseteaza la 0 cand [characterClass] se schimba
 * (ex: personajul trece de la AVENTURIER la RANIT GRAV dupa penalizare).
 */
@Composable
fun PixelAvatar(
    hpPercent: Float,
    level: Int,
    characterClass: String,
    modifier: Modifier = Modifier
) {
    val sprite = resolveSprite(hpPercent, level, characterClass)

    // Reseteaza frame-ul la 0 cand sprite-ul se schimba (clasa/HP diferit)
    var frameIndex by remember(sprite) { mutableIntStateOf(0) }

    LaunchedEffect(sprite) {
        while (true) {
            delay(sprite.frameDelayMs)
            frameIndex = (frameIndex + 1) % sprite.frames.size
        }
    }

    val currentFrame = sprite.frames[frameIndex]

    Column(
        modifier = modifier
            .border(width = 1.dp, color = sprite.color.copy(alpha = 0.5f))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        currentFrame.forEach { line ->
            Text(
                text = line,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = sprite.color
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = characterClass,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            color = sprite.color.copy(alpha = 0.80f)
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Logica de selectie sprite
// ─────────────────────────────────────────────────────────────────────────────

private fun resolveSprite(hpPercent: Float, level: Int, characterClass: String): SpriteData =
    when {
        hpPercent <= 0f             -> SpriteData(DECEASED,    PixelBlood,    1200L)
        hpPercent < 0.15f           -> SpriteData(MURIBUND,    PixelRed,       280L)
        hpPercent < 0.30f           -> SpriteData(RANIT,       PixelRed,       500L)
        characterClass == "ARHMAG"    -> SpriteData(ARHMAG,      PixelPurple,   280L)
        characterClass == "VRAJITOR"  -> SpriteData(VRAJITOR,    PixelPurple,   380L)
        characterClass == "BERSERKER" -> SpriteData(BERSERKER,   PixelOrange,   250L)
        characterClass == "RAZBOINIC" -> SpriteData(RAZBOINIC,   PixelOrange,   380L)
        characterClass == "CAMPION"   -> SpriteData(CAMPION,     PixelYellow,   420L)
        characterClass == "PALADIN"   -> SpriteData(PALADIN,     PixelYellow,   500L)
        characterClass == "LEGENDA"   -> SpriteData(LEGENDA,     PixelGold,     360L)
        level >= 5                    -> SpriteData(EROU,        PixelCyan,     420L)
        level >= 3                    -> SpriteData(AVENTURIER,  PixelGreen,    500L)
        level >= 2                    -> SpriteData(EXPLORATOR,  PixelGreen,    650L)
        else                          -> SpriteData(NOVICE,      PixelLightGray,1000L)
    }

// ─────────────────────────────────────────────────────────────────────────────
// Definitii frame-uri
//
// Conventia vizuala a liniilor:
//   Linia 1 = cap (O, ^, x, etc.)
//   Linia 2 = trunchi / brate / arma
//   Linia 3 = picioare / efect de sol
//
// Animatii:
//   Melee  → arma se misca stanga ↔ dreapta
//   Magic  → scantei * apar/dispar in jurul corpului
//   Tank   → scutul [ se deplaseaza
//   Ranit  → postura instabila
// ─────────────────────────────────────────────────────────────────────────────

/** HP = 0. Puls lent, inelar. */
private val DECEASED = listOf(
    listOf("(X)", "+++", "..."),
    listOf("[X]", "---", "...")
)

/** HP < 15%. Oscileaza frenetic — personajul se prabuseste. */
private val MURIBUND = listOf(
    listOf("[x]", "|!|", ">-/"),
    listOf("[x]", "|!|", "/-<")
)

/** HP 15-30%. Mers schiopatat. */
private val RANIT = listOf(
    listOf("[o]", "|!|", "/ ."),
    listOf("[o]", "|!|", ". \\")
)

/** Nivel 1. Idle bored — picioarele se misca usor. */
private val NOVICE = listOf(
    listOf("(^)", "| |", "/ \\"),
    listOf("(^)", "| |", "|  |")
)

/** Nivel 2. Walking — bratul indica directia de mers. */
private val EXPLORATOR = listOf(
    listOf(" o ", "\\|>", "/ \\"),
    listOf(" o ", "<|/", "/ \\")
)

/** Nivel 3-4. Aventurier cu sabie — atac stanga/dreapta. */
private val AVENTURIER = listOf(
    listOf("_o/", "|H|", "/^\\"),
    listOf("\\o_", "|H|", "/^\\")
)

/** RAZBOINIC. Lovitura de sabie ampla. */
private val RAZBOINIC = listOf(
    listOf("[O]/", " |H|", " /^\\"),
    listOf("\\[O]", " |H|", " /^\\")
)

/** BERSERKER. Rage — 3 cadre rapide, sabie in toate directiile. */
private val BERSERKER = listOf(
    listOf("![O]/",  " |H| ", " /^\\ "),
    listOf("[O]! ",  "/|H| ", " /^\\ "),
    listOf("![O]!",  " |H\\", " /^\\ ")
)

/** VRAJITOR. Scantei * apar rotativ in jurul corpului. */
private val VRAJITOR = listOf(
    listOf("*(O) ", " |~| ", " / \\ "),
    listOf(" (O)*", " |~| ", " / \\ "),
    listOf(" (O) ", "*|~|*", " / \\ ")
)

/** ARHMAG. Magie intensa — * se misca si sus si jos simultan. */
private val ARHMAG = listOf(
    listOf("*(O)*", " |~| ", " / \\ "),
    listOf(" (O) ", "*|~|*", " / \\ "),
    listOf("*(O)*", " |~| ", "*/\\ *")
)

/** PALADIN. Scut ridicat / coborat. */
private val PALADIN = listOf(
    listOf(" {O} ", "[|+| ", " /^\\ "),
    listOf(" {O} ", " |+|]", " /^\\ ")
)

/** CAMPION. Scut full activ — pozitie de aparare. */
private val CAMPION = listOf(
    listOf("<{O}>", " |+| ", " /^\\ "),
    listOf(" {O} ", "[|+|]", " /^\\ ")
)

/** EROU (nivel 5+). Sabie rapida alternand. */
private val EROU = listOf(
    listOf("[O] ", "/H| ", "/^\\ "),
    listOf(" [O]", " |H\\", " /^\\")
)

/** LEGENDA (nivel 8+, aur). Aura pulsand in 3 directii. */
private val LEGENDA = listOf(
    listOf("*[O]*", " |@| ", " /X\\ "),
    listOf(" [O] ", "*|@|*", " /X\\ "),
    listOf("*[O]*", " |@| ", "*/X\\*")
)
