package com.example.leveluplife.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.leveluplife.data.db.TaskEntity
import com.example.leveluplife.data.model.PenaltyInfo
import com.example.leveluplife.data.model.TaskCategory
import com.example.leveluplife.data.model.TaskDifficulty
import com.example.leveluplife.ui.components.AddTaskDialog
import com.example.leveluplife.ui.components.CharacterPanel
import com.example.leveluplife.ui.components.DungeonBox
import com.example.leveluplife.ui.components.DungeonDivider
import com.example.leveluplife.ui.components.DungeonSectionHeader
import com.example.leveluplife.ui.components.ScanlineOverlay
import com.example.leveluplife.ui.components.SoundPlayer
import com.example.leveluplife.ui.components.TaskItem
import com.example.leveluplife.ui.components.rememberBlinkVisible
import com.example.leveluplife.ui.components.rememberSoundPlayer
import com.example.leveluplife.ui.components.rememberPulseAlpha
import com.example.leveluplife.ui.components.rememberShakeOffset
import com.example.leveluplife.ui.theme.PixelBlack
import com.example.leveluplife.ui.theme.PixelCyan
import com.example.leveluplife.ui.theme.PixelDarkGray
import com.example.leveluplife.ui.theme.PixelGold
import com.example.leveluplife.ui.theme.PixelGray
import com.example.leveluplife.ui.theme.PixelGreen
import com.example.leveluplife.ui.theme.PixelRed
import com.example.leveluplife.ui.theme.PixelWhite
import com.example.leveluplife.ui.theme.PixelYellow
import com.example.leveluplife.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel, onOpenStats: () -> Unit = {}) {
    val uiState by viewModel.uiState.collectAsState()
    val soundPlayer = rememberSoundPlayer()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var taskToConfirmDelete by remember { mutableStateOf<TaskEntity?>(null) }

    // Toast "QUEST COMPLETE!" — afisare 2.2s
    var questCompleteMsg by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(questCompleteMsg) {
        if (questCompleteMsg != null) {
            delay(2200)
            questCompleteMsg = null
        }
    }

    // Sunete la evenimente
    LaunchedEffect(uiState.pendingLevelUps.size) {
        if (uiState.pendingLevelUps.isNotEmpty()) soundPlayer.playLevelUp()
    }
    LaunchedEffect(uiState.pendingPenalty) {
        if (uiState.pendingPenalty != null) soundPlayer.playPenalty()
    }
    LaunchedEffect(uiState.pendingHpRegen) {
        if (uiState.pendingHpRegen != null) soundPlayer.playHpRegen()
    }
    LaunchedEffect(uiState.pendingAchievements.size) {
        if (uiState.pendingAchievements.isNotEmpty()) soundPlayer.playAchievement()
    }

    // Auto-dismiss HP regen dupa 3s
    LaunchedEffect(uiState.pendingHpRegen) {
        if (uiState.pendingHpRegen != null) {
            delay(3000)
            viewModel.dismissHpRegen()
        }
    }

    fun onCompleteTask(task: TaskEntity) {
        val category = TaskCategory.entries.find { it.name == task.category } ?: TaskCategory.OTHER
        val difficulty = TaskDifficulty.entries.find { it.name == task.difficulty } ?: TaskDifficulty.NORMAL
        val xpEarned = (category.xpReward * difficulty.multiplier).toInt()
        soundPlayer.playTaskComplete()
        viewModel.completeTask(task)
        val hpMsg = if (category.hpRestore > 0) "  +${category.hpRestore}HP" else ""
        questCompleteMsg = "QUEST COMPLETE!   +${xpEarned}XP  +${category.statBonusValue} ${category.statBonus.name}$hpMsg"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PixelBlack)
    ) {
        DungeonFloorBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            DungeonHeader(onOpenStats = onOpenStats)
            Spacer(modifier = Modifier.height(8.dp))
            CharacterPanel(stats = uiState.userStats)
            Spacer(modifier = Modifier.height(8.dp))

            // Toast HP regen
            AnimatedVisibility(
                visible = uiState.pendingHpRegen != null,
                enter = slideInVertically(initialOffsetY = { -it }, animationSpec = tween(180)) + fadeIn(),
                exit  = slideOutVertically(targetOffsetY = { -it }, animationSpec = tween(280)) + fadeOut()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PixelCyan)
                            .padding(vertical = 6.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ODIHNIT  +${uiState.pendingHpRegen} HP recuperat",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = PixelBlack
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Toast Quest Complete
            AnimatedVisibility(
                visible = questCompleteMsg != null,
                enter = slideInVertically(initialOffsetY = { -it }, animationSpec = tween(180)) + fadeIn(),
                exit  = slideOutVertically(targetOffsetY = { -it }, animationSpec = tween(280)) + fadeOut()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PixelGreen)
                            .padding(vertical = 6.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = questCompleteMsg ?: "",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = PixelBlack
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Header Quest Log + contor + buton adaugare
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DungeonSectionHeader(
                    title = "QUEST LOG (${uiState.tasks.size})",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(
                    text = "[+]",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = PixelBlack,
                    modifier = Modifier
                        .background(PixelGreen)
                        .clickable { showAddDialog = true }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // U3: Filter chips pe categorii
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    val isAll = uiState.categoryFilter == null
                    Text(
                        text = "[ TOT ]",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = if (isAll) PixelBlack else PixelWhite,
                        modifier = Modifier
                            .background(if (isAll) PixelWhite else Color.Transparent)
                            .border(1.dp, PixelWhite.copy(alpha = 0.4f))
                            .clickable { viewModel.setFilter(null) }
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                items(TaskCategory.entries) { cat ->
                    val isSelected = uiState.categoryFilter == cat
                    val icon = when (cat) {
                        TaskCategory.LEARNING -> "[>>]"
                        TaskCategory.SPORT    -> "[**]"
                        TaskCategory.HEALTH   -> "[++]"
                        TaskCategory.WORK     -> "[##]"
                        TaskCategory.CREATIVE -> "[~~]"
                        TaskCategory.OTHER    -> "[??]"
                    }
                    Text(
                        text = "$icon ${cat.displayName}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = if (isSelected) PixelBlack else PixelCyan,
                        modifier = Modifier
                            .background(if (isSelected) PixelCyan else Color.Transparent)
                            .border(1.dp, PixelCyan.copy(alpha = 0.5f))
                            .clickable { viewModel.setFilter(if (isSelected) null else cat) }
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Lista quests
            when {
                uiState.isLoading -> {
                    val dots = if (rememberBlinkVisible(500)) "..." else "   "
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Incarcare dungeon$dots",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = PixelGray
                        )
                    }
                }
                uiState.tasks.isEmpty() -> EmptyQuestLog()
                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(items = uiState.tasks, key = { it.id }) { task ->
                            // U4: Swipe stanga → delete direct
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    if (value == SwipeToDismissBoxValue.EndToStart) {
                                        viewModel.deleteTask(task)
                                        true
                                    } else false
                                },
                                positionalThreshold = { it * 0.4f }
                            )
                            SwipeToDismissBox(
                                state = dismissState,
                                enableDismissFromStartToEnd = false,
                                backgroundContent = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(PixelRed.copy(alpha = 0.85f))
                                            .padding(end = 16.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Text(
                                            text = "[X] ABANDON QUEST",
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = PixelWhite
                                        )
                                    }
                                }
                            ) {
                                TaskItem(
                                    task       = task,
                                    onComplete = { onCompleteTask(it) },
                                    onDelete   = { taskToConfirmDelete = it },
                                    onEdit     = { editingTask = it }
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── Overlay penalizare HP ────────────────────────────────────────────
        uiState.pendingPenalty?.let { penalty ->
            PenaltyOverlay(penalty = penalty, onDismiss = { viewModel.dismissPenalty() })
        }

        // ── Overlay Level Up (primul din coada) ─────────────────────────────
        uiState.pendingLevelUps.firstOrNull()?.let { newLevel ->
            LevelUpOverlay(newLevel = newLevel, onDismiss = { viewModel.dismissLevelUp() })
        }

        // ── Overlay Achievement (primul din coada) ───────────────────────────
        uiState.pendingAchievements.firstOrNull()?.let { ach ->
            AchievementOverlay(achievement = ach, onDismiss = { viewModel.dismissAchievement() })
        }

        // ── CRT Scanlines deasupra tuturor ───────────────────────────────────
        ScanlineOverlay(modifier = Modifier.matchParentSize())
    }

    // Dialog adaugare
    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, category, deadline, difficulty, repeatDays ->
                viewModel.addTask(title, category, deadline, difficulty, repeatDays)
                showAddDialog = false
            }
        )
    }

    // Dialog editare
    editingTask?.let { task ->
        AddTaskDialog(
            initialTask = task,
            onDismiss   = { editingTask = null },
            onConfirm   = { title, category, deadline, difficulty, repeatDays ->
                viewModel.editTask(task, title, category, deadline, difficulty, repeatDays)
                editingTask = null
            }
        )
    }

    // U2: Dialog confirmare stergere (butonul [X])
    taskToConfirmDelete?.let { task ->
        ConfirmDeleteDialog(
            taskTitle = task.title,
            onConfirm = {
                viewModel.deleteTask(task)
                taskToConfirmDelete = null
            },
            onDismiss = { taskToConfirmDelete = null }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Background
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DungeonFloorBackground() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val spacing = 22.dp.toPx()
        var x = spacing / 2f
        while (x < size.width) {
            var y = spacing / 2f
            while (y < size.height) {
                drawCircle(color = Color.White.copy(alpha = 0.028f), radius = 1.5f, center = Offset(x, y))
                y += spacing
            }
            x += spacing
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Header
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DungeonHeader(onOpenStats: () -> Unit) {
    val cursorFast   = if (rememberBlinkVisible(650)) "_" else " "
    val arrowVisible = rememberBlinkVisible(1100)
    val arrowLeft    = if (arrowVisible) ">" else " "
    val arrowRight   = if (arrowVisible) "<" else " "
    val subAlpha     = rememberPulseAlpha(minAlpha = 0.45f, maxAlpha = 0.85f, durationMillis = 2200)

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "══════════════════════════", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGreen.copy(alpha = 0.40f), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = "$arrowLeft LEVELUP LIFE $arrowRight$cursorFast", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PixelGreen, textAlign = TextAlign.Center)
        Text(text = "[ DUNGEON CHRONICLES ]", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGold.copy(alpha = subAlpha), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "[ CHRONICLES >>]",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = PixelGold,
            modifier = Modifier
                .border(1.dp, PixelGold.copy(alpha = 0.5f))
                .clickable { onOpenStats() }
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = "══════════════════════════", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGreen.copy(alpha = 0.40f), textAlign = TextAlign.Center)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Empty state
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun EmptyQuestLog() {
    val cursor = if (rememberBlinkVisible(900)) "_" else " "
    DungeonBox(
        title = "BOARD GOALS",
        borderColor = PixelGray,
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
    ) {
        Text(
            text = "Taverna e linistita...\nNiciun quest disponibil.$cursor",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = PixelGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "[ Apasa [+] pentru a posta un quest ]",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = PixelGreen.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Overlay penalizare HP
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun PenaltyOverlay(penalty: PenaltyInfo, onDismiss: () -> Unit) {
    val shakeX     = rememberShakeOffset(active = true, amplitude = 5f, durationMillis = 65)
    val pulseAlpha = rememberPulseAlpha(minAlpha = 0.5f, durationMillis = 380)

    PixelOverlay(borderColor = PixelRed, onDismiss = onDismiss,
        modifier = Modifier.offset { IntOffset(shakeX.roundToInt(), 0) }
    ) {
        Text(text = "!! PENALIZARE !!", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PixelRed.copy(alpha = pulseAlpha), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(10.dp))
        DungeonDivider(color = PixelRed)
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "${penalty.missedTasks} quest(uri) expirate\nin timp ce erai absent", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "-${penalty.hpLost} HP", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = PixelRed, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(18.dp))
        DismissButton(color = PixelRed, onDismiss = onDismiss)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Overlay Level Up
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun LevelUpOverlay(newLevel: Int, onDismiss: () -> Unit) {
    val starsA     = if (rememberBlinkVisible(320)) "* . * . * . * . *" else ". * . * . * . * ."
    val starsB     = if (rememberBlinkVisible(500)) "· * · * · * · * ·" else "* · * · * · * · *"
    val pulseTitle = rememberPulseAlpha(minAlpha = 0.7f, durationMillis = 450)

    PixelOverlay(borderColor = PixelGold, onDismiss = onDismiss) {
        Text(text = starsA, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelGold.copy(alpha = 0.6f), textAlign = TextAlign.Center)
        Text(text = starsB, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelYellow.copy(alpha = 0.4f), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "*** LEVEL UP! ***", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PixelGold.copy(alpha = pulseTitle), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "Ai atins nivelul $newLevel!", fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = PixelWhite, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "[ EXP REQUIRED: ${newLevel * 100} XP ]", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelYellow.copy(alpha = 0.6f), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = starsB, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelYellow.copy(alpha = 0.4f), textAlign = TextAlign.Center)
        Text(text = starsA, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelGold.copy(alpha = 0.6f), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(18.dp))
        DismissButton(color = PixelGold, onDismiss = onDismiss)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Dialog confirmare stergere
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ConfirmDeleteDialog(taskTitle: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PixelDarkGray)
                .border(2.dp, PixelRed)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "ABANDON QUEST", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PixelRed)
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "\"$taskTitle\"", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Stergi definitiv acest quest?", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGray, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "[ CANCEL ]",
                    fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelGreen,
                    modifier = Modifier.border(1.dp, PixelGreen).clickable { onDismiss() }.padding(horizontal = 12.dp, vertical = 6.dp)
                )
                Text(
                    text = "[ STERGE ]",
                    fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelBlack,
                    modifier = Modifier.background(PixelRed).clickable { onConfirm() }.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Overlay Achievement
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun AchievementOverlay(
    achievement: com.example.leveluplife.data.model.Achievement,
    onDismiss: () -> Unit
) {
    val pulseAlpha = rememberPulseAlpha(minAlpha = 0.6f, durationMillis = 600)
    PixelOverlay(borderColor = PixelGold, onDismiss = onDismiss) {
        Text(text = "!! REALIZARE DEBLOCATA !!", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PixelGold.copy(alpha = pulseAlpha), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = achievement.icon, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = PixelGold, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = achievement.title, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PixelWhite, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = achievement.description, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGray, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(18.dp))
        DismissButton(color = PixelGold, onDismiss = onDismiss)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Helper composables
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun PixelOverlay(
    borderColor: Color,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PixelBlack.copy(alpha = 0.92f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth(0.90f)
                .background(PixelDarkGray)
                .border(width = 3.dp, color = borderColor)
                .padding(22.dp)
                .clickable(enabled = false) {},
            horizontalAlignment = Alignment.CenterHorizontally,
            content = { content() }
        )
    }
}

@Composable
private fun DismissButton(color: Color, onDismiss: () -> Unit) {
    Text(
        text = "[ OK ]",
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = PixelBlack,
        modifier = Modifier
            .background(color)
            .border(1.dp, color)
            .clickable { onDismiss() }
            .padding(horizontal = 28.dp, vertical = 8.dp)
    )
}
