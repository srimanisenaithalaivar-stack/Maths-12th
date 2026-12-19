package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ChapterEntity
import com.example.ui.components.OfflineBadge
import com.example.ui.components.WarRoomCard
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBackground
import com.example.ui.theme.MwrBorder
import com.example.ui.theme.MwrCardElevated
import com.example.ui.theme.MwrPrimary
import com.example.ui.theme.MwrPrimaryContainer
import com.example.ui.theme.MwrTextPrimary
import com.example.ui.theme.MwrTextSecondary
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(
    chapters: List<ChapterEntity>,
    initialName: String = "",
    initialExamEpochDay: Long = LocalDate.now().plusDays(45).toEpochDay(),
    initialDailyHours: Float = 2.5f,
    initialSessionMinutes: Int = 45,
    initialTargetMarks: Int = 72,
    initialWeakIds: Set<Int> = emptySet(),
    onComplete: (String, Long, Float, Int, Int, Set<Int>) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var examEpochDay by remember { mutableLongStateOf(initialExamEpochDay) }
    var dailyHours by remember { mutableFloatStateOf(initialDailyHours) }
    var sessionMinutes by remember { mutableIntStateOf(initialSessionMinutes) }
    var targetMarks by remember { mutableIntStateOf(initialTargetMarks) }
    var weakIds by remember { mutableStateOf(initialWeakIds) }
    var showDatePicker by remember { mutableStateOf(false) }

    val examDate = remember(examEpochDay) { LocalDate.ofEpochDay(examEpochDay) }
    val daysLeft = max(0L, examEpochDay - LocalDate.now().toEpochDay())
    val dateFmt = remember { DateTimeFormatter.ofPattern("dd MMM yyyy") }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = examDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        examEpochDay = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                    }
                    showDatePicker = false
                }) { Text("Set Date", color = MwrAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = MwrTextSecondary) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MwrBackground)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MwrPrimaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Functions,
                        contentDescription = "Maths War Room",
                        tint = MwrAccent,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("MATHS WAR ROOM", style = MaterialTheme.typography.headlineMedium, color = MwrTextPrimary)
                    Text("Your Mathematics. Your Strategy. Your Marks.", style = MaterialTheme.typography.bodySmall, color = MwrAccent)
                }
                OfflineBadge()
            }

            Text(
                text = "Set up your Maharashtra HSC Class 12 Commerce Mathematics & Statistics preparation plan. No login, no internet, everything stays on your device.",
                style = MaterialTheme.typography.bodyMedium,
                color = MwrTextSecondary
            )

            WarRoomCard {
                Text("Student Name (Optional)", style = MaterialTheme.typography.labelLarge, color = MwrTextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("e.g., Aarav", color = MwrTextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MwrPrimary,
                        unfocusedBorderColor = MwrBorder,
                        focusedTextColor = MwrTextPrimary,
                        unfocusedTextColor = MwrTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("setup_name_input")
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text("Target Exam Date", style = MaterialTheme.typography.labelLarge, color = MwrTextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MwrCardElevated,
                    border = BorderStroke(1.dp, MwrBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                        .testTag("setup_date_button")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = "Pick exam date", tint = MwrAccent)
                            Text(examDate.format(dateFmt), style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                        }
                        Text("$daysLeft days left", style = MaterialTheme.typography.labelLarge, color = MwrAccent)
                    }
                }
            }

            WarRoomCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Daily Study Hours", style = MaterialTheme.typography.labelLarge, color = MwrTextPrimary)
                    Text("${String.format("%.1f", dailyHours)} hrs / day", style = MaterialTheme.typography.labelLarge, color = MwrAccent)
                }
                Slider(
                    value = dailyHours,
                    onValueChange = { dailyHours = ((it * 2).toInt() / 2f).coerceIn(1f, 8f) },
                    valueRange = 1f..8f,
                    colors = SliderDefaults.colors(thumbColor = MwrAccent, activeTrackColor = MwrPrimary)
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text("Preferred Session Duration", style = MaterialTheme.typography.labelLarge, color = MwrTextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(25, 45, 60, 90).forEach { mins ->
                        FilterChip(
                            selected = sessionMinutes == mins,
                            onClick = { sessionMinutes = mins },
                            label = { Text("${mins}m") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MwrPrimaryContainer,
                                selectedLabelColor = MwrAccent
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Target Board Score (out of 80)", style = MaterialTheme.typography.labelLarge, color = MwrTextPrimary)
                    Text("$targetMarks / 80", style = MaterialTheme.typography.labelLarge, color = MwrAccent)
                }
                Slider(
                    value = targetMarks.toFloat(),
                    onValueChange = { targetMarks = it.toInt() },
                    valueRange = 35f..80f,
                    colors = SliderDefaults.colors(thumbColor = MwrAccent, activeTrackColor = MwrPrimary)
                )
            }

            if (chapters.isNotEmpty()) {
                WarRoomCard {
                    Text("Chapters Needing Extra Focus", style = MaterialTheme.typography.labelLarge, color = MwrTextPrimary)
                    Text("We'll prioritize these in your daily schedule.", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        chapters.forEach { ch ->
                            val selected = ch.id in weakIds
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    weakIds = if (selected) weakIds - ch.id else weakIds + ch.id
                                },
                                label = { Text(ch.shortTitle, style = MaterialTheme.typography.bodySmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MwrPrimaryContainer,
                                    selectedLabelColor = MwrAccent
                                )
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onComplete(name, examEpochDay, dailyHours, sessionMinutes, targetMarks, weakIds)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("setup_launch_button")
            ) {
                Text("Enter Maths War Room", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
