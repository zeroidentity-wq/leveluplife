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
import com.example.leveluplife.data.model.TaskCategory
import com.example.leveluplife.data.model.TaskDifficulty
import com.example.leveluplife.ui.theme.PixelBlack
import com.example.leveluplife.ui.theme.PixelCyan
import com.example.leveluplife.ui.theme.PixelDarkGray
import com.example.leveluplife.ui.theme.PixelGray
import com.example.leveluplife.ui.theme.PixelGreen
import com.example.leveluplife.ui.theme.PixelOrange
import com.example.leveluplife.ui.theme.PixelRed
import com.example.leveluplife.ui.theme.PixelWhite
import java.util.Calendar
import kotlin.math.ceil

@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        category: TaskCategory,
        deadlineMs: Long?,
        difficulty: TaskDifficulty,
        repeatIntervalDays: Int?
    ) -> Unit,
    initialTask: TaskEntity? = null
) {
    val isEditMode = initialTask != null

    val initialDeadlineDays = remember(initialTask) {
        val ts = initialTask?.deadlineTimestamp ?: return@remember 1
        val days = ceil((ts - System.currentTimeMillis()).toDouble() / 86_400_000.0).toInt()
        maxOf(1, days)
    }

    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var selectedCategory by remember {
        mutableStateOf(
            initialTask?.let { t -> TaskCategory.entries.find { it.name == t.category } }
                ?: TaskCategory.OTHER
        )
    }
    var selectedDifficulty by remember {
        mutableStateOf(
            initialTask?.let { t -> TaskDifficulty.entries.find { it.name == t.difficulty } }
                ?: TaskDifficulty.NORMAL
        )
    }
    var hasDeadline by remember { mutableStateOf(initialTask?.deadlineTimestamp != null) }
    var deadlineDays by remember { mutableIntStateOf(initialDeadlineDays) }
    var isRecurring by remember { mutableStateOf(initialTask?.repeatIntervalDays != null) }
    var repeatDays by remember { mutableIntStateOf(initialTask?.repeatIntervalDays ?: 7) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PixelDarkGray)
                .border(width = 2.dp, color = PixelGreen)
                .padding(16.dp)
        ) {
            // Antet
            Text(
                text = if (isEditMode) ">>> EDITEAZA QUEST <<<" else ">>> NOU QUEST <<<",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = PixelGreen
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Input titlu
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = {
                    Text(text = "Titlu quest", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = PixelWhite),
                colors = TextFieldDefaults.colors(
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
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Selectie categorie
            Text(text = "Tip quest:", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(TaskCategory.entries) { category ->
                    val isSelected = category == selectedCategory
                    val icon = when (category) {
                        TaskCategory.LEARNING -> "[>>]"
                        TaskCategory.SPORT    -> "[**]"
                        TaskCategory.HEALTH   -> "[++]"
                        TaskCategory.WORK     -> "[##]"
                        TaskCategory.CREATIVE -> "[~~]"
                        TaskCategory.OTHER    -> "[??]"
                    }
                    Text(
                        text = "$icon ${category.displayName}",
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

            Spacer(modifier = Modifier.height(14.dp))

            // Selectie dificultate
            Text(text = "Dificultate:", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite)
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
                        TaskDifficulty.EASY   -> "[<] ${diff.displayName}"
                        TaskDifficulty.NORMAL -> "[-] ${diff.displayName}"
                        TaskDifficulty.HARD   -> "[!] ${diff.displayName}"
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

            Spacer(modifier = Modifier.height(14.dp))

            // B5: Avertisment deadline expirat (la editare)
            if (isEditMode && initialTask?.deadlineTimestamp != null
                && initialTask.deadlineTimestamp < System.currentTimeMillis()
            ) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "!! Deadline expirat — seteaza unul nou",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = PixelRed
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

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
                Text(text = "Adauga deadline", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite)
            }

            if (hasDeadline) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "[-]", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                        fontSize = 16.sp, color = PixelRed,
                        modifier = Modifier.clickable { if (deadlineDays > 1) deadlineDays-- }.padding(4.dp)
                    )
                    Text(
                        text = "$deadlineDays ${if (deadlineDays == 1) "zi" else "zile"}",
                        fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = PixelWhite
                    )
                    Text(
                        text = "[+]", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                        fontSize = 16.sp, color = PixelGreen,
                        modifier = Modifier.clickable { if (deadlineDays < 365) deadlineDays++ }.padding(4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Toggle recurent
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { isRecurring = !isRecurring }
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .border(2.dp, PixelCyan)
                        .background(if (isRecurring) PixelCyan else Color.Transparent)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Quest recurent", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelWhite)
            }

            if (isRecurring) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "[-]", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                        fontSize = 16.sp, color = PixelRed,
                        modifier = Modifier.clickable { if (repeatDays > 1) repeatDays-- }.padding(4.dp)
                    )
                    Text(
                        text = "repeta la $repeatDays ${if (repeatDays == 1) "zi" else "zile"}",
                        fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelCyan
                    )
                    Text(
                        text = "[+]", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                        fontSize = 16.sp, color = PixelGreen,
                        modifier = Modifier.clickable { if (repeatDays < 365) repeatDays++ }.padding(4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Butoane
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "[ CANCEL ]",
                    fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PixelRed,
                    modifier = Modifier
                        .border(1.dp, PixelRed)
                        .clickable { onDismiss() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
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
                            onConfirm(
                                title.trim(),
                                selectedCategory,
                                deadlineMs,
                                selectedDifficulty,
                                if (isRecurring) repeatDays else null
                            )
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
