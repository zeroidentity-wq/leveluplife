package com.example.leveluplife.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leveluplife.data.model.Achievements
import com.example.leveluplife.data.model.TaskCategory
import com.example.leveluplife.ui.components.DungeonBox
import com.example.leveluplife.ui.components.DungeonDivider
import com.example.leveluplife.ui.components.ScanlineOverlay
import com.example.leveluplife.ui.theme.PixelBlack
import com.example.leveluplife.ui.theme.PixelCyan
import com.example.leveluplife.ui.theme.PixelGold
import com.example.leveluplife.ui.theme.PixelGray
import com.example.leveluplife.ui.theme.PixelGreen
import com.example.leveluplife.ui.theme.PixelOrange
import com.example.leveluplife.ui.theme.PixelRed
import com.example.leveluplife.ui.theme.PixelWhite
import com.example.leveluplife.ui.theme.PixelYellow
import com.example.leveluplife.util.buildExportIntent
import com.example.leveluplife.viewmodel.StatisticsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatisticsScreen(viewModel: StatisticsViewModel, onBack: () -> Unit) {
    val context   = LocalContext.current
    val statsData by viewModel.statsData.collectAsState()
    val tasks     by viewModel.activeTasks.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.refresh()
        viewModel.loadActiveTasks()
    }

    Box(modifier = Modifier.fillMaxSize().background(PixelBlack)) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "[< INAPOI]",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = PixelBlack,
                    modifier = Modifier
                        .background(PixelGreen)
                        .clickable { onBack() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
                Text(
                    text = "< CHRONICLES >",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = PixelGold
                )
                Text(
                    text = "[EXPORT]",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = PixelBlack,
                    modifier = Modifier
                        .background(PixelCyan)
                        .clickable {
                            val sd = statsData ?: return@clickable
                            val intent = buildExportIntent(
                                context    = context,
                                userStats  = sd.userStats,
                                history    = sd.recentHistory,
                                activeTasks = tasks
                            )
                            context.startActivity(Intent.createChooser(intent, "Exporta backup"))
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (statsData == null) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Incarcare date...", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelGray)
                }
                return@Column
            }

            val sd = statsData!!

            // ── Progres general ───────────────────────────────────────────────
            DungeonBox(title = "PROGRES", borderColor = PixelGreen, modifier = Modifier.fillMaxWidth()) {
                StatRow("QUESTS COMPLETATE", "${sd.totalCompleted}", PixelGreen)
                StatRow("XP TOTAL CASTIGAT", "${sd.totalXpEarned} XP", PixelYellow)
                StatRow("NIVEL CURENT", "LVL ${sd.userStats.level}", PixelCyan)
                StatRow("HP CURENT", "${sd.userStats.hp} / ${sd.userStats.maxHp}", PixelRed)
                StatRow("STREAK CURENT", "${sd.userStats.currentStreak} ZILE", PixelOrange)
                StatRow("BEST STREAK", "${sd.userStats.bestStreak} ZILE", PixelGold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ── Breakdown categorii ───────────────────────────────────────────
            DungeonBox(title = "PE CATEGORII", borderColor = PixelCyan, modifier = Modifier.fillMaxWidth()) {
                TaskCategory.entries.forEach { cat ->
                    val count = sd.categoryBreakdown[cat.name] ?: 0
                    val icon = when (cat) {
                        TaskCategory.LEARNING -> "[>>]"
                        TaskCategory.SPORT    -> "[**]"
                        TaskCategory.HEALTH   -> "[++]"
                        TaskCategory.WORK     -> "[##]"
                        TaskCategory.CREATIVE -> "[~~]"
                        TaskCategory.OTHER    -> "[??]"
                    }
                    StatRow("$icon ${cat.displayName}", "$count completate", PixelWhite)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ── Realizari ─────────────────────────────────────────────────────
            val unlockedCount = sd.unlockedAchievements.size
            val totalCount    = Achievements.ALL.size
            DungeonBox(
                title = "REALIZARI ($unlockedCount/$totalCount)",
                borderColor = PixelGold,
                modifier = Modifier.fillMaxWidth()
            ) {
                viewModel.allAchievements(sd.unlockedAchievements).forEach { (ach, isUnlocked) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${ach.icon} ${ach.title}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (isUnlocked) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.sp,
                            color = if (isUnlocked) PixelGold else PixelGray
                        )
                        Text(
                            text = if (isUnlocked) "[X]" else "[ ]",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = if (isUnlocked) PixelGold else PixelGray
                        )
                    }
                    if (!isUnlocked) {
                        Text(
                            text = "  ${ach.description}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            color = PixelGray.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ── Completari recente ────────────────────────────────────────────
            if (sd.recentHistory.isNotEmpty()) {
                DungeonBox(title = "COMPLETATE RECENT", borderColor = PixelGray, modifier = Modifier.fillMaxWidth()) {
                    sd.recentHistory.forEach { entry ->
                        val dateStr = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
                            .format(Date(entry.completedAt))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = entry.title,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = PixelWhite,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "+${entry.xpEarned}XP  $dateStr",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = PixelYellow.copy(alpha = 0.7f)
                            )
                        }
                        DungeonDivider()
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        ScanlineOverlay(modifier = Modifier.matchParentSize())
    }
}

@Composable
private fun StatRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGray)
        Text(text = value, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = valueColor)
    }
}
