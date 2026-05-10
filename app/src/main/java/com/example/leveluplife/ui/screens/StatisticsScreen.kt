package com.example.leveluplife.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leveluplife.data.model.Achievements
import com.example.leveluplife.data.model.GameBalance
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
import com.example.leveluplife.viewmodel.DailyXpEntry
import com.example.leveluplife.viewmodel.ImportResult
import com.example.leveluplife.viewmodel.MainViewModel
import com.example.leveluplife.viewmodel.StatisticsViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel,
    mainViewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context      = LocalContext.current
    val statsData    by viewModel.statsData.collectAsState()
    val tasks        by viewModel.activeTasks.collectAsState()
    val dailyXp      by viewModel.dailyXpData.collectAsState()
    val mainUiState  by mainViewModel.uiState.collectAsState()
    val importResult = mainUiState.importResult

    LaunchedEffect(Unit) {
        viewModel.refresh()
        viewModel.loadActiveTasks()
    }

    LaunchedEffect(importResult) {
        if (importResult != null) {
            kotlinx.coroutines.delay(3000)
            mainViewModel.dismissImportResult()
        }
    }

    // File picker for import
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        try {
            val stream = context.contentResolver.openInputStream(uri)
            val json   = stream?.bufferedReader()?.use { it.readText() } ?: return@rememberLauncherForActivityResult
            mainViewModel.importBackup(json)
        } catch (_: Exception) { }
    }

    Box(modifier = Modifier.fillMaxSize().background(PixelBlack)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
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
                    fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PixelBlack,
                    modifier = Modifier.background(PixelGreen).clickable { onBack() }.padding(horizontal = 10.dp, vertical = 6.dp)
                )
                Text("< CHRONICLES >", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PixelGold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "[IMPORT]",
                        fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PixelBlack,
                        modifier = Modifier.background(PixelOrange).clickable { importLauncher.launch("application/json") }.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                    Text(
                        text = "[EXPORT]",
                        fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PixelBlack,
                        modifier = Modifier.background(PixelCyan).clickable {
                            val sd = statsData ?: return@clickable
                            val intent = buildExportIntent(context, sd.userStats, sd.recentHistory, tasks)
                            context.startActivity(Intent.createChooser(intent, "Exporta backup"))
                        }.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }

            // Import result toast
            importResult?.let { result ->
                Spacer(modifier = Modifier.height(6.dp))
                val (msg, color) = when (result) {
                    is ImportResult.Success -> "Import OK: ${result.tasksRestored} questuri restaurate" to PixelGreen
                    is ImportResult.Error   -> "Eroare import: ${result.msg}" to PixelRed
                }
                Row(
                    modifier = Modifier.fillMaxWidth().background(color).padding(8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(msg, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelBlack, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (statsData == null) {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 48.dp), contentAlignment = Alignment.Center) {
                    Text("Incarcare date...", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelGray)
                }
                return@Column
            }

            val sd = statsData!!

            // Progres general
            DungeonBox(title = "PROGRES", borderColor = PixelGreen, modifier = Modifier.fillMaxWidth()) {
                StatRow("QUESTS COMPLETATE", "${sd.totalCompleted}", PixelGreen)
                StatRow("XP TOTAL CASTIGAT", "${sd.totalXpEarned} XP", PixelYellow)
                StatRow("NIVEL CURENT", "LVL ${sd.userStats.level}", PixelCyan)
                StatRow("HP CURENT", "${sd.userStats.hp} / ${sd.userStats.maxHp}", PixelRed)
                StatRow("STREAK CURENT", "${sd.userStats.currentStreak} ZILE", PixelOrange)
                StatRow("BEST STREAK", "${sd.userStats.bestStreak} ZILE", PixelGold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Heatmap 365 zile GitHub-style
            if (dailyXp.isNotEmpty() || sd.totalCompleted > 0) {
                DungeonBox(title = "ACTIVITATE 365 ZILE", borderColor = PixelGreen, modifier = Modifier.fillMaxWidth()) {
                    XpHeatmap(dailyXp = dailyXp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Mai putin", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = PixelGray)
                        listOf(0.12f, 0.30f, 0.55f, 0.80f, 1.0f).forEach { a ->
                            Box(modifier = Modifier.size(8.dp).background(PixelGreen.copy(alpha = a)).border(0.5.dp, PixelGreen.copy(alpha = 0.2f)))
                        }
                        Text("Mai mult", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = PixelGray)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Grafic XP ultimele 30 zile
            if (dailyXp.isNotEmpty()) {
                DungeonBox(title = "XP ULTIMELE 30 ZILE", borderColor = PixelCyan, modifier = Modifier.fillMaxWidth()) {
                    XpBarChart(dailyXp = dailyXp, days = 30)
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Breakdown categorii
            DungeonBox(title = "PE CATEGORII", borderColor = PixelCyan, modifier = Modifier.fillMaxWidth()) {
                TaskCategory.entries.forEach { cat ->
                    val count = sd.categoryBreakdown[cat.name] ?: 0
                    val icon = when (cat) {
                        TaskCategory.LEARNING -> "</>"
                        TaskCategory.SPORT    -> "<^>"
                        TaskCategory.HEALTH   -> "<+>"
                        TaskCategory.WORK     -> "<#>"
                        TaskCategory.CREATIVE -> "<~>"
                        TaskCategory.OTHER    -> "<?>"
                    }
                    StatRow("$icon ${cat.displayName}", "$count completate", PixelWhite)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Realizari
            val unlockedCount = sd.unlockedAchievements.size
            val totalCount    = Achievements.ALL.size
            DungeonBox(title = "REALIZARI ($unlockedCount/$totalCount)", borderColor = PixelGold, modifier = Modifier.fillMaxWidth()) {
                viewModel.allAchievements(sd.unlockedAchievements).forEach { (ach, isUnlocked) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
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
                            fontFamily = FontFamily.Monospace, fontSize = 11.sp,
                            color = if (isUnlocked) PixelGold else PixelGray
                        )
                    }
                    if (!isUnlocked) {
                        Text("  ${ach.description}", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = PixelGray.copy(alpha = 0.6f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Completari recente
            if (sd.recentHistory.isNotEmpty()) {
                DungeonBox(title = "COMPLETATE RECENT", borderColor = PixelGray, modifier = Modifier.fillMaxWidth()) {
                    sd.recentHistory.forEach { entry ->
                        val dateStr = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(entry.completedAt))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(entry.title, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelWhite, modifier = Modifier.weight(1f))
                            Text("+${entry.xpEarned}XP  $dateStr", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = PixelYellow.copy(alpha = 0.7f))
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

// ─────────────────────────────────────────────────────────────────────────────
// Heatmap 365 zile GitHub-style
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun XpHeatmap(dailyXp: List<DailyXpEntry>) {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val xpMap = dailyXp.associate { it.dateStr to it.xp }
    val maxXp = dailyXp.maxOfOrNull { it.xp }?.coerceAtLeast(1) ?: 1

    val today = Calendar.getInstance()
    val startCal = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -364)
        set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
    }

    val weeks = 53
    val cellSize  = 10.dp
    val cellGap   = 2.dp
    val totalW    = (cellSize + cellGap) * weeks
    val totalH    = (cellSize + cellGap) * 7

    Canvas(modifier = Modifier.fillMaxWidth().height(totalH)) {
        val cs  = cellSize.toPx()
        val gap = cellGap.toPx()
        val step = cs + gap

        val cur = startCal.clone() as Calendar
        for (week in 0 until weeks) {
            for (dow in 0..6) {
                if (cur.after(today)) { cur.add(Calendar.DAY_OF_MONTH, 1); continue }
                val dateStr = fmt.format(cur.time)
                val xp = xpMap[dateStr] ?: 0
                val alpha = when {
                    xp == 0   -> 0.12f
                    xp < 20   -> 0.30f
                    xp < 50   -> 0.55f
                    xp < 100  -> 0.80f
                    else      -> 1.0f
                }
                val x = week * step
                val y = dow * step
                drawRoundRect(
                    color        = PixelGreen.copy(alpha = alpha),
                    topLeft      = Offset(x, y),
                    size         = Size(cs, cs),
                    cornerRadius = CornerRadius(2f, 2f)
                )
                cur.add(Calendar.DAY_OF_MONTH, 1)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Bar chart XP ultimele N zile
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun XpBarChart(dailyXp: List<DailyXpEntry>, days: Int = 30) {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val xpMap = dailyXp.associate { it.dateStr to it.xp }

    val cal = Calendar.getInstance()
    val labels = (days - 1 downTo 0).map { offset ->
        val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
        val dateStr = fmt.format(c.time)
        val xp = xpMap[dateStr] ?: 0
        dateStr.substring(8) to xp // day number
    }

    val maxXp = labels.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.fillMaxWidth().height(80.dp)) {
            val barWidth = size.width / days
            val gap = barWidth * 0.2f
            val bw = barWidth - gap

            labels.forEachIndexed { i, (_, xp) ->
                if (xp == 0) return@forEachIndexed
                val heightFrac = xp.toFloat() / maxXp.toFloat()
                val barH = size.height * heightFrac
                val x = i * barWidth + gap / 2f
                val y = size.height - barH

                val alpha = when {
                    xp < 20  -> 0.40f
                    xp < 50  -> 0.65f
                    xp < 100 -> 0.85f
                    else     -> 1.0f
                }
                drawRoundRect(
                    color        = PixelGreen.copy(alpha = alpha),
                    topLeft      = Offset(x, y),
                    size         = Size(bw, barH),
                    cornerRadius = CornerRadius(2f, 2f)
                )
            }
        }

        // Labels zilnice (arata doar fiecare a 7-a)
        Row(modifier = Modifier.fillMaxWidth()) {
            labels.forEachIndexed { i, (day, _) ->
                Box(modifier = Modifier.weight(1f)) {
                    if (i % 7 == 0) {
                        Text(day, fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = PixelGray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text("Max: ${maxXp} XP/zi", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = PixelGray)
    }
}

@Composable
private fun StatRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGray)
        Text(value, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = valueColor)
    }
}
