package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.MistakeCategory
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatusPill
import com.example.ui.components.WarRoomCard
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBackground
import com.example.ui.theme.MwrError
import com.example.ui.theme.MwrErrorContainer
import com.example.ui.theme.MwrPrimary
import com.example.ui.theme.MwrPrimaryContainer
import com.example.ui.theme.MwrTextPrimary
import com.example.ui.theme.MwrTextSecondary
import com.example.ui.theme.MwrWarning
import com.example.ui.theme.MwrWarningContainer
import com.example.ui.viewmodel.WarRoomUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MistakeNotebookScreen(
    state: WarRoomUiState,
    onResolve: (Long, Boolean) -> Unit,
    onUpdateCategory: (Long, String) -> Unit,
    onRetryChapter: (Int) -> Unit
) {
    var showResolved by remember { mutableStateOf(false) }
    var selectedChapterId by remember { mutableStateOf<Int?>(null) }

    val itemsList = remember(state.mistakes, showResolved, selectedChapterId) {
        state.mistakes
            .filter { (showResolved || !it.isResolved) && (selectedChapterId == null || it.chapterId == selectedChapterId) }
            .sortedWith(compareBy<com.example.data.local.MistakeEntity> { it.isResolved }.thenByDescending { it.attemptCount }.thenByDescending { it.lastOccurredAt })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MwrBackground)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Sorted by repeat frequency so you fix costly errors first.",
            style = MaterialTheme.typography.bodySmall,
            color = MwrTextSecondary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !showResolved,
                onClick = { showResolved = false },
                label = { Text("Unresolved (${state.unresolvedMistakeCount})") }
            )
            FilterChip(
                selected = showResolved,
                onClick = { showResolved = true },
                label = { Text("Include Resolved") }
            )
            state.chapters.filter { ch -> state.mistakes.any { it.chapterId == ch.id } }.forEach { ch ->
                FilterChip(
                    selected = selectedChapterId == ch.id,
                    onClick = { selectedChapterId = if (selectedChapterId == ch.id) null else ch.id },
                    label = { Text(ch.shortTitle) }
                )
            }
        }

        if (itemsList.isEmpty()) {
            EmptyStatePanel(
                icon = Icons.Rounded.CheckCircle,
                title = "No unresolved mistakes",
                subtitle = "Incorrect practice attempts are automatically saved here with solutions and error categories."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(itemsList, key = { it.id }) { m ->
                    WarRoomCard(
                        borderColor = if (m.isResolved) MwrPrimary.copy(alpha = 0.35f) else MwrError.copy(alpha = 0.4f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(state.chapterTitle(m.chapterId), style = MaterialTheme.typography.labelSmall, color = MwrAccent)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(
                                    text = "Repeated ${m.attemptCount}×",
                                    color = if (m.attemptCount > 1) MwrError else MwrWarning,
                                    backgroundColor = if (m.attemptCount > 1) MwrErrorContainer else MwrWarningContainer
                                )
                                if (m.isResolved) {
                                    StatusPill("RESOLVED")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(m.originalPrompt, style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Your answer: ${m.submittedAnswer}", style = MaterialTheme.typography.bodySmall, color = MwrError)
                        Text("Correct answer: ${m.correctAnswer}", style = MaterialTheme.typography.bodySmall, color = MwrAccent)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(m.solutionSteps, style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Tag mistake category:", style = MaterialTheme.typography.labelSmall, color = MwrTextSecondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            MistakeCategory.ALL.forEach { cat ->
                                FilterChip(
                                    selected = m.category == cat,
                                    onClick = { onUpdateCategory(m.id, cat) },
                                    label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { onRetryChapter(m.chapterId) },
                                modifier = Modifier.weight(1f)
                            ) { Text("Retry Chapter", color = MwrAccent) }
                            Button(
                                onClick = { onResolve(m.id, !m.isResolved) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (m.isResolved) MwrPrimaryContainer else MwrPrimary,
                                    contentColor = if (m.isResolved) MwrAccent else MwrBackground
                                ),
                                modifier = Modifier.weight(1f)
                            ) { Text(if (m.isResolved) "Reopen" else "Mark Resolved") }
                        }
                    }
                }
            }
        }
    }
}
