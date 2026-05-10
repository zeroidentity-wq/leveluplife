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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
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
import com.example.leveluplife.ui.components.AddTaskDialog
import com.example.leveluplife.ui.components.CharacterPanel
import com.example.leveluplife.ui.components.DungeonBox
import com.example.leveluplife.ui.components.DungeonDivider
import com.example.leveluplife.ui.components.DungeonSectionHeader
import com.example.leveluplife.ui.components.MusicState
import com.example.leveluplife.ui.components.PixelParticles
import com.example.leveluplife.ui.components.ScanlineOverlay
import com.example.leveluplife.ui.components.SoundPlayer
import com.example.leveluplife.ui.components.TaskItem
import com.example.leveluplife.ui.components.rememberBlinkVisible
import com.example.leveluplife.ui.components.rememberMusicState
import com.example.leveluplife.ui.components.rememberPulseAlpha
import com.example.leveluplife.ui.components.rememberShakeOffset
import com.example.leveluplife.ui.components.rememberSoundPlayer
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
import com.example.leveluplife.viewmodel.SortOrder
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel, onOpenStats: () -> Unit = {}) {
    val uiState     by viewModel.uiState.collectAsState()
    val soundPlayer  = rememberSoundPlayer()
    val musicState   = rememberMusicState()
    val haptic       = LocalHapticFeedback.current

    var showAddDialog       by remember { mutableStateOf(false) }
    var editingTask         by remember { mutableStateOf<TaskEntity?>(null) }
    var taskToConfirmDelete by remember { mutableStateOf<TaskEntity?>(null) }
    var showSortMenu        by remember { mutableStateOf(false) }
    var showTemplates       by remember { mutableStateOf(false) }

    var questCompleteMsg by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(questCompleteMsg) {
        if (questCompleteMsg != null) { delay(2200); questCompleteMsg = null }
    }

    LaunchedEffect(uiState.pendingLevelUps.size) {
        if (uiState.pendingLevelUps.isNotEmpty()) {
            soundPlayer.playLevelUp()
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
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

    var xpFirstRender by remember { mutableStateOf(true) }
    LaunchedEffect(uiState.userStats.currentXp) {
        if (xpFirstRender) { xpFirstRender = false; return@LaunchedEffect }
        repeat(5) { delay(130); soundPlayer.playXpTick() }
    }

    LaunchedEffect(uiState.pendingHpRegen) {
        if (uiState.pendingHpRegen != null) { delay(3000); viewModel.dismissHpRegen() }
    }

    val penaltyShake = rememberShakeOffset(
        active       = uiState.pendingPenalty != null,
        amplitude    = 3f,
        durationMillis = 60
    )

    fun onCompleteTask(task: TaskEntity) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val xpEarned = (task.category.xpReward * task.difficulty.multiplier).toInt()
        soundPlayer.playTaskComplete()
        viewModel.completeTask(task)
        val hpMsg = if (task.category.hpRestore > 0) "  +${task.category.hpRestore}HP" else ""
        questCompleteMsg = "QUEST COMPLETE!  +${xpEarned}XP  +${task.category.statBonusValue} ${task.category.statBonus.name}$hpMsg"
    }

    Box(modifier = Modifier.fillMaxSize().background(PixelBlack)) {
        DungeonFloorBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .offset { IntOffset(penaltyShake.roundToInt(), 0) }
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            DungeonHeader(onOpenStats = onOpenStats, musicState = musicState)
            Spacer(modifier = Modifier.height(8.dp))
            CharacterPanel(stats = uiState.userStats, soundPlayer = soundPlayer)
            Spacer(modifier = Modifier.height(8.dp))

            // Toast HP regen
            AnimatedVisibility(
                visible = uiState.pendingHpRegen != null,
                enter = slideInVertically(initialOffsetY = { -it }, animationSpec = tween(180)) + fadeIn(),
                exit  = slideOutVertically(targetOffsetY = { -it }, animationSpec = tween(280)) + fadeOut()
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(PixelCyan).padding(vertical = 6.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ODIHNIT  +${uiState.pendingHpRegen} HP recuperat",
                            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PixelBlack)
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
                        modifier = Modifier.fillMaxWidth().background(PixelGreen).padding(vertical = 6.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(questCompleteMsg ?: "", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PixelBlack)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Header Quest Log
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DungeonSectionHeader(title = "QUEST LOG (${uiState.tasks.size})", modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                // Sort button
                Text(
                    text = "[=]",
                    fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                    color = PixelYellow,
                    modifier = Modifier
                        .border(1.dp, PixelYellow.copy(alpha = 0.5f))
                        .clickable { showSortMenu = !showSortMenu }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                // Templates button
                Text(
                    text = "[T]",
                    fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                    color = PixelGold,
                    modifier = Modifier
                        .border(1.dp, PixelGold.copy(alpha = 0.5f))
                        .clickable { showTemplates = !showTemplates }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                Text(
                    text = "[+]",
                    fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                    color = PixelBlack,
                    modifier = Modifier
                        .background(PixelGreen)
                        .clickable { showAddDialog = true }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Sort dropdown
            if (showSortMenu) {
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SortOrder.entries) { order ->
                        val isSelected = uiState.sortOrder == order
                        Text(
                            text = order.label,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            color = if (isSelected) PixelBlack else PixelYellow,
                            modifier = Modifier
                                .background(if (isSelected) PixelYellow else Color.Transparent)
                                .border(1.dp, PixelYellow.copy(alpha = 0.5f))
                                .clickable { viewModel.setSortOrder(order); showSortMenu = false }
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Templates panel
            if (showTemplates) {
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(viewModel.questTemplates) { tmpl ->
                        Text(
                            text = "${tmpl.category.icon8bit} ${tmpl.title}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            color = PixelGold,
                            modifier = Modifier
                                .border(1.dp, PixelGold.copy(alpha = 0.5f))
                                .clickable {
                                    viewModel.addTask(tmpl)
                                    showTemplates = false
                                }
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Search bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = {
                    Text("[?] Cauta quest...", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGray)
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite),
                colors = TextFieldDefaults.colors(
                    focusedTextColor        = PixelWhite,
                    unfocusedTextColor      = PixelWhite,
                    focusedContainerColor   = PixelBlack,
                    unfocusedContainerColor = PixelBlack.copy(alpha = 0.85f),
                    focusedIndicatorColor   = PixelGreen,
                    unfocusedIndicatorColor = PixelGray.copy(alpha = 0.3f),
                    cursorColor             = PixelGreen
                ),
                trailingIcon = if (uiState.searchQuery.isNotBlank()) {{
                    Text("[X]", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGray,
                        modifier = Modifier.clickable { viewModel.setSearchQuery("") }.padding(4.dp))
                }} else null
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Filter chips pe categorii
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    val isAll = uiState.categoryFilter == null
                    Text(
                        text = "[ TOT ]",
                        fontFamily = FontFamily.Monospace, fontSize = 9.sp,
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
                    Text(
                        text = "${cat.icon8bit} ${cat.displayName}",
                        fontFamily = FontFamily.Monospace, fontSize = 9.sp,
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
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                        Text("Incarcare dungeon$dots", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelGray)
                    }
                }
                uiState.tasks.isEmpty() && uiState.searchQuery.isNotBlank() -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                        Text("Niciun quest gasit pentru \"${uiState.searchQuery}\"",
                            fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGray, textAlign = TextAlign.Center)
                    }
                }
                uiState.tasks.isEmpty() -> EmptyQuestLog()
                else -> {
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(items = uiState.tasks, key = { it.id }) { task ->
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    if (value == SwipeToDismissBoxValue.EndToStart) taskToConfirmDelete = task
                                    false
                                },
                                positionalThreshold = { it * 0.4f }
                            )
                            SwipeToDismissBox(
                                state = dismissState,
                                enableDismissFromStartToEnd = false,
                                backgroundContent = {
                                    Box(
                                        modifier = Modifier.fillMaxSize().background(PixelRed.copy(alpha = 0.85f)).padding(end = 16.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Text("[X] ABANDON QUEST", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PixelWhite)
                                    }
                                }
                            ) {
                                TaskItem(
                                    task            = task,
                                    onComplete      = { onCompleteTask(it) },
                                    onDelete        = { taskToConfirmDelete = it },
                                    onEdit          = { editingTask = it },
                                    onSnooze        = { viewModel.snoozeTask(it) },
                                    onSubTaskToggle = { idx -> viewModel.toggleSubTask(task, idx) }
                                )
                            }
                        }
                    }
                }
            }
        }

        uiState.pendingPenalty?.let { penalty ->
            PenaltyOverlay(penalty = penalty, onDismiss = { viewModel.dismissPenalty() })
        }
        uiState.pendingLevelUps.firstOrNull()?.let { newLevel ->
            LevelUpOverlay(newLevel = newLevel, onDismiss = { viewModel.dismissLevelUp() })
        }
        uiState.pendingAchievements.firstOrNull()?.let { ach ->
            AchievementOverlay(achievement = ach, onDismiss = { viewModel.dismissAchievement() })
        }

        ScanlineOverlay(modifier = Modifier.matchParentSize())
    }

    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { entity -> viewModel.addTask(entity); showAddDialog = false }
        )
    }

    editingTask?.let { task ->
        AddTaskDialog(
            initialTask = task,
            onDismiss   = { editingTask = null },
            onConfirm   = { updated -> viewModel.updateTask(task, updated); editingTask = null }
        )
    }

    taskToConfirmDelete?.let { task ->
        ConfirmDeleteDialog(
            taskTitle = task.title,
            onConfirm = { viewModel.deleteTask(task); taskToConfirmDelete = null },
            onDismiss = { taskToConfirmDelete = null }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────

private val TaskCategory.icon8bit: String
    get() = when (this) {
        TaskCategory.LEARNING  -> "</>"
        TaskCategory.SPORT     -> "<^>"
        TaskCategory.HEALTH    -> "<+>"
        TaskCategory.WORK      -> "<#>"
        TaskCategory.CREATIVE  -> "<~>"
        TaskCategory.OTHER     -> "<?>"
    }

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

@Composable
private fun DungeonHeader(onOpenStats: () -> Unit, musicState: MusicState) {
    val cursorFast   = if (rememberBlinkVisible(650)) "_" else " "
    val arrowVisible = rememberBlinkVisible(1100)
    val arrowLeft    = if (arrowVisible) ">" else " "
    val arrowRight   = if (arrowVisible) "<" else " "
    val subAlpha     = rememberPulseAlpha(minAlpha = 0.45f, maxAlpha = 0.85f, durationMillis = 2200)

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("==========================", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGreen.copy(alpha = 0.40f), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(2.dp))
        Text("$arrowLeft LEVELUP LIFE $arrowRight$cursorFast", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PixelGreen, textAlign = TextAlign.Center)
        Text("[ DUNGEON CHRONICLES ]", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGold.copy(alpha = subAlpha), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "[ CHRONICLES >>]",
                fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelGold,
                modifier = Modifier.border(1.dp, PixelGold.copy(alpha = 0.5f)).clickable { onOpenStats() }.padding(horizontal = 8.dp, vertical = 2.dp)
            )
            Text(
                text = if (musicState.isEnabled) "[MU]" else "[mu]",
                fontFamily = FontFamily.Monospace, fontSize = 10.sp,
                color = if (musicState.isEnabled) PixelCyan else PixelGray,
                modifier = Modifier
                    .border(1.dp, if (musicState.isEnabled) PixelCyan.copy(alpha = 0.5f) else PixelGray.copy(alpha = 0.3f))
                    .clickable { musicState.toggle() }
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text("==========================", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGreen.copy(alpha = 0.40f), textAlign = TextAlign.Center)
    }
}

@Composable
private fun EmptyQuestLog() {
    val cursor = if (rememberBlinkVisible(900)) "_" else " "
    DungeonBox(title = "BOARD GOALS", borderColor = PixelGray, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Text(
            text = "Taverna e linistita...\nNiciun quest disponibil.$cursor",
            fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelGray,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "[ Apasa [+] pentru a posta un quest ]",
            fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelGreen.copy(alpha = 0.6f),
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PenaltyOverlay(penalty: PenaltyInfo, onDismiss: () -> Unit) {
    val shakeX     = rememberShakeOffset(active = true, amplitude = 5f, durationMillis = 65)
    val pulseAlpha = rememberPulseAlpha(minAlpha = 0.5f, durationMillis = 380)
    PixelOverlay(borderColor = PixelRed, onDismiss = onDismiss,
        modifier = Modifier.offset { IntOffset(shakeX.roundToInt(), 0) }
    ) {
        Text("!! PENALIZARE !!", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PixelRed.copy(alpha = pulseAlpha), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(10.dp))
        DungeonDivider(color = PixelRed)
        Spacer(modifier = Modifier.height(10.dp))
        Text("${penalty.missedTasks} quest(uri) expirate\nin timp ce erai absent", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text("-${penalty.hpLost} HP", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = PixelRed, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(18.dp))
        DismissButton(color = PixelRed, onDismiss = onDismiss)
    }
}

@Composable
private fun LevelUpOverlay(newLevel: Int, onDismiss: () -> Unit) {
    val starsA     = if (rememberBlinkVisible(320)) "* . * . * . * . *" else ". * . * . * . * ."
    val starsB     = if (rememberBlinkVisible(500)) ". * . * . * . * ." else "* . * . * . * . *"
    val pulseTitle = rememberPulseAlpha(minAlpha = 0.7f, durationMillis = 450)
    Box(modifier = Modifier.fillMaxSize()) {
        PixelOverlay(borderColor = PixelGold, onDismiss = onDismiss) {
            Text(starsA, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelGold.copy(alpha = 0.6f), textAlign = TextAlign.Center)
            Text(starsB, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelYellow.copy(alpha = 0.4f), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(10.dp))
            Text("*** LEVEL UP! ***", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PixelGold.copy(alpha = pulseTitle), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Ai atins nivelul $newLevel!", fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = PixelWhite, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(4.dp))
            Text("[ EXP REQUIRED: ${newLevel * 100} XP ]", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelYellow.copy(alpha = 0.6f), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(10.dp))
            Text(starsB, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelYellow.copy(alpha = 0.4f), textAlign = TextAlign.Center)
            Text(starsA, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelGold.copy(alpha = 0.6f), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(18.dp))
            DismissButton(color = PixelGold, onDismiss = onDismiss)
        }
        PixelParticles(active = true, particleKey = newLevel, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun ConfirmDeleteDialog(taskTitle: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().background(PixelDarkGray).border(2.dp, PixelRed).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("ABANDON QUEST", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PixelRed)
            Spacer(modifier = Modifier.height(12.dp))
            Text("\"$taskTitle\"", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Stergi definitiv acest quest?", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGray, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("[ CANCEL ]", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelGreen,
                    modifier = Modifier.border(1.dp, PixelGreen).clickable { onDismiss() }.padding(horizontal = 12.dp, vertical = 6.dp))
                Text("[ STERGE ]", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelBlack,
                    modifier = Modifier.background(PixelRed).clickable { onConfirm() }.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }
    }
}

@Composable
private fun AchievementOverlay(achievement: com.example.leveluplife.data.model.Achievement, onDismiss: () -> Unit) {
    val pulseAlpha = rememberPulseAlpha(minAlpha = 0.6f, durationMillis = 600)
    PixelOverlay(borderColor = PixelGold, onDismiss = onDismiss) {
        Text("!! REALIZARE DEBLOCATA !!", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PixelGold.copy(alpha = pulseAlpha), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(12.dp))
        Text(achievement.icon, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = PixelGold, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(6.dp))
        Text(achievement.title, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PixelWhite, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(4.dp))
        Text(achievement.description, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelGray, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(18.dp))
        DismissButton(color = PixelGold, onDismiss = onDismiss)
    }
}

@Composable
private fun PixelOverlay(
    borderColor: Color,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(PixelBlack.copy(alpha = 0.92f)).clickable { onDismiss() },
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
        fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PixelBlack,
        modifier = Modifier.background(color).border(1.dp, color).clickable { onDismiss() }.padding(horizontal = 28.dp, vertical = 8.dp)
    )
}
