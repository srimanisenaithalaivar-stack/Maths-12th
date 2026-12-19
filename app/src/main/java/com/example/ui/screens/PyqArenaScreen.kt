package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.MistakeCategory
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionFormat
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatusPill
import com.example.ui.components.WarRoomCard
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBackground
import com.example.ui.theme.MwrBorder
import com.example.ui.theme.MwrError
import com.example.ui.theme.MwrErrorContainer
import com.example.ui.theme.MwrInfo
import com.example.ui.theme.MwrInfoContainer
import com.example.ui.theme.MwrPrimary
import com.example.ui.theme.MwrPrimaryContainer
import com.example.ui.theme.MwrTextPrimary
import com.example.ui.theme.MwrTextSecondary
import com.example.ui.theme.MwrWarning
import com.example.ui.theme.MwrWarningContainer
import com.example.ui.viewmodel.WarRoomUiState
import kotlin.math.abs

@Composable
fun PyqArenaScreen(
    state: WarRoomUiState,
    initialChapterFilter: Int? = null,
    onToggleBookmark: (Int, Boolean) -> Unit,
    onSubmitAttempt: (QuestionEntity, String, Boolean, Int, String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedPart by remember { mutableStateOf<Int?>(null) }
    var selectedChapterId by remember(initialChapterFilter) { mutableStateOf(initialChapterFilter) }
    var bookmarkedOnly by remember { mutableStateOf(false) }
    var retryIncorrectOnly by remember { mutableStateOf(false) }
    var activeQuestion by remember { mutableStateOf<QuestionEntity?>(null) }

    val openMistakeIds = remember(state.mistakes) {
        state.mistakes.filter { !it.isResolved }.map { it.questionId }.toSet()
    }

    val filtered = remember(state.questions, query, selectedPart, selectedChapterId, bookmarkedOnly, retryIncorrectOnly, openMistakeIds) {
        state.questions.filter { q ->
            val ch = state.chapters.firstOrNull { it.id == q.chapterId }
            val matchPart = selectedPart == null || ch?.subjectId == selectedPart
            val matchCh = selectedChapterId == null || q.chapterId == selectedChapterId
            val matchBm = !bookmarkedOnly || q.isBookmarked
            val matchRetry = !retryIncorrectOnly || q.id in openMistakeIds
            val matchQ = query.isBlank() ||
                q.prompt.contains(query, ignoreCase = true) ||
                q.sourceNote.contains(query, ignoreCase = true)
            matchPart && matchCh && matchBm && matchRetry && matchQ
        }
    }

    if (activeQuestion != null) {
        QuestionPracticeView(
            question = activeQuestion!!,
            chapterName = state.chapterTitle(activeQuestion!!.chapterId),
            onBack = { activeQuestion = null },
            onToggleBookmark = { onToggleBookmark(activeQuestion!!.id, activeQuestion!!.isBookmarked) },
            onSubmit = { answer, isCorrect, marks, cat ->
                onSubmitAttempt(activeQuestion!!, answer, isCorrect, marks, cat)
            },
            onNext = {
                val idx = filtered.indexOfFirst { it.id == activeQuestion!!.id }
                activeQuestion = if (idx >= 0 && idx + 1 < filtered.size) filtered[idx + 1] else null
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MwrBackground)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Note: Practice items are honestly tagged as Practice, Textbook-style, or Prelim-style — never unverified board years.",
            style = MaterialTheme.typography.bodySmall,
            color = MwrTextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search questions...", color = MwrTextSecondary) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = MwrAccent) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MwrPrimary,
                unfocusedBorderColor = MwrBorder,
                focusedTextColor = MwrTextPrimary,
                unfocusedTextColor = MwrTextPrimary
            ),
            modifier = Modifier.fillMaxWidth().testTag("pyq_search_input")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedPart == null && selectedChapterId == null && !bookmarkedOnly && !retryIncorrectOnly,
                onClick = { selectedPart = null; selectedChapterId = null; bookmarkedOnly = false; retryIncorrectOnly = false },
                label = { Text("All (${state.questions.size})") }
            )
            FilterChip(selected = selectedPart == 1, onClick = { selectedPart = if (selectedPart == 1) null else 1 }, label = { Text("Part I") })
            FilterChip(selected = selectedPart == 2, onClick = { selectedPart = if (selectedPart == 2) null else 2 }, label = { Text("Part II") })
            FilterChip(selected = bookmarkedOnly, onClick = { bookmarkedOnly = !bookmarkedOnly }, label = { Text("Saved") })
            FilterChip(selected = retryIncorrectOnly, onClick = { retryIncorrectOnly = !retryIncorrectOnly }, label = { Text("Retry Incorrect (${openMistakeIds.size})") })
            state.chapters.forEach { ch ->
                FilterChip(
                    selected = selectedChapterId == ch.id,
                    onClick = { selectedChapterId = if (selectedChapterId == ch.id) null else ch.id },
                    label = { Text(ch.shortTitle) }
                )
            }
        }

        if (filtered.isEmpty()) {
            EmptyStatePanel(
                icon = Icons.Rounded.Quiz,
                title = "No matching questions",
                subtitle = "Try resetting filters to browse all curated practice questions."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { q ->
                    WarRoomCard(
                        onClick = { activeQuestion = q },
                        modifier = Modifier.testTag("pyq_card_${q.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                                StatusPill(q.sourceType.replace("_", " "), color = MwrInfo, backgroundColor = MwrInfoContainer)
                                StatusPill("${q.marks}M")
                                StatusPill(q.difficulty, color = MwrWarning, backgroundColor = MwrWarningContainer)
                            }
                            IconButton(onClick = { onToggleBookmark(q.id, q.isBookmarked) }) {
                                Icon(
                                    imageVector = if (q.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Bookmark question",
                                    tint = if (q.isBookmarked) MwrAccent else MwrTextSecondary
                                )
                            }
                        }
                        Text(state.chapterTitle(q.chapterId), style = MaterialTheme.typography.labelSmall, color = MwrAccent)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(q.prompt, style = MaterialTheme.typography.bodyMedium, color = MwrTextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionPracticeView(
    question: QuestionEntity,
    chapterName: String,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSubmit: (String, Boolean, Int, String) -> Unit,
    onNext: () -> Unit
) {
    var selectedOption by remember(question.id) { mutableStateOf("") }
    var textAnswer by remember(question.id) { mutableStateOf("") }
    var submitted by remember(question.id) { mutableStateOf(false) }
    var isCorrectResult by remember(question.id) { mutableStateOf(false) }
    var showSolution by remember(question.id) { mutableStateOf(false) }
    var selectedMistakeCategory by remember(question.id) { mutableStateOf(MistakeCategory.CONCEPTUAL_ERROR) }

    val options = remember(question.id) {
        if (question.optionsJson.isBlank()) emptyList() else question.optionsJson.split("|")
    }

    fun checkNumericOrText(user: String, expected: String): Boolean {
        val u = user.trim().replace(" ", "").replace("₹", "").replace(",", "")
        val e = expected.trim().replace(" ", "").replace("₹", "").replace(",", "")
        if (u.equals(e, ignoreCase = true)) return true
        val ud = u.toDoubleOrNull()
        val ed = e.toDoubleOrNull()
        return ud != null && ed != null && abs(ud - ed) < 1e-2
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MwrBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = onBack) { Text("← Back to Arena", color = MwrAccent) }
                StatusPill("${question.marks} Marks • ${question.sourceType.replace("_", " ")}")
            }
        }
        item {
            WarRoomCard {
                Text(chapterName, style = MaterialTheme.typography.labelSmall, color = MwrAccent)
                Spacer(modifier = Modifier.height(6.dp))
                Text(question.prompt, style = MaterialTheme.typography.titleLarge, color = MwrTextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(question.sourceNote, style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
            }
        }

        if (question.format == QuestionFormat.MCQ || question.format == QuestionFormat.TRUE_FALSE) {
            items(options) { opt ->
                val chosen = selectedOption == opt
                val right = opt == question.correctAnswer
                WarRoomCard(
                    containerColor = when {
                        submitted && right -> MwrPrimaryContainer
                        submitted && chosen && !right -> MwrErrorContainer
                        chosen -> MwrPrimaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    borderColor = when {
                        submitted && right -> MwrPrimary
                        submitted && chosen && !right -> MwrError
                        chosen -> MwrAccent
                        else -> MwrBorder
                    },
                    onClick = { if (!submitted) selectedOption = opt }
                ) {
                    Text(opt, style = MaterialTheme.typography.bodyLarge, color = MwrTextPrimary)
                }
            }
            item {
                if (!submitted) {
                    Button(
                        onClick = {
                            if (selectedOption.isNotBlank()) {
                                val ok = selectedOption == question.correctAnswer
                                isCorrectResult = ok
                                submitted = true
                                showSolution = true
                                onSubmit(selectedOption, ok, if (ok) question.marks else 0, selectedMistakeCategory)
                            }
                        },
                        enabled = selectedOption.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) { Text("Check Answer") }
                }
            }
        } else if (question.format == QuestionFormat.NUMERICAL || question.format == QuestionFormat.FILL_BLANK) {
            item {
                OutlinedTextField(
                    value = textAnswer,
                    onValueChange = { if (!submitted) textAnswer = it },
                    label = { Text("Enter your answer") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (!submitted) {
                    Button(
                        onClick = {
                            if (textAnswer.isNotBlank()) {
                                val ok = checkNumericOrText(textAnswer, question.correctAnswer)
                                isCorrectResult = ok
                                submitted = true
                                showSolution = true
                                onSubmit(textAnswer, ok, if (ok) question.marks else 0, selectedMistakeCategory)
                            }
                        },
                        enabled = textAnswer.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) { Text("Submit Answer") }
                }
            }
        } else {
            // Subjective: Reveal solution and self-evaluate honestly
            item {
                OutlinedButton(
                    onClick = { showSolution = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Reveal Step-by-Step Solution", color = MwrAccent) }
                if (showSolution && !submitted) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Self-evaluate honestly:", style = MaterialTheme.typography.labelLarge, color = MwrTextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                isCorrectResult = false
                                submitted = true
                                onSubmit("Needs review", false, 0, selectedMistakeCategory)
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Got Wrong", color = MwrError) }
                        Button(
                            onClick = {
                                isCorrectResult = true
                                submitted = true
                                onSubmit("Solved correctly", true, question.marks, selectedMistakeCategory)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                            modifier = Modifier.weight(1f)
                        ) { Text("Solved Correctly") }
                    }
                }
            }
        }

        if (showSolution) {
            item {
                WarRoomCard(
                    containerColor = if (submitted && !isCorrectResult) MwrErrorContainer else MwrPrimaryContainer,
                    borderColor = if (submitted && !isCorrectResult) MwrError.copy(alpha = 0.45f) else MwrPrimary.copy(alpha = 0.45f)
                ) {
                    if (submitted) {
                        Text(
                            text = if (isCorrectResult) "Correct! (+${question.marks}M)" else "Incorrect — Logged to Mistake Notebook",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isCorrectResult) MwrAccent else MwrError
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text("Correct Answer: ${question.correctAnswer}", style = MaterialTheme.typography.titleSmall, color = MwrTextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Solution Steps:", style = MaterialTheme.typography.labelSmall, color = MwrAccent)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(question.solutionSteps, style = MaterialTheme.typography.bodyMedium, color = MwrTextPrimary)
                }
            }
        }

        if (submitted) {
            item {
                Button(
                    onClick = onNext,
                    colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text("Next Question") }
            }
        }
    }
}
