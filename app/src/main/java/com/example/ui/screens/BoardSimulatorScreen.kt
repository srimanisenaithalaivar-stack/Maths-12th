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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ExamSessionEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionFormat
import com.example.ui.components.MasteryRing
import com.example.ui.components.StatusPill
import com.example.ui.components.WarRoomCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBackground
import com.example.ui.theme.MwrBorder
import com.example.ui.theme.MwrError
import com.example.ui.theme.MwrPrimary
import com.example.ui.theme.MwrPrimaryContainer
import com.example.ui.theme.MwrTextPrimary
import com.example.ui.theme.MwrTextSecondary
import com.example.ui.theme.MwrWarning
import com.example.ui.viewmodel.WarRoomUiState
import kotlinx.coroutines.delay
import kotlin.math.abs

private enum class ExamStage { SETUP, RUNNING, RESULT }

@Composable
fun BoardSimulatorScreen(
    state: WarRoomUiState,
    onSaveSession: (ExamSessionEntity) -> Unit,
    onRecordAttempt: (QuestionEntity, String, Boolean, Int) -> Unit,
    onExit: () -> Unit
) {
    var stage by remember { mutableStateOf(ExamStage.SETUP) }
    var scope by remember { mutableStateOf("FULL") } // FULL, PART1, PART2, QUICK
    var examQuestions by remember { mutableStateOf<List<QuestionEntity>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var totalSeconds by remember { mutableIntStateOf(30 * 60) }
    var remainingSeconds by remember { mutableIntStateOf(30 * 60) }
    val answers = remember { mutableStateMapOf<Int, String>() }
    val reviewFlags = remember { mutableStateMapOf<Int, Boolean>() }
    val subjectiveMarks = remember { mutableStateMapOf<Int, Int>() }

    LaunchedEffect(stage) {
        if (stage == ExamStage.RUNNING) {
            while (remainingSeconds > 0 && stage == ExamStage.RUNNING) {
                delay(1000L)
                remainingSeconds--
            }
            if (remainingSeconds == 0 && stage == ExamStage.RUNNING) {
                stage = ExamStage.RESULT
            }
        }
    }

    fun startExam(selectedScope: String) {
        scope = selectedScope
        val pool = when (selectedScope) {
            "PART1" -> state.questions.filter { q -> (state.chapters.firstOrNull { it.id == q.chapterId }?.subjectId ?: 1) == 1 }
            "PART2" -> state.questions.filter { q -> (state.chapters.firstOrNull { it.id == q.chapterId }?.subjectId ?: 1) == 2 }
            "QUICK" -> state.questions.shuffled().take(10)
            else -> state.questions.shuffled().take(20)
        }
        examQuestions = if (pool.isNotEmpty()) pool else state.questions.take(10)
        totalSeconds = when (selectedScope) {
            "QUICK" -> 20 * 60
            "FULL" -> 60 * 60
            else -> 40 * 60
        }
        remainingSeconds = totalSeconds
        currentIndex = 0
        answers.clear()
        reviewFlags.clear()
        subjectiveMarks.clear()
        stage = ExamStage.RUNNING
    }

    fun isObjectiveCorrect(q: QuestionEntity, userAns: String): Boolean {
        val u = userAns.trim().replace(" ", "").replace("₹", "").replace(",", "")
        val e = q.correctAnswer.trim().replace(" ", "").replace("₹", "").replace(",", "")
        if (u.equals(e, ignoreCase = true)) return true
        val ud = u.toDoubleOrNull()
        val ed = e.toDoubleOrNull()
        return ud != null && ed != null && abs(ud - ed) < 1e-2
    }

    fun finishAndSave() {
        var totalMarks = 0
        var obtained = 0
        var correctCount = 0
        examQuestions.forEach { q ->
            totalMarks += q.marks
            val userAns = answers[q.id].orEmpty()
            val ok = if (q.format == QuestionFormat.SUBJECTIVE) {
                val m = subjectiveMarks[q.id] ?: 0
                obtained += m
                m >= q.marks
            } else {
                val right = userAns.isNotBlank() && isObjectiveCorrect(q, userAns)
                if (right) obtained += q.marks
                right
            }
            if (ok) correctCount++
            if (userAns.isNotBlank() || q.format == QuestionFormat.SUBJECTIVE) {
                onRecordAttempt(
                    q,
                    userAns.ifBlank { "Unattempted" },
                    ok,
                    if (q.format == QuestionFormat.SUBJECTIVE) (subjectiveMarks[q.id] ?: 0) else (if (ok) q.marks else 0)
                )
            }
        }
        val title = when (scope) {
            "PART1" -> "Part I Timed Mock"
            "PART2" -> "Part II Timed Mock"
            "QUICK" -> "Quick Practice Mock"
            else -> "Combined HSC Practice Mock"
        }
        onSaveSession(
            ExamSessionEntity(
                title = title,
                paperScope = scope,
                totalMarks = totalMarks,
                marksObtained = obtained,
                durationSeconds = totalSeconds,
                timeTakenSeconds = (totalSeconds - remainingSeconds).coerceAtLeast(1),
                questionsCount = examQuestions.size,
                correctCount = correctCount
            )
        )
        stage = ExamStage.RESULT
    }

    when (stage) {
        ExamStage.SETUP -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize().background(MwrBackground),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Board Examination Simulator", style = MaterialTheme.typography.headlineSmall, color = MwrTextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Verified MSBSHSE Pattern (Subject 88): 80 marks written (40 Part I + 40 Part II), 3 hours, log tables allowed, calculators NOT allowed. Below are timed offline practice simulations built from your local question bank.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MwrTextSecondary
                    )
                }
                val presets = listOf(
                    Triple("QUICK", "Quick Diagnostic Mock", "10 mixed questions • 20 min"),
                    Triple("PART1", "Part I — Maths 1 Mock", "All Part I questions • 40 min"),
                    Triple("PART2", "Part II — Maths 2 Mock", "All Part II questions • 40 min"),
                    Triple("FULL", "Combined Practice Mock", "20 mixed questions • 60 min")
                )
                presets.forEach { (code, title, subtitle) ->
                    item {
                        WarRoomCard(onClick = { startExam(code) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                                }
                                StatusPill("START")
                            }
                        }
                    }
                }
            }
        }

        ExamStage.RUNNING -> {
            val q = examQuestions[currentIndex]
            val mins = remainingSeconds / 60
            val secs = remainingSeconds % 60
            val flagged = reviewFlags[q.id] == true
            val opts = if (q.optionsJson.isBlank()) emptyList() else q.optionsJson.split("|")

            LazyColumn(
                modifier = Modifier.fillMaxSize().background(MwrBackground),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = String.format("⏱ %02d:%02d", mins, secs),
                            color = if (remainingSeconds < 120) MwrError else MwrAccent
                        )
                        Text("Q ${currentIndex + 1} / ${examQuestions.size} (${q.marks}M)", style = MaterialTheme.typography.labelLarge, color = MwrTextPrimary)
                        OutlinedButton(onClick = { finishAndSave() }) {
                            Text("Submit", color = MwrAccent)
                        }
                    }
                }

                // Question palette navigator
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        examQuestions.forEachIndexed { idx, item ->
                            val hasAns = !answers[item.id].isNullOrBlank() || subjectiveMarks.containsKey(item.id)
                            val isFlag = reviewFlags[item.id] == true
                            FilterChip(
                                selected = idx == currentIndex,
                                onClick = { currentIndex = idx },
                                label = {
                                    Text(
                                        "${idx + 1}${if (isFlag) "*" else ""}",
                                        color = when {
                                            isFlag -> MwrWarning
                                            hasAns -> MwrAccent
                                            else -> MwrTextPrimary
                                        }
                                    )
                                }
                            )
                        }
                    }
                }

                item {
                    WarRoomCard {
                        Text(state.chapterTitle(q.chapterId), style = MaterialTheme.typography.labelSmall, color = MwrAccent)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(q.prompt, style = MaterialTheme.typography.titleLarge, color = MwrTextPrimary)
                    }
                }

                if (q.format == QuestionFormat.MCQ || q.format == QuestionFormat.TRUE_FALSE) {
                    opts.forEach { opt ->
                        item {
                            val selected = answers[q.id] == opt
                            WarRoomCard(
                                containerColor = if (selected) MwrPrimaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                borderColor = if (selected) MwrPrimary else MwrBorder,
                                onClick = { answers[q.id] = opt }
                            ) {
                                Text(opt, style = MaterialTheme.typography.bodyLarge, color = MwrTextPrimary)
                            }
                        }
                    }
                } else if (q.format == QuestionFormat.NUMERICAL || q.format == QuestionFormat.FILL_BLANK) {
                    item {
                        OutlinedTextField(
                            value = answers[q.id].orEmpty(),
                            onValueChange = { answers[q.id] = it },
                            label = { Text("Your answer") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    item {
                        WarRoomCard {
                            Text("Subjective Problem — Self Evaluation", style = MaterialTheme.typography.titleSmall, color = MwrAccent)
                            Text("Solve on rough paper, then pick marks earned (out of ${q.marks}).", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                (0..q.marks).forEach { m ->
                                    FilterChip(
                                        selected = subjectiveMarks[q.id] == m,
                                        onClick = { subjectiveMarks[q.id] = m },
                                        label = { Text("${m}M") }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Key: ${q.correctAnswer}", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                        }
                    }
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { reviewFlags[q.id] = !flagged },
                            modifier = Modifier.weight(1f)
                        ) { Text(if (flagged) "Unflag" else "Mark Review", color = MwrWarning) }
                        if (currentIndex > 0) {
                            OutlinedButton(onClick = { currentIndex-- }) { Text("Prev", color = MwrAccent) }
                        }
                        if (currentIndex < examQuestions.lastIndex) {
                            Button(
                                onClick = { currentIndex++ },
                                colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                                modifier = Modifier.weight(1f).testTag("sim_next_btn")
                            ) { Text("Next") }
                        } else {
                            Button(
                                onClick = { finishAndSave() },
                                colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                                modifier = Modifier.weight(1f)
                            ) { Text("Finish") }
                        }
                    }
                }
            }
        }

        ExamStage.RESULT -> {
            val totalMarks = examQuestions.sumOf { it.marks }
            val obtained = examQuestions.sumOf { q ->
                if (q.format == QuestionFormat.SUBJECTIVE) subjectiveMarks[q.id] ?: 0
                else if (isObjectiveCorrect(q, answers[q.id].orEmpty())) q.marks else 0
            }
            val pct = if (totalMarks > 0) (obtained * 100) / totalMarks else 0

            LazyColumn(
                modifier = Modifier.fillMaxSize().background(MwrBackground),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    WarRoomCard(containerColor = MwrPrimaryContainer, borderColor = MwrPrimary.copy(alpha = 0.5f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("EXAM RESULT SAVED", style = MaterialTheme.typography.labelSmall, color = MwrAccent)
                                Text(
                                    "$obtained / $totalMarks Marks",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MwrTextPrimary
                                )
                                Text("Time taken: ${(totalSeconds - remainingSeconds) / 60}m ${(totalSeconds - remainingSeconds) % 60}s", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                            }
                            MasteryRing(percent = pct, size = 68.dp, strokeWidth = 6.dp)
                        }
                    }
                }
                examQuestions.forEach { q ->
                    val ans = answers[q.id].orEmpty()
                    val ok = if (q.format == QuestionFormat.SUBJECTIVE) (subjectiveMarks[q.id] ?: 0) >= q.marks else isObjectiveCorrect(q, ans)
                    item {
                        WarRoomCard(borderColor = if (ok) MwrPrimary.copy(alpha = 0.4f) else MwrError.copy(alpha = 0.4f)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(state.chapterTitle(q.chapterId), style = MaterialTheme.typography.labelSmall, color = MwrAccent)
                                StatusPill(if (ok) "CORRECT" else "REVIEW", color = if (ok) MwrAccent else MwrError)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(q.prompt, style = MaterialTheme.typography.bodyMedium, color = MwrTextPrimary)
                            Text("Answer: ${q.correctAnswer}", style = MaterialTheme.typography.bodySmall, color = MwrAccent)
                            Text(q.solutionSteps, style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                        }
                    }
                }
                item {
                    Button(
                        onClick = onExit,
                        colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) { Text("Done") }
                }
            }
        }
    }
}
