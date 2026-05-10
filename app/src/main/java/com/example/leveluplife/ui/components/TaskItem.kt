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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leveluplife.data.db.TaskEntity
import com.example.leveluplife.data.model.SubTaskSerializer
import com.example.leveluplife.data.model.TaskCategory
import com.example.leveluplife.data.model.TaskDifficulty
import com.example.leveluplife.data.model.TaskPriority
import com.example.leveluplife.ui.theme.PixelBlack
import com.example.leveluplife.ui.theme.PixelCyan
import com.example.leveluplife.ui.theme.PixelDarkGray
import com.example.leveluplife.ui.theme.PixelGray
import com.example.leveluplife.ui.theme.PixelGreen
import com.example.leveluplife.ui.theme.PixelOrange
import com.example.leveluplife.ui.theme.PixelRed
import com.example.leveluplife.ui.theme.PixelWhite
import com.example.leveluplife.ui.theme.PixelYellow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
fun TaskItem(
    task: TaskEntity,
    onComplete: (TaskEntity) -> Unit,
    onDelete: (TaskEntity) -> Unit,
    onEdit: (TaskEntity) -> Unit,
    onSnooze: (TaskEntity) -> Unit = {},
    onSubTaskToggle: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val category = task.category
    val difficulty = task.difficulty
    val now = System.currentTimeMillis()
    val isExpired = task.deadlineTimestamp != null
            && task.deadlineTimestamp < now
            && !task.isCompleted

    val expiredPulse = if (isExpired) rememberPulseAlpha(minAlpha = 0.5f, durationMillis = 700) else 1f

    val priorityAccentColor = when (task.priority) {
        TaskPriority.HIGH   -> PixelRed
        TaskPriority.NORMAL -> PixelGreen.copy(alpha = 0.35f)
        TaskPriority.LOW    -> PixelGray.copy(alpha = 0.3f)
    }

    val borderColor = when {
        task.isCompleted -> PixelGray
        isExpired        -> PixelRed.copy(alpha = expiredPulse)
        else             -> priorityAccentColor
    }
    val bgColor = when {
        task.isCompleted -> PixelDarkGray.copy(alpha = 0.35f)
        isExpired        -> PixelRed.copy(alpha = 0.06f)
        task.priority == TaskPriority.HIGH -> PixelRed.copy(alpha = 0.04f)
        else             -> PixelDarkGray
    }

    val subTasks = remember(task.subTasks) { SubTaskSerializer.fromJson(task.subTasks) }
    val doneSubs = subTasks.count { it.done }

    var expanded by remember(task.id) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor)
            .border(width = 1.dp, color = borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox pixel
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .border(
                        width = 2.dp,
                        color = if (task.isCompleted) PixelGreen else PixelGray
                    )
                    .background(if (task.isCompleted) PixelGreen else Color.Transparent)
                    .clickable(enabled = !task.isCompleted) { onComplete(task) },
                contentAlignment = Alignment.Center
            ) {
                if (task.isCompleted) {
                    Text("X", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = PixelBlack)
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f).clickable(enabled = subTasks.isNotEmpty() || !task.description.isNullOrBlank()) { expanded = !expanded }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Priority badge (only HIGH/LOW shown)
                    if (task.priority != TaskPriority.NORMAL) {
                        val (pLabel, pColor) = when (task.priority) {
                            TaskPriority.HIGH -> "[^]" to PixelRed
                            TaskPriority.LOW  -> "[v]" to PixelGray
                            else -> "" to PixelGray
                        }
                        Text(pLabel, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = pColor)
                    }
                    Text(
                        text = task.title,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        color = if (task.isCompleted) PixelGray else PixelWhite,
                        style = TextStyle(textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None)
                    )
                }

                // Description preview
                if (!task.description.isNullOrBlank() && !expanded) {
                    Text(
                        text = task.description,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = PixelGray.copy(alpha = 0.7f),
                        maxLines = 1
                    )
                }

                // Meta row
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${category.icon8bit} ${category.displayName}", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelCyan)
                    val displayXp = (category.xpReward * difficulty.multiplier).toInt()
                    Text("+${displayXp}XP", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelYellow)

                    if (difficulty != TaskDifficulty.NORMAL) {
                        val (diffLabel, diffColor) = when (difficulty) {
                            TaskDifficulty.EASY -> "[E]" to PixelGray
                            TaskDifficulty.HARD -> "[H!]" to PixelOrange
                            else -> "" to PixelGray
                        }
                        Text(diffLabel, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = diffColor)
                    }

                    // Recurenta badge
                    val hasRecur = task.repeatIntervalDays != null || task.repeatDaysOfWeek != null || task.repeatMonthlyDay != null
                    if (hasRecur) {
                        Text("[R]", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelCyan.copy(alpha = 0.7f))
                    }

                    // Subtask progress
                    if (subTasks.isNotEmpty()) {
                        Text("[$doneSubs/${subTasks.size}]", fontFamily = FontFamily.Monospace, fontSize = 10.sp,
                            color = if (doneSubs == subTasks.size) PixelGreen else PixelCyan.copy(alpha = 0.7f))
                    }

                    // Deadline
                    task.deadlineTimestamp?.let { deadline ->
                        val dateStr = SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(deadline))
                        Text(
                            text = if (isExpired) "!! $dateStr" else "-> $dateStr",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = if (isExpired) PixelRed.copy(alpha = expiredPulse) else PixelWhite.copy(alpha = 0.45f)
                        )
                    }
                }
            }

            // Snooze (deadline numai daca exista si nu e completat)
            if (!task.isCompleted && task.deadlineTimestamp != null) {
                Text(
                    text = "[Zz]",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = PixelYellow.copy(alpha = 0.65f),
                    modifier = Modifier.clickable { onSnooze(task) }.padding(4.dp)
                )
            }

            if (!task.isCompleted) {
                Text(
                    text = "[~]",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = PixelCyan.copy(alpha = 0.65f),
                    modifier = Modifier.clickable { onEdit(task) }.padding(4.dp)
                )
            }

            Text(
                text = "[X]",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = PixelRed.copy(alpha = 0.65f),
                modifier = Modifier.clickable { onDelete(task) }.padding(4.dp)
            )
        }

        // Expandat: descriere completa + sub-tasks
        if (expanded) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 42.dp, vertical = 4.dp)) {
                if (!task.description.isNullOrBlank()) {
                    Text(task.description, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelGray)
                    Spacer(modifier = Modifier.size(4.dp))
                }
                subTasks.forEachIndexed { i, st ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable(enabled = !task.isCompleted) { onSubTaskToggle(i) }
                            .padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = if (st.done) "[X]" else "[ ]",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = if (st.done) PixelGreen else PixelGray
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = st.title,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = if (st.done) PixelGray else PixelWhite.copy(alpha = 0.8f),
                            style = TextStyle(textDecoration = if (st.done) TextDecoration.LineThrough else TextDecoration.None)
                        )
                    }
                }
                Spacer(modifier = Modifier.size(6.dp))
            }
        }
    }
}
