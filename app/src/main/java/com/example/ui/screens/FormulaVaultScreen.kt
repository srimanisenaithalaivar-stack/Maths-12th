package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.OutlinedFlag
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.FormulaEntity
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FormulaBlock
import com.example.ui.components.StatusPill
import com.example.ui.components.WarRoomCard
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBackground
import com.example.ui.theme.MwrBorder
import com.example.ui.theme.MwrPrimary
import com.example.ui.theme.MwrPrimaryContainer
import com.example.ui.theme.MwrTextPrimary
import com.example.ui.theme.MwrTextSecondary
import com.example.ui.theme.MwrWarning
import com.example.ui.theme.MwrWarningContainer
import com.example.ui.viewmodel.WarRoomUiState

@Composable
fun FormulaVaultScreen(
    state: WarRoomUiState,
    onToggleBookmark: (Int, Boolean) -> Unit,
    onToggleDifficult: (Int, Boolean) -> Unit,
    onRecordReview: (Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filterMode by remember { mutableIntStateOf(0) } // 0=All, 1=Bookmarked, 2=Difficult
    var selectedChapterId by remember { mutableStateOf<Int?>(null) }
    var expandedId by remember { mutableStateOf<Int?>(null) }
    var studyMode by remember { mutableIntStateOf(0) } // 0=Vault, 1=Revision Flashcards, 2=Random Quiz

    val filtered = remember(state.formulas, query, filterMode, selectedChapterId) {
        state.formulas.filter { f ->
            val matchQuery = query.isBlank() ||
                f.title.contains(query, ignoreCase = true) ||
                f.expression.contains(query, ignoreCase = true) ||
                f.explanation.contains(query, ignoreCase = true)
            val matchFilter = when (filterMode) {
                1 -> f.isBookmarked
                2 -> f.isDifficult
                else -> true
            }
            val matchCh = selectedChapterId == null || f.chapterId == selectedChapterId
            matchQuery && matchFilter && matchCh
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MwrBackground)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        // Mode switcher
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = studyMode == 0,
                onClick = { studyMode = 0 },
                label = { Text("Vault") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MwrPrimaryContainer, selectedLabelColor = MwrAccent)
            )
            FilterChip(
                selected = studyMode == 1,
                onClick = { studyMode = 1 },
                leadingIcon = { Icon(Icons.Rounded.Style, contentDescription = null, modifier = Modifier.padding(0.dp)) },
                label = { Text("Revise") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MwrPrimaryContainer, selectedLabelColor = MwrAccent)
            )
            FilterChip(
                selected = studyMode == 2,
                onClick = { studyMode = 2 },
                leadingIcon = { Icon(Icons.Rounded.Quiz, contentDescription = null) },
                label = { Text("Quiz") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MwrPrimaryContainer, selectedLabelColor = MwrAccent)
            )
        }

        when (studyMode) {
            1 -> FormulaRevisionView(
                formulas = if (filtered.isNotEmpty()) filtered else state.formulas,
                onToggleDifficult = onToggleDifficult,
                onRecordReview = onRecordReview
            )
            2 -> FormulaQuizView(
                formulas = state.formulas,
                onRecordReview = onRecordReview
            )
            else -> {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search formula, theorem, or symbol...", color = MwrTextSecondary) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = MwrAccent) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MwrPrimary,
                        unfocusedBorderColor = MwrBorder,
                        focusedTextColor = MwrTextPrimary,
                        unfocusedTextColor = MwrTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("formula_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filterMode == 0 && selectedChapterId == null,
                        onClick = { filterMode = 0; selectedChapterId = null },
                        label = { Text("All (${state.formulas.size})") }
                    )
                    FilterChip(
                        selected = filterMode == 1,
                        onClick = { filterMode = if (filterMode == 1) 0 else 1 },
                        label = { Text("Saved") }
                    )
                    FilterChip(
                        selected = filterMode == 2,
                        onClick = { filterMode = if (filterMode == 2) 0 else 2 },
                        label = { Text("Difficult") }
                    )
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
                        icon = Icons.Rounded.Search,
                        title = "No matching formulas",
                        subtitle = "Clear filters or try a different search term."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { f ->
                            val isExpanded = expandedId == f.id
                            WarRoomCard(
                                onClick = { expandedId = if (isExpanded) null else f.id },
                                modifier = Modifier.testTag("formula_card_${f.id}")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = state.chapterTitle(f.chapterId),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MwrAccent
                                        )
                                        Text(f.title, style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                                    }
                                    Row {
                                        IconButton(onClick = { onToggleDifficult(f.id, f.isDifficult) }) {
                                            Icon(
                                                imageVector = if (f.isDifficult) Icons.Rounded.Flag else Icons.Rounded.OutlinedFlag,
                                                contentDescription = "Mark difficult",
                                                tint = if (f.isDifficult) MwrWarning else MwrTextSecondary
                                            )
                                        }
                                        IconButton(onClick = { onToggleBookmark(f.id, f.isBookmarked) }) {
                                            Icon(
                                                imageVector = if (f.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                contentDescription = "Bookmark formula",
                                                tint = if (f.isBookmarked) MwrAccent else MwrTextSecondary
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                FormulaBlock(f.expression)
                                AnimatedVisibility(visible = isExpanded) {
                                    Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(f.explanation, style = MaterialTheme.typography.bodyMedium, color = MwrTextPrimary)
                                        Text("Symbols: ${f.symbolMeanings}", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                                        Text("When to use: ${f.whenToUse}", style = MaterialTheme.typography.bodySmall, color = MwrAccent)
                                        Text("Worked example: ${f.workedExample}", style = MaterialTheme.typography.bodySmall, color = MwrTextPrimary)
                                        if (f.reviewCount > 0) {
                                            StatusPill("Reviewed ${f.reviewCount}x")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormulaRevisionView(
    formulas: List<FormulaEntity>,
    onToggleDifficult: (Int, Boolean) -> Unit,
    onRecordReview: (Int) -> Unit
) {
    if (formulas.isEmpty()) return
    // Prioritize difficult formulas first for repeated revision
    val deck = remember(formulas) { formulas.sortedByDescending { if (it.isDifficult) 1 else 0 } }
    var idx by remember { mutableIntStateOf(0) }
    var revealed by remember { mutableStateOf(false) }
    val current = deck[idx % deck.size]

    Column(
        modifier = Modifier.fillMaxSize().padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "Card ${(idx % deck.size) + 1} of ${deck.size}  •  Tap card to reveal",
            style = MaterialTheme.typography.labelMedium,
            color = MwrTextSecondary
        )
        WarRoomCard(
            modifier = Modifier.fillMaxWidth().clickable { revealed = !revealed },
            containerColor = if (revealed) MwrPrimaryContainer else MaterialTheme.colorScheme.surfaceVariant
        ) {
            if (current.isDifficult) {
                StatusPill("DIFFICULT • REPEAT", color = MwrWarning, backgroundColor = MwrWarningContainer)
                Spacer(modifier = Modifier.height(8.dp))
            }
            Text(current.title, style = MaterialTheme.typography.headlineSmall, color = MwrTextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(current.whenToUse, style = MaterialTheme.typography.bodyMedium, color = MwrTextSecondary)
            Spacer(modifier = Modifier.height(18.dp))
            if (revealed) {
                FormulaBlock(current.expression)
                Spacer(modifier = Modifier.height(10.dp))
                Text(current.explanation, style = MaterialTheme.typography.bodyMedium, color = MwrTextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Example: ${current.workedExample}", style = MaterialTheme.typography.bodySmall, color = MwrAccent)
            } else {
                Text("Recall the formula, then tap to check.", style = MaterialTheme.typography.bodyMedium, color = MwrAccent)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = {
                    onToggleDifficult(current.id, false) // mark difficult
                    onRecordReview(current.id)
                    revealed = false
                    idx++
                },
                modifier = Modifier.weight(1f)
            ) { Text("Needs Repeat", color = MwrWarning) }
            Button(
                onClick = {
                    onRecordReview(current.id)
                    revealed = false
                    idx++
                },
                colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                modifier = Modifier.weight(1f)
            ) { Text("Got It • Next") }
        }
    }
}

@Composable
private fun FormulaQuizView(
    formulas: List<FormulaEntity>,
    onRecordReview: (Int) -> Unit
) {
    if (formulas.size < 4) return
    var seed by remember { mutableIntStateOf(0) }
    var selectedOpt by remember { mutableStateOf<Int?>(null) }

    val questionData = remember(seed, formulas) {
        val shuffled = formulas.shuffled(kotlin.random.Random(seed + 17))
        val target = shuffled.first()
        val options = (listOf(target) + shuffled.drop(1).take(3)).shuffled(kotlin.random.Random(seed + 31))
        target to options
    }
    val (target, options) = questionData

    Column(
        modifier = Modifier.fillMaxSize().padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        WarRoomCard {
            Text("RANDOM FORMULA QUIZ", style = MaterialTheme.typography.labelSmall, color = MwrAccent)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Which formula matches:", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
            Text(target.title, style = MaterialTheme.typography.headlineSmall, color = MwrTextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(target.whenToUse, style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
        }

        options.forEach { opt ->
            val isChosen = selectedOpt == opt.id
            val isRight = opt.id == target.id
            val border = when {
                selectedOpt == null -> MwrBorder
                isRight -> MwrPrimary
                isChosen -> MwrWarning
                else -> MwrBorder
            }
            WarRoomCard(
                borderColor = border,
                containerColor = if (selectedOpt != null && isRight) MwrPrimaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                onClick = {
                    if (selectedOpt == null) {
                        selectedOpt = opt.id
                        onRecordReview(target.id)
                    }
                }
            ) {
                FormulaBlock(opt.expression)
            }
        }

        if (selectedOpt != null) {
            Button(
                onClick = {
                    selectedOpt = null
                    seed++
                },
                colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Next Random Formula") }
        }
    }
}
