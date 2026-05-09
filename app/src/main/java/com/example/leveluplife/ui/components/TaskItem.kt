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
import com.example.leveluplife.ui.theme.PixelYellow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Iconita ASCII asociata fiecarei categorii de task. */
private val TaskCategory.icon: String
    get() = when (this) {
        TaskCategory.LEARNING  -> "[>>]"  // carte / citit
        TaskCategory.SPORT     -> "[**]"  // energie / forta
        TaskCategory.HEALTH    -> "[++]"  // cruce / sanatate
        TaskCategory.WORK      -> "[##]"  // grid / munca
        TaskCategory.CREATIVE  -> "[~~]"  // valuri / creatie
        TaskCategory.OTHER     -> "[??]"  // necunoscut
    }

@Composable
fun TaskItem(
    task: TaskEntity,
    onComplete: (TaskEntity) -> Unit,
    onDelete: (TaskEntity) -> Unit,
    onEdit: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val category = TaskCategory.entries.find { it.name == task.category } ?: TaskCategory.OTHER
    val difficulty = TaskDifficulty.entries.find { it.name == task.difficulty } ?: TaskDifficulty.NORMAL
    val now = System.currentTimeMillis()
    val isExpired = task.deadlineTimestamp != null
            && task.deadlineTimestamp < now
            && !task.isCompleted

    // Culoarea deadline expirare pulseaza
    val expiredPulse = if (isExpired) rememberPulseAlpha(minAlpha = 0.5f, durationMillis = 700) else 1f

    val borderColor = when {
        task.isCompleted -> PixelGray
        isExpired        -> PixelRed.copy(alpha = expiredPulse)
        else             -> PixelGreen.copy(alpha = 0.35f)
    }
    val bgColor = when {
        task.isCompleted -> PixelDarkGray.copy(alpha = 0.35f)
        isExpired        -> PixelRed.copy(alpha = 0.06f)
        else             -> PixelDarkGray
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor)
            .border(width = 1.dp, color = borderColor)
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
                Text(
                    text = "X",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = PixelBlack
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            // Titlu task
            Text(
                text = task.title,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                color = if (task.isCompleted) PixelGray else PixelWhite,
                style = TextStyle(
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough
                                     else TextDecoration.None
                )
            )

            // Meta-informatii: iconica categorie + XP + deadline
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Iconica + nume categorie
                Text(
                    text = "${category.icon} ${category.displayName}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = PixelCyan
                )
                // Recompensa XP (cu multiplicatorul de dificultate)
                val displayXp = (category.xpReward * difficulty.multiplier).toInt()
                Text(
                    text = "+${displayXp}XP",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = PixelYellow
                )
                // Badge dificultate (doar daca nu e NORMAL)
                if (difficulty != TaskDifficulty.NORMAL) {
                    val (diffLabel, diffColor) = when (difficulty) {
                        TaskDifficulty.EASY -> "[<]" to PixelGray
                        TaskDifficulty.HARD -> "[!]" to PixelOrange
                        else -> "" to PixelGray
                    }
                    Text(text = diffLabel, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = diffColor)
                }
                // Badge recurent
                if (task.repeatIntervalDays != null) {
                    Text(text = "[>>]", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PixelCyan.copy(alpha = 0.7f))
                }
                // Deadline (daca exista)
                task.deadlineTimestamp?.let { deadline ->
                    val dateStr = SimpleDateFormat("dd/MM", Locale.getDefault())
                        .format(Date(deadline))
                    Text(
                        text = if (isExpired) "!! $dateStr" else "-> $dateStr",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = if (isExpired) PixelRed.copy(alpha = expiredPulse)
                                else PixelWhite.copy(alpha = 0.45f)
                    )
                }
            }
        }

        // Buton editare (dezactivat daca task-ul e completat)
        if (!task.isCompleted) {
            Text(
                text = "[~]",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = PixelCyan.copy(alpha = 0.65f),
                modifier = Modifier
                    .clickable { onEdit(task) }
                    .padding(4.dp)
            )
        }

        // Buton stergere
        Text(
            text = "[X]",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = PixelRed.copy(alpha = 0.65f),
            modifier = Modifier
                .clickable { onDelete(task) }
                .padding(4.dp)
        )
    }
}
