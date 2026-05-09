package com.example.leveluplife.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.leveluplife.ui.theme.PixelBlood
import com.example.leveluplife.ui.theme.PixelCyan
import com.example.leveluplife.ui.theme.PixelGold
import com.example.leveluplife.ui.theme.PixelGreen
import com.example.leveluplife.ui.theme.PixelLightGray
import com.example.leveluplife.ui.theme.PixelOrange
import com.example.leveluplife.ui.theme.PixelPurple
import com.example.leveluplife.ui.theme.PixelRed
import com.example.leveluplife.ui.theme.PixelYellow

// ─────────────────────────────────────────────────────────────────────────────
// Mapping clase joc → fișier sprite sheet
//
// Fișierele PNG trebuie puse în `res/drawable-nodpi/` (fără scaling pe densitate).
// Format așteptat: strip orizontal, toate frame-urile aceeași dimensiune.
// Default pentru pack-ul Zerie Tiny RPG: 100×100 px, 4 frame-uri idle.
//
// Dacă un fișier nu există încă în drawable-nodpi, PixelAvatarSmart va face
// fallback automat pe sprite-ul ASCII vechi din PixelAvatar.
// ─────────────────────────────────────────────────────────────────────────────

private data class SpriteConfig(
    val resourceName: String,
    val frameCount: Int,
    val frameSize: Int = 100,
    val frameDelayMs: Long = 160L,
    val accentColor: Color
)

/**
 * Returnează configurația sprite-ului pentru clasa curentă, sau `null` dacă nu
 * există un PNG corespunzător în `res/drawable-nodpi/`.
 *
 * Numele fișierelor sunt stabile — tu descarci pack-ul Zerie și redenumești
 * personajele alese conform acestor convenții.
 */
// Mapping final — Zerie Tiny RPG (Free Soldier&Orc):
//   NOVICE      = Soldier-Idle       (6 frames)
//   EXPLORATOR  = Soldier-Walk       (8 frames)
//   AVENTURIER  = Soldier-Attack01   (6 frames)
//   EROU        = Soldier-Attack02   (6 frames)
//   RAZBOINIC   = Orc-Attack01       (6 frames)
//   BERSERKER   = Orc-Attack02       (6 frames)
//   VRAJITOR    = Orc-Idle           (6 frames)
//   ARHMAG      = Orc-Walk           (8 frames)
//   PALADIN     = Soldier-Attack02   (6 frames, slow)
//   CAMPION     = Soldier-Attack03   (9 frames)
//   LEGENDA     = Soldier-Attack03   (9 frames, rapid)
//   RANIT       = Soldier-Hurt       (4 frames)
//   MURIBUND    = Orc-Hurt           (4 frames)
//   DECEASED    = Soldier-Death      (4 frames)
private fun spriteConfigFor(
    hpPercent: Float,
    level: Int,
    characterClass: String
): SpriteConfig = when {
    hpPercent <= 0f   -> SpriteConfig("sprite_deceased",   frameCount = 4, frameDelayMs = 1200L, accentColor = PixelBlood)
    hpPercent < 0.15f -> SpriteConfig("sprite_muribund",   frameCount = 4, frameDelayMs = 280L,  accentColor = PixelRed)
    hpPercent < 0.30f -> SpriteConfig("sprite_ranit",      frameCount = 4, frameDelayMs = 400L,  accentColor = PixelRed)
    characterClass == "ARHMAG"    -> SpriteConfig("sprite_arhmag",    frameCount = 8, frameDelayMs = 110L, accentColor = PixelPurple)
    characterClass == "VRAJITOR"  -> SpriteConfig("sprite_vrajitor",  frameCount = 6, frameDelayMs = 220L, accentColor = PixelPurple)
    characterClass == "BERSERKER" -> SpriteConfig("sprite_berserker", frameCount = 6, frameDelayMs = 90L,  accentColor = PixelOrange)
    characterClass == "RAZBOINIC" -> SpriteConfig("sprite_razboinic", frameCount = 6, frameDelayMs = 130L, accentColor = PixelOrange)
    characterClass == "CAMPION"   -> SpriteConfig("sprite_campion",   frameCount = 9, frameDelayMs = 150L, accentColor = PixelYellow)
    characterClass == "PALADIN"   -> SpriteConfig("sprite_paladin",   frameCount = 6, frameDelayMs = 200L, accentColor = PixelYellow)
    characterClass == "LEGENDA"   -> SpriteConfig("sprite_legenda",   frameCount = 9, frameDelayMs = 100L, accentColor = PixelGold)
    level >= 5 -> SpriteConfig("sprite_erou",        frameCount = 6, frameDelayMs = 120L, accentColor = PixelCyan)
    level >= 3 -> SpriteConfig("sprite_aventurier",  frameCount = 6, frameDelayMs = 130L, accentColor = PixelGreen)
    level >= 2 -> SpriteConfig("sprite_explorator",  frameCount = 8, frameDelayMs = 140L, accentColor = PixelGreen)
    else       -> SpriteConfig("sprite_novice",      frameCount = 6, frameDelayMs = 180L, accentColor = PixelLightGray)
}

// ─────────────────────────────────────────────────────────────────────────────
// Smart avatar — sprite sheet dacă există PNG, ASCII fallback dacă nu
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun PixelAvatarSmart(
    hpPercent: Float,
    level: Int,
    characterClass: String,
    modifier: Modifier = Modifier
) {
    val config = spriteConfigFor(hpPercent, level, characterClass)
    val context = LocalContext.current

    @Suppress("DiscouragedApi")
    val resId = context.resources.getIdentifier(
        config.resourceName,
        "drawable",
        context.packageName
    )

    if (resId != 0) {
        SpriteSheetAvatar(
            animation = SpriteAnimation(
                resId = resId,
                frameCount = config.frameCount,
                frameSize = config.frameSize,
                frameDelayMs = config.frameDelayMs
            ),
            minSizeDp = 128,
            label = characterClass,
            labelColor = config.accentColor,
            modifier = modifier
        )
    } else {
        // Fallback: fișierul PNG nu a fost încă adăugat în drawable-nodpi.
        PixelAvatar(
            hpPercent = hpPercent,
            level = level,
            characterClass = characterClass,
            modifier = modifier
        )
    }
}