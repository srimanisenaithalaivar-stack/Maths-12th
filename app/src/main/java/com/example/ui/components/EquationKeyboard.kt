package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBorder
import com.example.ui.theme.MwrCard
import com.example.ui.theme.MwrCardElevated
import com.example.ui.theme.MwrError
import com.example.ui.theme.MwrPrimaryContainer
import com.example.ui.theme.MwrTextPrimary

@Composable
fun EquationKeyboard(
    onInsert: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    isLogicMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val rows = if (isLogicMode) {
        listOf(
            listOf("p", "q", "r", "¬", "∧", "∨"),
            listOf("→", "↔", "(", ")", "⌫", "CLR")
        )
    } else {
        listOf(
            listOf("7", "8", "9", "+", "−", "^"),
            listOf("4", "5", "6", "×", "÷", "√("),
            listOf("1", "2", "3", "(", ")", "x"),
            listOf("0", ".", "/", "π", "y", "⌫"),
            listOf("=", "≤", "≥", "∫", "d/dx", "CLR")
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MwrCard)
            .border(1.dp, MwrBorder, RoundedCornerShape(14.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = if (isLogicMode) "Logic Symbol Keyboard" else "Mathematics Keyboard",
            style = MaterialTheme.typography.labelSmall,
            color = MwrAccent,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEach { key ->
                    val isDestructive = key == "CLR"
                    val isAction = key == "⌫"
                    val isOperator = key in setOf("+", "−", "×", "÷", "^", "√(", "¬", "∧", "∨", "→", "↔", "=", "≤", "≥", "∫", "d/dx")
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    isDestructive -> MwrError.copy(alpha = 0.16f)
                                    isOperator -> MwrPrimaryContainer
                                    else -> MwrCardElevated
                                }
                            )
                            .border(
                                1.dp,
                                if (isOperator) MwrAccent.copy(alpha = 0.25f) else MwrBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                when (key) {
                                    "⌫" -> onBackspace()
                                    "CLR" -> onClear()
                                    "−" -> onInsert("-")
                                    "×" -> onInsert("*")
                                    "÷" -> onInsert("/")
                                    else -> onInsert(key)
                                }
                            }
                            .testTag("math_key_$key"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = if (isOperator || isAction || isDestructive) FontWeight.Bold else FontWeight.Medium,
                            fontSize = if (key.length > 2) 11.sp else 15.sp,
                            color = when {
                                isDestructive -> MwrError
                                isOperator -> MwrAccent
                                else -> MwrTextPrimary
                            },
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
