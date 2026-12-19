package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MasteryRing
import com.example.ui.components.OfflineBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.WarRoomCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBackground
import com.example.ui.theme.MwrBorder
import com.example.ui.theme.MwrCardElevated
import com.example.ui.theme.MwrError
import com.example.ui.theme.MwrErrorContainer
import com.example.ui.theme.MwrPrimary
import com.example.ui.theme.MwrPrimaryContainer
import com.example.ui.theme.MwrTextPrimary
import com.example.ui.theme.MwrTextSecondary
import com.example.ui.theme.MwrWarning
import com.example.ui.theme.MwrWarningContainer
import com.example.ui.viewmodel.WarRoomUiState
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DashboardScreen(
    state: WarRoomUiState,
    onContinueChapter: (Int) -> Unit,
    onOpenChapters: () -> Unit,
    onOpenFormulas: () -> Unit,
    onOpenSolver: () -> Unit,
    onOpenPyq: () -> Unit,
    onOpenMistakes: () -> Unit,
    onOpenPerformance: () -> Unit,
    onOpenExamMode: () -> Unit,
    onOpenSimulator: () -> Unit,
    onToggleTask: (Long, Boolean) -> Unit
) {
    val greeting = if (state.prefs.studentName.isNotBlank()) "Ready, ${state.prefs.studentName}" else "War Room Ready"
    val examDateStr = LocalDate.ofEpochDay(state.prefs.examDateEpochDay)
        .format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
    val lastChapter = state.chapters.firstOrNull { it.id == state.prefs.lastOpenedChapterId }
        ?: state.chapters.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MwrBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand & Countdown Hero
        item {
            WarRoomCard(
                containerColor = MwrPrimaryContainer,
                borderColor = MwrPrimary.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MwrAccent
                        )
                        Text(
                            text = "MATHS WAR ROOM",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MwrTextPrimary
                        )
                    }
                    OfflineBadge()
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "${state.daysUntilExam}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 42.sp,
                            lineHeight = 44.sp,
                            color = MwrAccent
                        )
                        Text(
                            text = "days until HSC Exam ($examDateStr)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MwrTextSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        StatusPill(
                            text = "${state.completedChaptersCount}/16 DONE",
                            color = MwrAccent,
                            backgroundColor = MwrBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Target: ${state.prefs.targetMarks}/80",
                            style = MaterialTheme.typography.labelSmall,
                            color = MwrTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { lastChapter?.let { onContinueChapter(it.id) } ?: onOpenChapters() },
                    colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dashboard_continue_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (lastChapter != null) "Continue: ${lastChapter.shortTitle}" else "Start Studying",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Part I & Part II Real Progress
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                WarRoomCard(modifier = Modifier.weight(1f), onClick = onOpenChapters) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MasteryRing(percent = state.part1Progress, size = 50.dp, strokeWidth = 5.dp)
                        Column {
                            Text("PART I", style = MaterialTheme.typography.labelSmall, color = MwrAccent)
                            Text("Maths 1", style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                            Text("8 Chapters", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                        }
                    }
                }
                WarRoomCard(modifier = Modifier.weight(1f), onClick = onOpenChapters) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MasteryRing(percent = state.part2Progress, size = 50.dp, strokeWidth = 5.dp)
                        Column {
                            Text("PART II", style = MaterialTheme.typography.labelSmall, color = MwrAccent)
                            Text("Maths 2", style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                            Text("8 Chapters", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                        }
                    }
                }
            }
        }

        // Quick Action Shortcuts (Formula Vault, Offline Solver, Mock Exam, Mistake Notebook)
        item {
            SectionHeader(title = "Command Tools")
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionTile(
                    icon = Icons.Rounded.Functions,
                    label = "Formula\nVault",
                    tag = "quick_formulas",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenFormulas
                )
                QuickActionTile(
                    icon = Icons.Rounded.Calculate,
                    label = "Offline\nSolver",
                    tag = "quick_solver",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSolver
                )
                QuickActionTile(
                    icon = Icons.Rounded.Timer,
                    label = "Mock\nExam",
                    tag = "quick_simulator",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSimulator
                )
                QuickActionTile(
                    icon = Icons.Rounded.ErrorOutline,
                    label = "Mistakes\n(${state.unresolvedMistakeCount})",
                    tag = "quick_mistakes",
                    modifier = Modifier.weight(1f),
                    accentError = state.unresolvedMistakeCount > 0,
                    onClick = onOpenMistakes
                )
            }
        }

        // Today's Study Targets (Real Room tasks)
        item {
            SectionHeader(
                title = "Today's Study Targets",
                actionLabel = "Exam Plan",
                onActionClick = onOpenExamMode
            )
        }
        if (state.todayTasks.isEmpty()) {
            item {
                WarRoomCard(onClick = onOpenExamMode) {
                    Text("No tasks scheduled for today.", style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Open Emergency Exam Mode to generate a prioritized daily plan.", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                }
            }
        } else {
            items(state.todayTasks.take(4), key = { it.id }) { task ->
                WarRoomCard(
                    onClick = { onToggleTask(task.id, !task.isCompleted) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(onClick = { onToggleTask(task.id, !task.isCompleted) }) {
                            Icon(
                                imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = if (task.isCompleted) "Mark incomplete" else "Mark complete",
                                tint = if (task.isCompleted) MwrAccent else MwrTextSecondary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (task.isCompleted) MwrTextSecondary else MwrTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${task.durationMinutes} min • ${task.taskType}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MwrTextSecondary
                            )
                        }
                        StatusPill(
                            text = if (task.isCompleted) "DONE" else "TODO",
                            color = if (task.isCompleted) MwrAccent else MwrWarning,
                            backgroundColor = if (task.isCompleted) MwrPrimaryContainer else MwrWarningContainer
                        )
                    }
                }
            }
        }

        // Weak Chapters (from real prefs/mistakes/low accuracy)
        if (state.weakChapters.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Focus / Weak Chapters",
                    actionLabel = "Analytics",
                    onActionClick = onOpenPerformance
                )
            }
            items(state.weakChapters, key = { "weak_${it.chapter.id}" }) { progress ->
                WarRoomCard(onClick = { onContinueChapter(progress.chapter.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(progress.chapter.title, style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                            Text(
                                text = "${progress.chapter.marksWithOptions} marks w/ opt • ${progress.unresolvedMistakes} open mistakes",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (progress.unresolvedMistakes > 0) MwrError else MwrTextSecondary
                            )
                        }
                        MasteryRing(percent = progress.masteryPercent, size = 44.dp, strokeWidth = 4.dp, color = MwrWarning)
                    }
                }
            }
        }

        // Recently Attempted Questions & Real Accuracy
        item {
            SectionHeader(
                title = "Performance Snapshot",
                actionLabel = "Full Report",
                onActionClick = onOpenPerformance
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WarRoomCard(modifier = Modifier.weight(1f), onClick = onOpenPyq) {
                    Text(
                        text = "${state.attempts.size}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = MwrTextPrimary
                    )
                    Text("Attempted", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                }
                WarRoomCard(modifier = Modifier.weight(1f), onClick = onOpenPerformance) {
                    Text(
                        text = if (state.attempts.isEmpty()) "—" else "${state.overallAccuracy}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = MwrAccent
                    )
                    Text("Accuracy", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                }
                WarRoomCard(modifier = Modifier.weight(1f), onClick = onOpenSimulator) {
                    Text(
                        text = "${state.examSessions.size}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = MwrTextPrimary
                    )
                    Text("Mocks Done", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                }
            }
        }

        // Recently Studied Chapters
        if (state.recentChapters.isNotEmpty()) {
            item {
                SectionHeader(title = "Recently Studied")
            }
            items(state.recentChapters, key = { "rec_${it.chapter.id}" }) { progress ->
                WarRoomCard(onClick = { onContinueChapter(progress.chapter.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Book, contentDescription = null, tint = MwrAccent, modifier = Modifier.size(20.dp))
                            Column {
                                Text(progress.chapter.title, style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                                Text(
                                    "${progress.masteredTopics}/${progress.totalTopics} topics mastered",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MwrTextSecondary
                                )
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Open chapter", tint = MwrTextSecondary)
                    }
                }
            }
        }

        // Bottom spacing
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun QuickActionTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tag: String,
    modifier: Modifier = Modifier,
    accentError: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (accentError) MwrErrorContainer else MwrCardElevated)
            .border(1.dp, if (accentError) MwrError.copy(alpha = 0.4f) else MwrBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label.replace("\n", " "),
            tint = if (accentError) MwrError else MwrAccent,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MwrTextPrimary,
            maxLines = 2
        )
    }
}
