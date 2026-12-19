package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.example.data.local.TopicStatus
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MasteryRing
import com.example.ui.components.MetricTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.WarRoomCard
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBackground
import com.example.ui.theme.MwrBorder
import com.example.ui.theme.MwrError
import com.example.ui.theme.MwrPrimary
import com.example.ui.theme.MwrTextPrimary
import com.example.ui.theme.MwrTextSecondary
import com.example.ui.theme.MwrWarning
import com.example.ui.viewmodel.WarRoomUiState

@Composable
fun PerformanceScreen(
    state: WarRoomUiState,
    onOpenChapter: (Int) -> Unit
) {
    val totalAttempts = state.attempts.size
    val correctCount = state.attempts.count { it.isCorrect }
    val incorrectCount = totalAttempts - correctCount
    val revisionTopics = remember(state.topics) {
        state.topics.filter { it.status == TopicStatus.NEEDS_REVISION }
    }
    val repeatedMistakes = remember(state.mistakes) {
        state.mistakes.filter { !it.isResolved }.sortedByDescending { it.attemptCount }.take(5)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MwrBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Real KPI row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Accuracy", if (totalAttempts == 0) "—" else "${state.overallAccuracy}%", MwrAccent, Modifier.weight(1f))
                MetricTile("Correct", "$correctCount", MwrPrimary, Modifier.weight(1f))
                MetricTile("Incorrect", "$incorrectCount", if (incorrectCount > 0) MwrError else MwrTextSecondary, Modifier.weight(1f))
            }
        }

        // Subject mastery rings
        item {
            WarRoomCard {
                Text("Subject Mastery", style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MasteryRing(percent = state.part1Progress, size = 76.dp, strokeWidth = 7.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Maths Part I", style = MaterialTheme.typography.labelMedium, color = MwrTextSecondary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MasteryRing(percent = state.part2Progress, size = 76.dp, strokeWidth = 7.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Maths Part II", style = MaterialTheme.typography.labelMedium, color = MwrTextSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Mastery = 60% genuine topic status + 40% question accuracy. Opening a chapter never inflates mastery.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MwrTextSecondary
                )
            }
        }

        // Native Canvas Chapter Mastery Chart
        item {
            WarRoomCard {
                Text("Chapter Mastery Distribution (16 Chapters)", style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                val progressList = state.chapterProgressList
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    val count = progressList.size.coerceAtLeast(1)
                    val gap = 6.dp.toPx()
                    val barWidth = (size.width - gap * (count - 1)) / count
                    // baseline
                    drawLine(MwrBorder, Offset(0f, size.height), Offset(size.width, size.height), 2f)
                    progressList.forEachIndexed { idx, cp ->
                        val frac = (cp.masteryPercent / 100f).coerceIn(0f, 1f)
                        val barH = (size.height * frac).coerceAtLeast(4f)
                        val x = idx * (barWidth + gap)
                        val color = when {
                            cp.masteryPercent >= 75 -> MwrAccent
                            cp.masteryPercent >= 40 -> MwrPrimary
                            cp.unresolvedMistakes > 0 -> MwrError
                            else -> MwrBorder
                        }
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(x, size.height - barH),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Part I (Ch 1–8)", style = MaterialTheme.typography.labelSmall, color = MwrTextSecondary)
                    Text("Part II (Ch 9–16)", style = MaterialTheme.typography.labelSmall, color = MwrTextSecondary)
                }
            }
        }

        // Mock Exam Performance
        item { SectionHeader("Mock Exam History") }
        if (state.examSessions.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.AutoGraph,
                    title = "No mock exams yet",
                    subtitle = "Complete a timed test in Board Simulator to track real exam score trends."
                )
            }
        } else {
            items(state.examSessions, key = { it.id }) { s ->
                val pct = if (s.totalMarks > 0) (s.marksObtained * 100) / s.totalMarks else 0
                WarRoomCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.title, style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                            Text(
                                "${s.correctCount}/${s.questionsCount} correct • ${s.timeTakenSeconds / 60}m taken",
                                style = MaterialTheme.typography.bodySmall,
                                color = MwrTextSecondary
                            )
                        }
                        StatusPill(
                            text = "${s.marksObtained}/${s.totalMarks} ($pct%)",
                            color = if (pct >= 70) MwrAccent else MwrWarning
                        )
                    }
                }
            }
        }

        // Weak / Revision topics
        if (revisionTopics.isNotEmpty()) {
            item { SectionHeader("Topics Marked for Revision (${revisionTopics.size})") }
            items(revisionTopics.take(6), key = { "rev_${it.id}" }) { t ->
                WarRoomCard(onClick = { onOpenChapter(t.chapterId) }) {
                    Text(state.chapterTitle(t.chapterId), style = MaterialTheme.typography.labelSmall, color = MwrWarning)
                    Text(t.title, style = MaterialTheme.typography.titleSmall, color = MwrTextPrimary)
                }
            }
        }

        // Frequently repeated mistakes
        if (repeatedMistakes.isNotEmpty()) {
            item { SectionHeader("Repeated Mistakes") }
            items(repeatedMistakes, key = { "rm_${it.id}" }) { m ->
                WarRoomCard(onClick = { onOpenChapter(m.chapterId) }) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(m.category, style = MaterialTheme.typography.labelSmall, color = MwrError)
                        StatusPill("${m.attemptCount}× missed", color = MwrError)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(m.originalPrompt, style = MaterialTheme.typography.bodySmall, color = MwrTextPrimary)
                }
            }
        }

        // Chapter-wise mastery breakdown
        item { SectionHeader("Chapter Breakdown") }
        items(state.chapterProgressList, key = { "cb_${it.chapter.id}" }) { cp ->
            WarRoomCard(onClick = { onOpenChapter(cp.chapter.id) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(cp.chapter.title, style = MaterialTheme.typography.titleSmall, color = MwrTextPrimary, modifier = Modifier.weight(1f))
                    Text("${cp.masteryPercent}%", style = MaterialTheme.typography.labelLarge, color = MwrAccent)
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { cp.masteryPercent / 100f },
                    modifier = Modifier.fillMaxWidth().height(5.dp),
                    color = MwrPrimary,
                    trackColor = MwrBorder
                )
            }
        }
    }
}
