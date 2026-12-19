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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.MasteryRing
import com.example.ui.components.StatusPill
import com.example.ui.components.WarRoomCard
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBackground
import com.example.ui.theme.MwrBorder
import com.example.ui.theme.MwrPrimary
import com.example.ui.theme.MwrPrimaryContainer
import com.example.ui.theme.MwrSurface
import com.example.ui.theme.MwrTextPrimary
import com.example.ui.theme.MwrTextSecondary
import com.example.ui.theme.MwrWarning
import com.example.ui.theme.MwrWarningContainer
import com.example.ui.viewmodel.WarRoomUiState

@Composable
fun ChaptersScreen(
    state: WarRoomUiState,
    onChapterClick: (Int) -> Unit
) {
    var selectedPart by remember { mutableIntStateOf(0) } // 0 = Part I, 1 = Part II
    val subjectId = selectedPart + 1
    val partChapters = remember(state.chapters, state.topics, state.attempts, state.mistakes, subjectId) {
        state.chapterProgressList.filter { it.chapter.subjectId == subjectId }
    }
    val subject = state.subjects.firstOrNull { it.id == subjectId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MwrBackground)
    ) {
        TabRow(
            selectedTabIndex = selectedPart,
            containerColor = MwrSurface,
            contentColor = MwrAccent,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedPart]),
                    color = MwrPrimary
                )
            }
        ) {
            Tab(
                selected = selectedPart == 0,
                onClick = { selectedPart = 0 },
                text = { Text("Part I • Maths 1", maxLines = 1) },
                modifier = Modifier.testTag("tab_part1")
            )
            Tab(
                selected = selectedPart == 1,
                onClick = { selectedPart = 1 },
                text = { Text("Part II • Maths 2", maxLines = 1) },
                modifier = Modifier.testTag("tab_part2")
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (subject != null) {
                item {
                    WarRoomCard(
                        containerColor = MwrPrimaryContainer,
                        borderColor = MwrPrimary.copy(alpha = 0.35f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(subject.title, style = MaterialTheme.typography.titleLarge, color = MwrTextPrimary)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    "${subject.totalMarksWithoutOptions} marks compulsory • ${subject.totalMarksWithOptions} with options",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MwrAccent
                                )
                            }
                            MasteryRing(
                                percent = if (subjectId == 1) state.part1Progress else state.part2Progress,
                                size = 50.dp
                            )
                        }
                    }
                }
            }

            items(partChapters, key = { it.chapter.id }) { progress ->
                val ch = progress.chapter
                val diffLabel = when (ch.difficultyRating) {
                    1 -> "SCORING"
                    2 -> "MODERATE"
                    else -> "HIGH EFFORT"
                }
                WarRoomCard(
                    onClick = { onChapterClick(ch.id) },
                    modifier = Modifier.testTag("chapter_card_${ch.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MasteryRing(percent = progress.masteryPercent, size = 52.dp, strokeWidth = 5.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "CH ${ch.chapterNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MwrAccent
                                )
                                StatusPill(
                                    text = "${ch.marksWithoutOptions}M (${ch.marksWithOptions} opt)",
                                    color = MwrAccent,
                                    backgroundColor = MwrPrimaryContainer
                                )
                                StatusPill(
                                    text = diffLabel,
                                    color = if (ch.difficultyRating == 3) MwrWarning else MwrTextSecondary,
                                    backgroundColor = if (ch.difficultyRating == 3) MwrWarningContainer else MwrBackground
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = ch.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MwrTextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = {
                                    if (progress.totalTopics == 0) 0f
                                    else progress.masteredTopics.toFloat() / progress.totalTopics
                                },
                                modifier = Modifier.fillMaxWidth().height(5.dp),
                                color = MwrPrimary,
                                trackColor = MwrBorder
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${progress.masteredTopics}/${progress.totalTopics} mastered • ${progress.totalAttempts} attempts" +
                                    if (progress.unresolvedMistakes > 0) " • ${progress.unresolvedMistakes} mistake(s)" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MwrTextSecondary
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
