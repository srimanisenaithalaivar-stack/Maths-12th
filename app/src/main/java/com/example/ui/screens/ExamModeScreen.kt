package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.WarRoomCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBackground
import com.example.ui.theme.MwrPrimary
import com.example.ui.theme.MwrPrimaryContainer
import com.example.ui.theme.MwrTextPrimary
import com.example.ui.theme.MwrTextSecondary
import com.example.ui.theme.MwrWarning
import com.example.ui.theme.MwrWarningContainer
import com.example.ui.viewmodel.StudyTimerState
import com.example.ui.viewmodel.WarRoomUiState
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ExamModeScreen(
    state: WarRoomUiState,
    timerState: StudyTimerState,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSetTimerPreset: (Int) -> Unit,
    onToggleTask: (Long, Boolean) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onRegeneratePlan: (Long, Float, Int, Set<Int>) -> Unit,
    onRescheduleMissed: () -> Unit,
    onAddCustomTask: (Int, String, Int, Int, String) -> Unit,
    onOpenSimulator: () -> Unit
) {
    var dailyHours by remember(state.prefs.dailyStudyHours) { mutableFloatStateOf(state.prefs.dailyStudyHours) }
    var sessionMins by remember(state.prefs.sessionDurationMinutes) { mutableIntStateOf(state.prefs.sessionDurationMinutes) }
    var showAddDialog by remember { mutableStateOf(false) }
    var customTitle by remember { mutableStateOf("") }
    var customMinutes by remember { mutableStateOf("45") }

    val minsLeft = timerState.remainingSeconds / 60
    val secsLeft = timerState.remainingSeconds % 60
    val dateFmt = remember { DateTimeFormatter.ofPattern("EEE, dd MMM") }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text("Add Study Task", color = MwrTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = customTitle,
                        onValueChange = { customTitle = it },
                        label = { Text("Task title") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = customMinutes,
                        onValueChange = { customMinutes = it },
                        label = { Text("Duration (minutes)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (customTitle.isNotBlank()) {
                        onAddCustomTask(
                            state.prefs.lastOpenedChapterId,
                            customTitle,
                            0,
                            customMinutes.toIntOrNull() ?: 45,
                            "REVISION"
                        )
                        customTitle = ""
                        showAddDialog = false
                    }
                }) { Text("Add", color = MwrAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = MwrTextSecondary) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MwrBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Board Exam Simulator launch card
        item {
            WarRoomCard(
                containerColor = MwrPrimaryContainer,
                borderColor = MwrPrimary.copy(alpha = 0.5f),
                onClick = onOpenSimulator
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("BOARD SIMULATION MODE", style = MaterialTheme.typography.labelSmall, color = MwrAccent)
                        Text("Launch Timed Mock Exam", style = MaterialTheme.typography.titleLarge, color = MwrTextPrimary)
                        Text(
                            "Part I, Part II, or Combined • Question palette, review flags & grading",
                            style = MaterialTheme.typography.bodySmall,
                            color = MwrTextSecondary
                        )
                    }
                    Icon(Icons.Rounded.Timer, contentDescription = "Open mock exam simulator", tint = MwrAccent)
                }
            }
        }

        // Integrated Study Session Timer
        item {
            WarRoomCard {
                Text("Focus Study Timer", style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = String.format("%02d:%02d", minsLeft, secsLeft),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp,
                    color = MwrAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(25, 45, 60).forEach { p ->
                        FilterChip(
                            selected = timerState.totalSeconds == p * 60,
                            onClick = { onSetTimerPreset(p) },
                            label = { Text("${p}m") }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onToggleTimer,
                        colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                        modifier = Modifier.weight(1f).testTag("exam_timer_toggle")
                    ) {
                        Icon(if (timerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                        Text(if (timerState.isRunning) "Pause" else "Start")
                    }
                    OutlinedButton(onClick = onResetTimer, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = MwrAccent)
                        Text("Reset", color = MwrAccent)
                    }
                }
            }
        }

        // Emergency Schedule Generator Controls
        item {
            WarRoomCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Emergency Exam Planner", style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                    StatusPill("${state.daysUntilExam}d LEFT")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Daily Study Hours", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                    Text("${String.format("%.1f", dailyHours)} hrs", style = MaterialTheme.typography.labelLarge, color = MwrAccent)
                }
                Slider(
                    value = dailyHours,
                    onValueChange = { dailyHours = ((it * 2).toInt() / 2f).coerceIn(1f, 8f) },
                    valueRange = 1f..8f,
                    colors = SliderDefaults.colors(thumbColor = MwrAccent, activeTrackColor = MwrPrimary)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(25, 45, 60, 90).forEach { m ->
                        FilterChip(selected = sessionMins == m, onClick = { sessionMins = m }, label = { Text("${m}m") })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        onRegeneratePlan(state.prefs.examDateEpochDay, dailyHours, sessionMins, state.prefs.weakChapterIds)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("regenerate_plan_button")
                ) {
                    Text("Generate Realistic Study Plan")
                }
            }
        }

        // Missed tasks banner
        if (state.missedTasks.isNotEmpty()) {
            item {
                WarRoomCard(
                    containerColor = MwrWarningContainer,
                    borderColor = MwrWarning.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${state.missedTasks.size} Missed Task(s)", style = MaterialTheme.typography.titleSmall, color = MwrWarning)
                            Text("Pull overdue tasks cleanly into today's list.", style = MaterialTheme.typography.bodySmall, color = MwrTextPrimary)
                        }
                        TextButton(onClick = onRescheduleMissed) {
                            Text("Move to Today", color = MwrWarning)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Your Daily Schedule (${state.studyTasks.size})",
                actionLabel = "+ Add",
                onActionClick = { showAddDialog = true }
            )
        }

        items(state.studyTasks, key = { it.id }) { task ->
            val dateStr = LocalDate.ofEpochDay(task.scheduledDateEpochDay).format(dateFmt)
            val isToday = task.scheduledDateEpochDay == LocalDate.now().toEpochDay()
            WarRoomCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onToggleTask(task.id, !task.isCompleted) }) {
                        Icon(
                            imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = "Toggle task",
                            tint = if (task.isCompleted) MwrAccent else MwrTextSecondary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.title, style = MaterialTheme.typography.titleSmall, color = if (task.isCompleted) MwrTextSecondary else MwrTextPrimary)
                        Text(
                            "${if (isToday) "Today" else dateStr} • ${task.durationMinutes} min • ${task.taskType}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isToday) MwrAccent else MwrTextSecondary
                        )
                    }
                    IconButton(onClick = { onDeleteTask(task.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete task", tint = MwrTextSecondary)
                    }
                }
            }
        }
    }
}
