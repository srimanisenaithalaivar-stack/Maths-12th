package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.DifficultyLevel
import com.example.data.local.TopicStatus
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FormulaBlock
import com.example.ui.components.MasteryRing
import com.example.ui.components.StatusPill
import com.example.ui.components.WarRoomCard
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBackground
import com.example.ui.theme.MwrError
import com.example.ui.theme.MwrErrorContainer
import com.example.ui.theme.MwrInfo
import com.example.ui.theme.MwrInfoContainer
import com.example.ui.theme.MwrPrimary
import com.example.ui.theme.MwrPrimaryContainer
import com.example.ui.theme.MwrSurface
import com.example.ui.theme.MwrTextPrimary
import com.example.ui.theme.MwrTextSecondary
import com.example.ui.theme.MwrWarning
import com.example.ui.theme.MwrWarningContainer
import com.example.ui.viewmodel.WarRoomUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChapterDetailScreen(
    chapterId: Int,
    state: WarRoomUiState,
    onOpened: (Int) -> Unit,
    onUpdateTopicStatus: (Int, String) -> Unit,
    onToggleFormulaBookmark: (Int, Boolean) -> Unit,
    onPracticeChapter: (Int) -> Unit,
    onOpenMistakes: () -> Unit
) {
    LaunchedEffect(chapterId) { onOpened(chapterId) }

    val progress = state.chapterProgressList.firstOrNull { it.chapter.id == chapterId }
    val chapter = progress?.chapter
    val chapterTopics = remember(state.topics, chapterId) { state.topics.filter { it.chapterId == chapterId } }
    val chapterFormulas = remember(state.formulas, chapterId) { state.formulas.filter { it.chapterId == chapterId } }
    val chapterMistakes = remember(state.mistakes, chapterId) { state.mistakes.filter { it.chapterId == chapterId && !it.isResolved } }
    val chapterQuestions = remember(state.questions, chapterId) { state.questions.filter { it.chapterId == chapterId } }

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Overview, 1=Topics, 2=Formulas, 3=Practice

    if (chapter == null || progress == null) {
        EmptyStatePanel(
            icon = Icons.Rounded.ErrorOutline,
            title = "Chapter not found",
            subtitle = "Return to Chapters and select a syllabus chapter.",
            modifier = Modifier.padding(16.dp)
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MwrBackground)
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MwrSurface,
            contentColor = MwrAccent,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = MwrPrimary
                )
            }
        ) {
            listOf("Overview", "Topics", "Formulas", "Practice").forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, maxLines = 1) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item {
                        WarRoomCard(
                            containerColor = MwrPrimaryContainer,
                            borderColor = MwrPrimary.copy(alpha = 0.4f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Part ${chapter.subjectId} • Chapter ${chapter.chapterNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MwrAccent
                                    )
                                    Text(chapter.title, style = MaterialTheme.typography.headlineSmall, color = MwrTextPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "MSBSHSE Weightage: ${chapter.marksWithoutOptions} marks (${chapter.marksWithOptions} with options)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MwrTextSecondary
                                    )
                                }
                                MasteryRing(percent = progress.masteryPercent, size = 56.dp)
                            }
                        }
                    }
                    item {
                        WarRoomCard {
                            Text("Chapter Introduction", style = MaterialTheme.typography.titleMedium, color = MwrAccent)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(chapter.introduction, style = MaterialTheme.typography.bodyMedium, color = MwrTextPrimary)
                        }
                    }
                    item {
                        WarRoomCard {
                            Text("Important Definitions", style = MaterialTheme.typography.titleMedium, color = MwrAccent)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(chapter.keyDefinitions, style = MaterialTheme.typography.bodyMedium, color = MwrTextPrimary)
                        }
                    }
                    item {
                        WarRoomCard {
                            Text("Important Question Types", style = MaterialTheme.typography.titleMedium, color = MwrAccent)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(chapter.importantQuestionTypes, style = MaterialTheme.typography.bodyMedium, color = MwrTextPrimary)
                        }
                    }
                }

                1 -> {
                    item {
                        Text(
                            text = "Track genuine mastery — mark each topic accurately.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MwrTextSecondary
                        )
                    }
                    items(chapterTopics, key = { it.id }) { topic ->
                        val levelColor = when (topic.level) {
                            DifficultyLevel.BEGINNER -> MwrAccent
                            DifficultyLevel.INTERMEDIATE -> MwrInfo
                            else -> MwrWarning
                        }
                        val levelBg = when (topic.level) {
                            DifficultyLevel.BEGINNER -> MwrPrimaryContainer
                            DifficultyLevel.INTERMEDIATE -> MwrInfoContainer
                            else -> MwrWarningContainer
                        }
                        WarRoomCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = topic.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MwrTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(topic.level, color = levelColor, backgroundColor = levelBg)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(topic.beginnerExplanation, style = MaterialTheme.typography.bodyMedium, color = MwrTextSecondary)
                            Spacer(modifier = Modifier.height(8.dp))
                            FormulaBlock("Key: ${topic.keyPoint}")
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Solved Example", style = MaterialTheme.typography.labelSmall, color = MwrAccent)
                            Text(topic.solvedExample, style = MaterialTheme.typography.bodySmall, color = MwrTextPrimary)
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(
                                    TopicStatus.NOT_STARTED to "Not started",
                                    TopicStatus.LEARNING to "Learning",
                                    TopicStatus.NEEDS_REVISION to "Revision",
                                    TopicStatus.MASTERED to "Mastered"
                                ).forEach { (statusCode, label) ->
                                    FilterChip(
                                        selected = topic.status == statusCode,
                                        onClick = { onUpdateTopicStatus(topic.id, statusCode) },
                                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = if (statusCode == TopicStatus.NEEDS_REVISION) MwrWarningContainer else MwrPrimaryContainer,
                                            selectedLabelColor = if (statusCode == TopicStatus.NEEDS_REVISION) MwrWarning else MwrAccent
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    items(chapterFormulas, key = { it.id }) { f ->
                        WarRoomCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(f.title, style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onToggleFormulaBookmark(f.id, f.isBookmarked) }) {
                                    Icon(
                                        imageVector = if (f.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "Bookmark formula",
                                        tint = if (f.isBookmarked) MwrAccent else MwrTextSecondary
                                    )
                                }
                            }
                            FormulaBlock(f.expression)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(f.explanation, style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Example: ${f.workedExample}", style = MaterialTheme.typography.bodySmall, color = MwrTextPrimary)
                        }
                    }
                }

                3 -> {
                    item {
                        WarRoomCard {
                            Text("Chapter Practice & Test", style = MaterialTheme.typography.titleLarge, color = MwrTextPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "${chapterQuestions.size} curated exercises across Beginner, Intermediate & Board levels.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MwrTextSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { onPracticeChapter(chapter.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Practice in PYQ Arena")
                            }
                        }
                    }
                    item {
                        WarRoomCard(
                            containerColor = if (chapterMistakes.isNotEmpty()) MwrErrorContainer else MwrPrimaryContainer,
                            borderColor = if (chapterMistakes.isNotEmpty()) MwrError.copy(alpha = 0.4f) else MwrPrimary.copy(alpha = 0.3f),
                            onClick = onOpenMistakes
                        ) {
                            Text(
                                "Mistake Notebook (${chapterMistakes.size} unresolved)",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (chapterMistakes.isNotEmpty()) MwrError else MwrAccent
                            )
                            Text(
                                "Review and retry errors logged specifically in ${chapter.shortTitle}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MwrTextPrimary
                            )
                        }
                    }
                    items(chapterQuestions, key = { it.id }) { q ->
                        WarRoomCard(onClick = { onPracticeChapter(chapter.id) }) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(q.difficulty)
                                StatusPill("${q.marks}M", color = MwrTextPrimary, backgroundColor = MwrBackground)
                                StatusPill(q.format, color = MwrInfo, backgroundColor = MwrInfoContainer)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(q.prompt, style = MaterialTheme.typography.bodyMedium, color = MwrTextPrimary)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
