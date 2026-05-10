package com.example.leveluplife.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.leveluplife.data.db.TaskEntity
import com.example.leveluplife.data.model.SubTask
import com.example.leveluplife.data.model.SubTaskSerializer
import com.example.leveluplife.data.model.TaskCategory
import com.example.leveluplife.data.model.TaskDifficulty
import com.example.leveluplife.data.model.TaskPriority
import com.example.leveluplife.ui.theme.PixelBlack
import com.example.leveluplife.ui.theme.PixelCyan
import com.example.leveluplife.ui.theme.PixelDarkGray
import com.example.leveluplife.ui.theme.PixelGray
import com.example.leveluplife.ui.theme.PixelGold
import com.example.leveluplife.ui.theme.PixelGreen
import com.example.leveluplife.ui.theme.PixelOrange
import com.example.leveluplife.ui.theme.PixelRed
import com.example.leveluplife.ui.theme.PixelWhite
import java.util.Calendar
import kotlin.math.ceil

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
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (TaskEntity) -> Unit,
    initialTask: TaskEntity? = null
) {
    val isEditMode = initialTask != null

    val initialDeadlineDays = remember(initialTask) {
        val ts = initialTask?.deadlineTimestamp ?: return@remember 1
        val days = ceil((ts - System.currentTimeMillis()).toDouble() / 86_400_000.0).toInt()
        maxOf(1, days)
    }

    var title       by remember { mutableStateOf(initialTask?.title ?: "") }
    var description by remember { mutableStateOf(initialTask?.description ?: "") }
    var selectedCategory  by remember { mutableStateOf(initialTask?.category ?: TaskCategory.OTHER) }
    var selectedDifficulty by remember { mutableStateOf(initialTask?.difficulty ?: TaskDifficulty.NORMAL) }
    var selectedPriority  by remember { mutableStateOf(initialTask?.priority ?: TaskPriority.NORMAL) }
    var hasDeadline   by remember { mutableStateOf(initialTask?.deadlineTimestamp != null) }
    var deadlineDays  by remember { mutableIntStateOf(initialDeadlineDays) }

    // Recurrence
    var recurMode by remember { mutableStateOf(
        when {
            initialTask?.repeatDaysOfWeek != null -> RecurMode.DAYS_OF_WEEK
            initialTask?.repeatMonthlyDay != null -> RecurMode.MONTHLY
            initialTask?.repeatIntervalDays != null -> RecurMode.INTERVAL
            else -> RecurMode.NONE
        }
    ) }
    var repeatDays     by remember { mutableIntStateOf(initialTask?.repeatIntervalDays ?: 7) }
    var monthlyDay     by remember { mutableIntStateOf(initialTask?.repeatMonthlyDay ?: 1) }
    var selectedDows   by remember { mutableStateOf(
        initialTask?.repeatDaysOfWeek
            ?.split(",")?.mapNotNull { it.trim().toIntOrNull() }?.toSet()
            ?: emptySet()
    ) }

    // Sub-tasks
    var subTasks by remember {
        mutableStateOf(SubTaskSerializer.fromJson(initialTask?.subTasks).toMutableList())
    }
    var newSubTaskText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PixelDarkGray)
                .border(width = 2.dp, color = PixelGreen)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = if (isEditMode) ">>> EDITEAZA QUEST <<<" else ">>> NOU QUEST <<<",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = PixelGreen
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Titlu
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Titlu quest", fontFamily = FontFamily.Monospace, fontSize = 12.sp) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = PixelWhite),
                colors = pixelTextFieldColors()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Descriere (optional)
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descriere (optional)", fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite.copy(alpha = 0.85f)),
                colors = pixelTextFieldColors()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Prioritate
            Text("Prioritate:", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskPriority.entries.forEach { pri ->
                    val isSelected = pri == selectedPriority
                    val color = when (pri) {
                        TaskPriority.LOW    -> PixelGray
                        TaskPriority.NORMAL -> PixelGreen
                        TaskPriority.HIGH   -> PixelRed
                    }
                    val label = when (pri) {
                        TaskPriority.LOW    -> "[v] ${pri.displayName}"
                        TaskPriority.NORMAL -> "[-] ${pri.displayName}"
                        TaskPriority.HIGH   -> "[^] ${pri.displayName}"
                    }
                    Text(
                        text = label,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = if (isSelected) PixelBlack else color,
                        modifier = Modifier
                            .background(if (isSelected) color else Color.Transparent)
                            .border(1.dp, color)
                            .clickable { selectedPriority = pri }
                            .padding(horizontal = 7.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Categorie
            Text("Tip quest:", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(TaskCategory.entries) { category ->
                    val isSelected = category == selectedCategory
                    Text(
                        text = "${category.icon8bit} ${category.displayName}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = if (isSelected) PixelBlack else PixelCyan,
                        modifier = Modifier
                            .background(if (isSelected) PixelCyan else Color.Transparent)
                            .border(1.dp, PixelCyan)
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 7.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dificultate
            Text("Dificultate:", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskDifficulty.entries.forEach { diff ->
                    val isSelected = diff == selectedDifficulty
                    val color = when (diff) {
                        TaskDifficulty.EASY   -> PixelGray
                        TaskDifficulty.NORMAL -> PixelGreen
                        TaskDifficulty.HARD   -> PixelOrange
                    }
                    val label = when (diff) {
                        TaskDifficulty.EASY   -> "[E] ${diff.displayName}"
                        TaskDifficulty.NORMAL -> "[N] ${diff.displayName}"
                        TaskDifficulty.HARD   -> "[H!] ${diff.displayName}"
                    }
                    Text(
                        text = label,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = if (isSelected) PixelBlack else color,
                        modifier = Modifier
                            .background(if (isSelected) color else Color.Transparent)
                            .border(1.dp, color)
                            .clickable { selectedDifficulty = diff }
                            .padding(horizontal = 7.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sub-tasks
            Text("Sub-tasks (checklist):", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite)
            Spacer(modifier = Modifier.height(6.dp))

            subTasks.forEachIndexed { index, st ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .border(1.dp, if (st.done) PixelGreen else PixelGray)
                            .background(if (st.done) PixelGreen.copy(alpha = 0.3f) else Color.Transparent)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = st.title,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = if (st.done) PixelGray else PixelWhite.copy(alpha = 0.9f),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "[X]",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = PixelRed.copy(alpha = 0.6f),
                        modifier = Modifier
                            .clickable { subTasks = subTasks.toMutableList().apply { removeAt(index) } }
                            .padding(4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = newSubTaskText,
                    onValueChange = { newSubTaskText = it },
                    placeholder = { Text("Adauga sub-task...", fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = PixelWhite),
                    colors = pixelTextFieldColors()
                )
                Text(
                    text = "[+]",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (newSubTaskText.isNotBlank()) PixelGreen else PixelGray,
                    modifier = Modifier
                        .clickable(enabled = newSubTaskText.isNotBlank()) {
                            subTasks = subTasks.toMutableList().apply { add(SubTask(newSubTaskText.trim(), false)) }
                            newSubTaskText = ""
                        }
                        .padding(6.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Avertisment deadline expirat
            if (isEditMode && initialTask?.deadlineTimestamp != null
                && initialTask.deadlineTimestamp < System.currentTimeMillis()
            ) {
                Text("!! Deadline expirat — seteaza unul nou", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelRed)
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Toggle deadline
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { hasDeadline = !hasDeadline }
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .border(2.dp, PixelGreen)
                        .background(if (hasDeadline) PixelGreen else Color.Transparent)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Adauga deadline", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite)
            }

            if (hasDeadline) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("[-]", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PixelRed,
                        modifier = Modifier.clickable { if (deadlineDays > 1) deadlineDays-- }.padding(4.dp))
                    Text("$deadlineDays ${if (deadlineDays == 1) "zi" else "zile"}",
                        fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = PixelWhite)
                    Text("[+]", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PixelGreen,
                        modifier = Modifier.clickable { if (deadlineDays < 365) deadlineDays++ }.padding(4.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Recurenta
            Text("Recurenta:", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(RecurMode.entries) { mode ->
                    val isSelected = recurMode == mode
                    Text(
                        text = mode.label,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = if (isSelected) PixelBlack else PixelCyan,
                        modifier = Modifier
                            .background(if (isSelected) PixelCyan else Color.Transparent)
                            .border(1.dp, PixelCyan)
                            .clickable { recurMode = mode }
                            .padding(horizontal = 7.dp, vertical = 5.dp)
                    )
                }
            }

            when (recurMode) {
                RecurMode.INTERVAL -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("[-]", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PixelRed,
                            modifier = Modifier.clickable { if (repeatDays > 1) repeatDays-- }.padding(4.dp))
                        Text("la $repeatDays ${if (repeatDays == 1) "zi" else "zile"}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelCyan)
                        Text("[+]", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PixelGreen,
                            modifier = Modifier.clickable { if (repeatDays < 365) repeatDays++ }.padding(4.dp))
                    }
                }
                RecurMode.DAYS_OF_WEEK -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    val days = listOf(2 to "Lu", 3 to "Ma", 4 to "Mi", 5 to "Jo", 6 to "Vi", 7 to "Sa", 1 to "Du")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        days.forEach { (dow, label) ->
                            val sel = dow in selectedDows
                            Text(
                                text = label,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = if (sel) PixelBlack else PixelCyan,
                                modifier = Modifier
                                    .background(if (sel) PixelCyan else Color.Transparent)
                                    .border(1.dp, PixelCyan)
                                    .clickable {
                                        selectedDows = if (sel) selectedDows - dow else selectedDows + dow
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                RecurMode.MONTHLY -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("[-]", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PixelRed,
                            modifier = Modifier.clickable { if (monthlyDay > 1) monthlyDay-- }.padding(4.dp))
                        Text("ziua $monthlyDay a lunii", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelCyan)
                        Text("[+]", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PixelGreen,
                            modifier = Modifier.clickable { if (monthlyDay < 28) monthlyDay++ }.padding(4.dp))
                    }
                }
                RecurMode.NONE -> {}
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Butoane
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "[ CANCEL ]",
                    fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelRed,
                    modifier = Modifier.border(1.dp, PixelRed).clickable { onDismiss() }.padding(horizontal = 10.dp, vertical = 6.dp)
                )
                val canConfirm = title.isNotBlank()
                Text(
                    text = if (isEditMode) "[ SALVEAZA ]" else "[ ADAUGA ]",
                    fontFamily = FontFamily.Monospace, fontSize = 12.sp,
                    color = if (canConfirm) PixelBlack else PixelGray,
                    modifier = Modifier
                        .background(if (canConfirm) PixelGreen else Color.Transparent)
                        .border(1.dp, if (canConfirm) PixelGreen else PixelGray)
                        .clickable(enabled = canConfirm) {
                            val deadlineMs = if (hasDeadline) {
                                Calendar.getInstance().apply {
                                    add(Calendar.DAY_OF_MONTH, deadlineDays)
                                    set(Calendar.HOUR_OF_DAY, 23)
                                    set(Calendar.MINUTE, 59)
                                    set(Calendar.SECOND, 59)
                                }.timeInMillis
                            } else null

                            val entity = (initialTask ?: TaskEntity(
                                title = "", category = TaskCategory.OTHER, deadlineTimestamp = null
                            )).copy(
                                title              = title.trim(),
                                description        = description.trim().ifBlank { null },
                                category           = selectedCategory,
                                difficulty         = selectedDifficulty,
                                priority           = selectedPriority,
                                deadlineTimestamp  = deadlineMs,
                                subTasks           = SubTaskSerializer.toJson(subTasks).ifBlank { null },
                                repeatIntervalDays = if (recurMode == RecurMode.INTERVAL) repeatDays else null,
                                repeatDaysOfWeek   = if (recurMode == RecurMode.DAYS_OF_WEEK && selectedDows.isNotEmpty())
                                    selectedDows.sorted().joinToString(",") else null,
                                repeatMonthlyDay   = if (recurMode == RecurMode.MONTHLY) monthlyDay else null
                            )
                            onConfirm(entity)
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

private enum class RecurMode(val label: String) {
    NONE("Fara"),
    INTERVAL("La N zile"),
    DAYS_OF_WEEK("Zile sapt."),
    MONTHLY("Lunar")
}

@Composable
private fun pixelTextFieldColors() = TextFieldDefaults.colors(
    focusedTextColor        = PixelWhite,
    unfocusedTextColor      = PixelWhite,
    focusedContainerColor   = PixelBlack,
    unfocusedContainerColor = PixelBlack,
    focusedIndicatorColor   = PixelGreen,
    unfocusedIndicatorColor = PixelGray,
    focusedLabelColor       = PixelGreen,
    unfocusedLabelColor     = PixelGray,
    cursorColor             = PixelGreen
)
