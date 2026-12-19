package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.solver.LppPlotData
import com.example.solver.SolverSolution
import com.example.solver.TruthTableData
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBorder
import com.example.ui.theme.MwrCardElevated
import com.example.ui.theme.MwrError
import com.example.ui.theme.MwrErrorContainer
import com.example.ui.theme.MwrInfo
import com.example.ui.theme.MwrPrimary
import com.example.ui.theme.MwrPrimaryContainer
import com.example.ui.theme.MwrTextPrimary
import com.example.ui.theme.MwrTextSecondary
import kotlin.math.abs

@Composable
fun SolverSolutionCard(
    solution: SolverSolution,
    modifier: Modifier = Modifier
) {
    if (!solution.isSuccess) {
        WarRoomCard(
            modifier = modifier.fillMaxWidth(),
            containerColor = MwrErrorContainer,
            borderColor = MwrError.copy(alpha = 0.5f)
        ) {
            Text(
                text = "Unable to Compute",
                style = MaterialTheme.typography.titleMedium,
                color = MwrError
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = solution.errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MwrTextPrimary
            )
        }
        return
    }

    WarRoomCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = solution.title,
                style = MaterialTheme.typography.titleLarge,
                color = MwrTextPrimary,
                modifier = Modifier.weight(1f)
            )
            StatusPill(
                text = if (solution.isExact) "EXACT" else "APPROX",
                color = if (solution.isExact) MwrAccent else MwrInfo,
                backgroundColor = if (solution.isExact) MwrPrimaryContainer else MwrCardElevated
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        SolutionSection("1. GIVEN", solution.given)
        SolutionSection("2. REQUIRED", solution.required)
        SolutionSection("3. APPLICABLE FORMULA", solution.formula, isMath = true)
        SolutionSection("4. SUBSTITUTION", solution.substitution, isMath = true)

        Text("5. STEP-BY-STEP CALCULATION", style = MaterialTheme.typography.labelSmall, color = MwrAccent)
        Spacer(modifier = Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MwrCardElevated)
                .border(1.dp, MwrBorder, RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            solution.steps.forEach { step ->
                Text(
                    text = step,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = MwrTextPrimary
                )
            }
        }

        solution.truthTable?.let { tt ->
            Spacer(modifier = Modifier.height(12.dp))
            TruthTableView(tt)
        }

        solution.lppPlot?.let { plot ->
            Spacer(modifier = Modifier.height(12.dp))
            LppGraphCanvas(plot)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("6. FINAL ANSWER", style = MaterialTheme.typography.labelSmall, color = MwrAccent)
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MwrPrimaryContainer)
                .border(1.dp, MwrPrimary.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .padding(14.dp)
        ) {
            Text(
                text = solution.finalAnswer,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                color = MwrAccent
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text("7. VERIFICATION", style = MaterialTheme.typography.labelSmall, color = MwrTextSecondary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = solution.verification,
            style = MaterialTheme.typography.bodySmall,
            color = MwrTextSecondary
        )
    }
}

@Composable
private fun SolutionSection(title: String, body: String, isMath: Boolean = false) {
    Text(title, style = MaterialTheme.typography.labelSmall, color = MwrTextSecondary)
    Spacer(modifier = Modifier.height(3.dp))
    Text(
        text = body,
        fontFamily = if (isMath) JetBrainsMonoFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = if (isMath) MwrAccent else MwrTextPrimary
    )
    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
fun TruthTableView(data: TruthTableData) {
    val scroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scroll)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, MwrBorder, RoundedCornerShape(10.dp))
    ) {
        Row(modifier = Modifier.background(MwrPrimaryContainer)) {
            data.headers.forEach { h ->
                Text(
                    text = h,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MwrAccent,
                    modifier = Modifier
                        .widthIn(min = 52.dp)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
        data.rows.forEachIndexed { idx, row ->
            Row(
                modifier = Modifier.background(if (idx % 2 == 0) MwrCardElevated else MwrCardElevated.copy(alpha = 0.6f))
            ) {
                row.forEachIndexed { cIdx, cell ->
                    val isLast = cIdx == row.lastIndex
                    Text(
                        text = cell,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = if (isLast) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp,
                        color = when {
                            isLast && cell == "T" -> MwrAccent
                            isLast && cell == "F" -> MwrError
                            else -> MwrTextPrimary
                        },
                        modifier = Modifier
                            .widthIn(min = 52.dp)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LppGraphCanvas(plot: LppPlotData) {
    Column {
        Text("Feasible Region Sketch (x ≥ 0, y ≥ 0)", style = MaterialTheme.typography.labelSmall, color = MwrAccent)
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0E1210))
                .border(1.dp, MwrBorder, RoundedCornerShape(12.dp))
                .padding(18.dp)
        ) {
            val w = size.width
            val h = size.height
            val maxC = plot.maxCoord.toFloat().coerceAtLeast(1f)
            fun toScreen(x: Double, y: Double) = Offset(
                x = ((x.toFloat() / maxC) * w).coerceIn(0f, w),
                y = (h - (y.toFloat() / maxC) * h).coerceIn(0f, h)
            )

            // Axes
            drawLine(MwrTextSecondary, Offset(0f, h), Offset(w, h), strokeWidth = 2f)
            drawLine(MwrTextSecondary, Offset(0f, 0f), Offset(0f, h), strokeWidth = 2f)

            // Light grid
            for (i in 1..4) {
                val frac = i / 4f
                drawLine(MwrBorder.copy(alpha = 0.5f), Offset(0f, h * frac), Offset(w, h * frac), strokeWidth = 1f)
                drawLine(MwrBorder.copy(alpha = 0.5f), Offset(w * frac, 0f), Offset(w * frac, h), strokeWidth = 1f)
            }

            // Shaded feasible polygon
            if (plot.vertices.size >= 3) {
                val path = Path().apply {
                    val first = toScreen(plot.vertices[0].x, plot.vertices[0].y)
                    moveTo(first.x, first.y)
                    for (i in 1 until plot.vertices.size) {
                        val pt = toScreen(plot.vertices[i].x, plot.vertices[i].y)
                        lineTo(pt.x, pt.y)
                    }
                    close()
                }
                drawPath(path, color = MwrPrimary.copy(alpha = 0.30f))
            }

            // Constraint lines
            plot.constraints.forEachIndexed { idx, con ->
                val color = if (idx == 0) MwrInfo else MwrAccent
                val pts = mutableListOf<Offset>()
                if (abs(con.b) > 1e-6) {
                    val yAt0 = con.c / con.b
                    if (yAt0 in 0.0..plot.maxCoord * 2) pts.add(toScreen(0.0, yAt0))
                    val yAtMax = (con.c - con.a * plot.maxCoord) / con.b
                    if (yAtMax in 0.0..plot.maxCoord * 2) pts.add(toScreen(plot.maxCoord, yAtMax))
                }
                if (abs(con.a) > 1e-6) {
                    val xAt0 = con.c / con.a
                    if (xAt0 in 0.0..plot.maxCoord * 2) pts.add(toScreen(xAt0, 0.0))
                }
                if (pts.size >= 2) {
                    drawLine(color, pts.first(), pts.last(), strokeWidth = 3f)
                }
            }

            // Corner vertices & optimal point
            plot.vertices.forEach { v ->
                drawCircle(MwrTextPrimary, radius = 6f, center = toScreen(v.x, v.y))
            }
            val opt = toScreen(plot.optimalPoint.x, plot.optimalPoint.y)
            drawCircle(MwrAccent, radius = 11f, center = opt)
            drawCircle(MwrPrimary, radius = 6f, center = opt)
        }
    }
}
