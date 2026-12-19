package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.components.OfflineBadge
import com.example.ui.components.WarRoomCard
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBackground
import com.example.ui.theme.MwrError
import com.example.ui.theme.MwrPrimary
import com.example.ui.theme.MwrTextPrimary
import com.example.ui.theme.MwrTextSecondary
import kotlinx.coroutines.launch

@Composable
fun SettingsBackupScreen(
    onEditSetup: () -> Unit,
    onExportJson: suspend () -> String,
    onImportJson: (String) -> Unit,
    onResetAll: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var exportedText by remember { mutableStateOf("") }
    var importText by remember { mutableStateOf("") }
    var showImport by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset All Local Progress?", color = MwrTextPrimary) },
            text = { Text("This clears all topic mastery, attempts, mistakes, bookmarks, tasks, and mock history. This cannot be undone.", color = MwrTextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    onResetAll()
                }) { Text("Reset Everything", color = MwrError) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel", color = MwrAccent) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MwrBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            WarRoomCard {
                OfflineBadge()
                Spacer(modifier = Modifier.height(8.dp))
                Text("Maths War Room v1.0", style = MaterialTheme.typography.titleLarge, color = MwrTextPrimary)
                Text(
                    "Maharashtra HSC Class 12 Commerce (Subject Code 88). Built strictly offline: zero network calls, zero login, zero ads, zero tracking, zero external AI APIs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MwrTextSecondary
                )
            }
        }

        item {
            WarRoomCard {
                Text("Exam Preferences", style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Update your exam date, daily study hours, target score, or weak chapters.", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onEditSetup,
                    colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Edit Setup & Preferences") }
            }
        }

        item {
            WarRoomCard {
                Text("Portable Backup & Restore (JSON)", style = MaterialTheme.typography.titleMedium, color = MwrTextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Export your progress safely to share/save offline with zero storage permissions required.", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        scope.launch {
                            val json = onExportJson()
                            exportedText = json
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Maths War Room Backup")
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Save or Share Backup JSON"))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Export & Share Backup") }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showImport = !showImport },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (showImport) "Hide Import Box" else "Restore from Backup JSON", color = MwrAccent) }

                if (showImport) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = importText,
                        onValueChange = { importText = it },
                        label = { Text("Paste Maths War Room JSON") },
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            onImportJson(importText)
                            importText = ""
                            showImport = false
                        },
                        enabled = importText.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Restore Progress") }
                }

                if (exportedText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Backup generated (${exportedText.length} chars).", style = MaterialTheme.typography.bodySmall, color = MwrAccent)
                }
            }
        }

        item {
            WarRoomCard {
                Text("Reset Local Data", style = MaterialTheme.typography.titleMedium, color = MwrError)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Reset All Progress", color = MwrError) }
            }
        }
    }
}
