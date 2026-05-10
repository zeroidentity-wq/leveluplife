package com.example.leveluplife.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leveluplife.data.model.UserStats
import com.example.leveluplife.ui.theme.PixelBlue
import com.example.leveluplife.ui.theme.PixelGold
import com.example.leveluplife.ui.theme.PixelGreen
import com.example.leveluplife.ui.theme.PixelOrange
import com.example.leveluplife.ui.theme.PixelRed
import com.example.leveluplife.ui.theme.PixelWhite
import com.example.leveluplife.ui.theme.PixelYellow

@Composable
fun CharacterPanel(
    stats: UserStats,
    modifier: Modifier = Modifier,
    soundPlayer: SoundPlayer? = null
) {
    val hpPercent = stats.hp.toFloat() / stats.maxHp.coerceAtLeast(1)
    val isCritical = hpPercent < 0.30f
    val characterClass = resolveCharacterClass(stats, hpPercent)

    // Culoarea HP pulseaza cand HP-ul e critic
    val pulseAlpha = if (isCritical) rememberPulseAlpha(minAlpha = 0.3f, durationMillis = 450) else 1f
    val hpBarColor   = PixelRed.copy(alpha = pulseAlpha)
    val hpTextColor  = if (isCritical) PixelRed.copy(alpha = pulseAlpha) else PixelRed

    // Culoarea titlului panelului: aur la level inalt, verde normal
    val panelBorderColor = if (stats.level >= 8) PixelGold else PixelGreen

    DungeonBox(
        title = characterClass,
        borderColor = panelBorderColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            verticalAlignment = Alignment.Top
        ) {
            // Coloana stanga: sprite sheet PNG daca exista, fallback ASCII altfel.
            // fillMaxHeight + IntrinsicSize.Min pe Row → avatarul creste cu coloana
            // dreapta, adaptandu-se la ecran si la font scale-ul sistemului.
            PixelAvatarSmart(
                hpPercent = hpPercent,
                level = stats.level,
                characterClass = characterClass,
                modifier = Modifier.fillMaxHeight()
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Coloana dreapta: nivel + bare HP/XP + stat chips
            Column(modifier = Modifier.weight(1f)) {

                // Antet: Nivel + HP numeric
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "[ LVL ${stats.level} ]",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (stats.level >= 8) PixelGold else PixelYellow
                    )
                    Text(
                        text = "${stats.hp}/${stats.maxHp} HP",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = hpTextColor
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                StatBarRow(label = "HP", current = stats.hp,       max = stats.maxHp, color = hpBarColor)
                Spacer(modifier = Modifier.height(4.dp))
                StatBarRow(
                    label    = "XP",
                    current  = stats.currentXp,
                    max      = stats.maxXp,
                    color    = PixelYellow,
                    animated = true,
                    onSegmentFilled = { soundPlayer?.playXpTick() }
                )

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${stats.currentXp}/${stats.maxXp} XP",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = PixelYellow.copy(alpha = 0.50f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Stat chips INT / STR / VIT
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    PixelStatChip(label = "INT", value = stats.intelligence, color = PixelBlue)
                    PixelStatChip(label = "STR", value = stats.strength,     color = PixelOrange)
                    PixelStatChip(label = "VIT", value = stats.health,       color = PixelGreen)
                }

                // Streak (afisata doar cand e activa)
                if (stats.currentStreak > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        Text(
                            text = "[!!] STREAK: ${stats.currentStreak} ${if (stats.currentStreak == 1) "ZI" else "ZILE"}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = PixelOrange
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Logica de determinare a clasei personajului bazata pe statistici
// ─────────────────────────────────────────────────────────────────────────────

private fun resolveCharacterClass(stats: UserStats, hpPercent: Float): String {
    if (hpPercent <= 0f)    return "DECEDAT"
    if (hpPercent < 0.15f) return "MURIBUND"
    if (hpPercent < 0.30f) return "RANIT GRAV"

    val int = stats.intelligence
    val str = stats.strength
    val vit = stats.health
    val threshold = 5  // diferenta minima pentru a fi considerat "dominant"

    return when {
        int >= str + threshold && int >= vit + threshold ->
            if (stats.level >= 6) "ARHMAG"    else "VRAJITOR"
        str >= int + threshold && str >= vit + threshold ->
            if (stats.level >= 6) "BERSERKER" else "RAZBOINIC"
        vit >= int + threshold && vit >= str + threshold ->
            if (stats.level >= 6) "CAMPION"   else "PALADIN"
        stats.level >= 8 -> "LEGENDA"
        stats.level >= 5 -> "EROU"
        stats.level >= 3 -> "AVENTURIER"
        stats.level >= 2 -> "EXPLORATOR"
        else             -> "NOVICE"
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Componente interne
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StatBarRow(
    label: String,
    current: Int,
    max: Int,
    color: Color,
    animated: Boolean = false,
    onSegmentFilled: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text       = label,
            fontFamily = FontFamily.Monospace,
            fontSize   = 10.sp,
            fontWeight = FontWeight.Bold,
            color      = color,
            modifier   = Modifier.width(24.dp)
        )
        PixelProgressBar(
            current         = current,
            max             = max,
            color           = color,
            height          = 12.dp,
            segments        = 16,
            animated        = animated,
            onSegmentFilled = onSegmentFilled,
            modifier        = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PixelStatChip(label: String, value: Int, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(horizontal = 4.dp)
    ) {
        Text(
            text = "[$label]",
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            color = color.copy(alpha = 0.7f)
        )
        Text(
            text = value.toString(),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = PixelWhite
        )
    }
}
