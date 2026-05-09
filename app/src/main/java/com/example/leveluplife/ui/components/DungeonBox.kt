package com.example.leveluplife.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leveluplife.ui.theme.PixelCyan
import com.example.leveluplife.ui.theme.PixelDarkGray
import com.example.leveluplife.ui.theme.PixelGreen
import com.example.leveluplife.ui.theme.PixelLightGray

/**
 * Container D&D cu bordura de 2dp si titlu "fieldset" plasat PE bordura.
 *
 * Efect vizual:
 *     < STATS EROU >
 *  ╔══════════════════╗
 *  ║  continut aici   ║
 *  ╚══════════════════╝
 *
 * Titlul taie linia superioara a bordurii, exact ca in cartile de caracter D&D.
 */
@Composable
fun DungeonBox(
    modifier: Modifier = Modifier,
    title: String = "",
    borderColor: Color = PixelGreen,
    content: @Composable ColumnScope.() -> Unit
) {
    val hasTitle = title.isNotEmpty()

    Box(modifier = modifier) {
        // Container principal — pushes down cand are titlu, lasand spatiu pentru label
        Column(
            modifier = Modifier
                .padding(top = if (hasTitle) 9.dp else 0.dp)
                .fillMaxWidth()
                .background(PixelDarkGray)
                .border(width = 2.dp, color = borderColor)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            content = content
        )

        // Titlu fieldset — background PixelDarkGray "taie" bordura vizual
        if (hasTitle) {
            Text(
                text = "< $title >",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = borderColor,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp)
                    .background(PixelDarkGray)
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            )
        }
    }
}

/**
 * Separator de sectiune in stil D&D:
 *   ──[ QUEST LOG ]──────────────
 *
 * Linia de dupa titlu se extinde pana la marginea dreapta.
 */
@Composable
fun DungeonSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = PixelCyan
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "──[ ",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = color.copy(alpha = 0.45f)
        )
        Text(
            text = title,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = color
        )
        Text(
            text = " ]",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = color.copy(alpha = 0.45f)
        )
        // Linie care umple spatiul ramas
        Text(
            text = "─────────────────────────────",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = color.copy(alpha = 0.20f),
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Linie decorativa orizontala simpla, folosita ca separator vizual intre sectiuni.
 */
@Composable
fun DungeonDivider(
    modifier: Modifier = Modifier,
    color: Color = PixelLightGray
) {
    Text(
        text = "─────────────────────────────────────────────────",
        fontFamily = FontFamily.Monospace,
        fontSize = 10.sp,
        color = color.copy(alpha = 0.20f),
        maxLines = 1,
        modifier = modifier.fillMaxWidth()
    )
}
