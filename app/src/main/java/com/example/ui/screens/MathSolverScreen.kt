package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.solver.CalculusSolver
import com.example.solver.ExactFraction
import com.example.solver.LogicSolver
import com.example.solver.MatrixSolver
import com.example.solver.OptimizationSolver
import com.example.solver.SolverSolution
import com.example.solver.StatsAndCommerceSolver
import com.example.ui.components.EquationKeyboard
import com.example.ui.components.SolverSolutionCard
import com.example.ui.components.WarRoomCard
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBackground
import com.example.ui.theme.MwrBorder
import com.example.ui.theme.MwrPrimary
import com.example.ui.theme.MwrPrimaryContainer
import com.example.ui.theme.MwrTextPrimary
import com.example.ui.theme.MwrTextSecondary

enum class SolverModule(val label: String) {
    LOGIC("Logic"),
    MATRICES("Matrices"),
    DIFFERENTIATION("Diff."),
    APP_DERIV("Tangent/Max"),
    INTEGRATION("Integration"),
    DEF_INT("Def. Int."),
    DIFF_EQ("Diff. Eq."),
    REGRESSION("Regression"),
    TIME_SERIES("Time Series"),
    INDEX_NUM("Index No."),
    CBD_BILL("Bill Disc."),
    ANNUITY("Annuity"),
    LPP("LPP Graph"),
    ASSIGNMENT("Assignment"),
    SEQUENCING("Sequencing"),
    PROBABILITY("Probability")
}

@Composable
fun MathSolverScreen(
    onLogSolution: (String, SolverSolution) -> Unit
) {
    var activeModule by remember { mutableStateOf(SolverModule.LOGIC) }
    var solution by remember { mutableStateOf<SolverSolution?>(null) }
    var showKeyboard by remember { mutableStateOf(false) }

    // Logic inputs
    var logicExpr by remember { mutableStateOf("(p → q) ↔ (¬p ∨ q)") }
    var logicExprB by remember { mutableStateOf("¬p ∨ q") }
    var logicMode by remember { mutableIntStateOf(0) } // 0=Truth table, 1=Equivalence

    // Matrix inputs
    var matMode by remember { mutableIntStateOf(0) } // 0=Inv2x2, 1=Mul2x2, 2=Add2x2, 3=Sub2x2, 4=Inv3x3, 5=Sys2x2
    var mA by remember { mutableStateOf("2, 1, 5, 3") }
    var mB by remember { mutableStateOf("1, 0, 2, 4") }
    var m3 by remember { mutableStateOf("1, 2, 3, 0, 1, 4, 5, 6, 0") }
    var sysEq1 by remember { mutableStateOf("2, 1, 5") }
    var sysEq2 by remember { mutableStateOf("1, 3, 5") }

    // Calculus inputs
    var calcPoly by remember { mutableStateOf("3x^3 - 5x^2 + 7x - 2") }
    var calcX by remember { mutableStateOf("1") }
    var quadA by remember { mutableStateOf("-1") }
    var quadB by remember { mutableStateOf("6") }
    var quadC by remember { mutableStateOf("2") }
    var derivAppMode by remember { mutableIntStateOf(0) } // 0=Tangent, 1=Max/Min
    var intPoly by remember { mutableStateOf("3x^2 + 4x") }
    var defA by remember { mutableStateOf("0") }
    var defB by remember { mutableStateOf("2") }
    var deN0 by remember { mutableStateOf("1000") }
    var deK by remember { mutableStateOf("0.05") }
    var deT by remember { mutableStateOf("10") }
    var deDecay by remember { mutableStateOf(false) }

    // Stats & Commerce inputs
    var regX by remember { mutableStateOf("1, 2, 3, 4, 5") }
    var regY by remember { mutableStateOf("2, 4, 5, 4, 5") }
    var regPredX by remember { mutableStateOf("6") }
    var tsVals by remember { mutableStateOf("10, 12, 15, 14, 18, 22, 24") }
    var tsPeriod by remember { mutableIntStateOf(3) }
    var idxP0 by remember { mutableStateOf("10, 20, 30") }
    var idxP1 by remember { mutableStateOf("12, 25, 36") }
    var idxQ0 by remember { mutableStateOf("5, 4, 2") }
    var idxQ1 by remember { mutableStateOf("6, 5, 3") }
    var billSd by remember { mutableStateOf("5200") }
    var billRate by remember { mutableStateOf("8") }
    var billMonths by remember { mutableStateOf("6") }
    var annC by remember { mutableStateOf("1000") }
    var annRate by remember { mutableStateOf("10") }
    var annN by remember { mutableStateOf("2") }
    var annDue by remember { mutableStateOf(false) }

    // Operations Research inputs
    var lppObjA by remember { mutableStateOf("3") }
    var lppObjB by remember { mutableStateOf("2") }
    var lppMax by remember { mutableStateOf(true) }
    var lppC1 by remember { mutableStateOf("1, 1, 5") }
    var lppC1Op by remember { mutableStateOf("<=") }
    var lppC2 by remember { mutableStateOf("2, 1, 8") }
    var lppC2Op by remember { mutableStateOf("<=") }
    var assignMat by remember { mutableStateOf("9, 2, 7\n6, 4, 3\n5, 8, 1") }
    var assignMax by remember { mutableStateOf(false) }
    var seqM1 by remember { mutableStateOf("5, 1, 9, 3, 10") }
    var seqM2 by remember { mutableStateOf("2, 6, 7, 8, 4") }

    // Probability inputs
    var probMode by remember { mutableIntStateOf(0) } // 0=Discrete, 1=Binomial, 2=Poisson
    var probXList by remember { mutableStateOf("0, 1, 2") }
    var probPList by remember { mutableStateOf("0.2, 0.5, 0.3") }
    var binN by remember { mutableStateOf("10") }
    var binP by remember { mutableStateOf("0.4") }
    var binX by remember { mutableStateOf("3") }
    var poiM by remember { mutableStateOf("2") }
    var poiX by remember { mutableStateOf("1") }

    fun solveAndLog(result: SolverSolution) {
        solution = result
        onLogSolution(activeModule.label, result)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MwrBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Offline Step-by-Step Math Solver",
            style = MaterialTheme.typography.headlineSmall,
            color = MwrTextPrimary
        )
        Text(
            text = "Exact rational arithmetic & numerical algorithms running 100% locally. Unsupported forms are flagged transparently.",
            style = MaterialTheme.typography.bodySmall,
            color = MwrTextSecondary
        )

        // Horizontal Module Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SolverModule.entries.forEach { mod ->
                FilterChip(
                    selected = activeModule == mod,
                    onClick = {
                        activeModule = mod
                        solution = null
                    },
                    label = { Text(mod.label, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MwrPrimaryContainer,
                        selectedLabelColor = MwrAccent
                    ),
                    modifier = Modifier.testTag("solver_tab_${mod.name.lowercase()}")
                )
            }
        }

        WarRoomCard {
            when (activeModule) {
                SolverModule.LOGIC -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = logicMode == 0, onClick = { logicMode = 0 }, label = { Text("Truth Table") })
                        FilterChip(selected = logicMode == 1, onClick = { logicMode = 1 }, label = { Text("Equivalence") })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SolverField("Statement Expression A", logicExpr) { logicExpr = it }
                    if (logicMode == 1) {
                        Spacer(modifier = Modifier.height(8.dp))
                        SolverField("Statement Expression B", logicExprB) { logicExprB = it }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    EquationKeyboard(
                        isLogicMode = true,
                        onInsert = { logicExpr += it },
                        onBackspace = { if (logicExpr.isNotEmpty()) logicExpr = logicExpr.dropLast(1) },
                        onClear = { logicExpr = "" }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton {
                        val res = if (logicMode == 0) LogicSolver.generateTruthTable(logicExpr)
                        else LogicSolver.checkEquivalence(logicExpr, logicExprB)
                        solveAndLog(res)
                    }
                }

                SolverModule.MATRICES -> {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Det/Inv 2×2", "A×B 2×2", "A+B 2×2", "A−B 2×2", "Det/Inv 3×3", "AX=B 2×2").forEachIndexed { i, t ->
                            FilterChip(selected = matMode == i, onClick = { matMode = i }, label = { Text(t) })
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    when (matMode) {
                        0 -> SolverField("Matrix A (row-wise: a,b,c,d)", mA) { mA = it }
                        1, 2, 3 -> {
                            SolverField("Matrix A (a,b,c,d)", mA) { mA = it }
                            Spacer(modifier = Modifier.height(8.dp))
                            SolverField("Matrix B (a,b,c,d)", mB) { mB = it }
                        }
                        4 -> SolverField("Matrix 3×3 (9 comma values)", m3) { m3 = it }
                        5 -> {
                            SolverField("Eq 1 coeffs (a₁, b₁, c₁ for a₁x+b₁y=c₁)", sysEq1) { sysEq1 = it }
                            Spacer(modifier = Modifier.height(8.dp))
                            SolverField("Eq 2 coeffs (a₂, b₂, c₂)", sysEq2) { sysEq2 = it }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton {
                        val err = SolverSolution(false, "Matrices", errorMessage = "Check matrix values (integers or fractions like 1/2).")
                        val res = when (matMode) {
                            0 -> MatrixSolver.parseMatrix2x2(mA.split(","))?.let { MatrixSolver.determinantAndInverse2x2(it) } ?: err
                            1 -> {
                                val a = MatrixSolver.parseMatrix2x2(mA.split(","))
                                val b = MatrixSolver.parseMatrix2x2(mB.split(","))
                                if (a != null && b != null) MatrixSolver.multiply2x2(a, b) else err
                            }
                            2, 3 -> {
                                val a = MatrixSolver.parseMatrix2x2(mA.split(","))
                                val b = MatrixSolver.parseMatrix2x2(mB.split(","))
                                if (a != null && b != null) MatrixSolver.addSub2x2(a, b, matMode == 2) else err
                            }
                            4 -> MatrixSolver.parseMatrix3x3(m3.split(","))?.let { MatrixSolver.determinantAndInverse3x3(it) } ?: err
                            else -> {
                                val e1 = sysEq1.split(",").mapNotNull { ExactFraction.parse(it) }
                                val e2 = sysEq2.split(",").mapNotNull { ExactFraction.parse(it) }
                                if (e1.size == 3 && e2.size == 3) MatrixSolver.solveLinearSystem2x2(e1[0], e1[1], e1[2], e2[0], e2[1], e2[2]) else err
                            }
                        }
                        solveAndLog(res)
                    }
                }

                SolverModule.DIFFERENTIATION -> {
                    SolverField("Polynomial y = f(x)", calcPoly) { calcPoly = it }
                    Spacer(modifier = Modifier.height(8.dp))
                    SolverField("Optional evaluate at x =", calcX) { calcX = it }
                    ToggleKeyboardButton(showKeyboard) { showKeyboard = !showKeyboard }
                    if (showKeyboard) {
                        Spacer(modifier = Modifier.height(6.dp))
                        EquationKeyboard(
                            onInsert = { calcPoly += it },
                            onBackspace = { if (calcPoly.isNotEmpty()) calcPoly = calcPoly.dropLast(1) },
                            onClear = { calcPoly = "" }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton { solveAndLog(CalculusSolver.differentiatePolynomial(calcPoly, calcX)) }
                }

                SolverModule.APP_DERIV -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = derivAppMode == 0, onClick = { derivAppMode = 0 }, label = { Text("Tangent & Normal") })
                        FilterChip(selected = derivAppMode == 1, onClick = { derivAppMode = 1 }, label = { Text("Maxima / Minima") })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (derivAppMode == 0) {
                        SolverField("Curve y = f(x)", calcPoly) { calcPoly = it }
                        Spacer(modifier = Modifier.height(8.dp))
                        SolverField("At x₁ =", calcX) { calcX = it }
                        Spacer(modifier = Modifier.height(10.dp))
                        SolveButton { solveAndLog(CalculusSolver.tangentAndNormal(calcPoly, calcX)) }
                    } else {
                        Text("For f(x) = ax² + bx + c:", style = MaterialTheme.typography.bodySmall, color = MwrTextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SolverField("a", quadA, Modifier.weight(1f)) { quadA = it }
                            SolverField("b", quadB, Modifier.weight(1f)) { quadB = it }
                            SolverField("c", quadC, Modifier.weight(1f)) { quadC = it }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        SolveButton { solveAndLog(CalculusSolver.analyzeQuadraticExtrema(quadA, quadB, quadC)) }
                    }
                }

                SolverModule.INTEGRATION -> {
                    SolverField("Integrand f(x) in ∫ f(x) dx", intPoly) { intPoly = it }
                    ToggleKeyboardButton(showKeyboard) { showKeyboard = !showKeyboard }
                    if (showKeyboard) {
                        Spacer(modifier = Modifier.height(6.dp))
                        EquationKeyboard(
                            onInsert = { intPoly += it },
                            onBackspace = { if (intPoly.isNotEmpty()) intPoly = intPoly.dropLast(1) },
                            onClear = { intPoly = "" }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton { solveAndLog(CalculusSolver.integrateIndefinite(intPoly)) }
                }

                SolverModule.DEF_INT -> {
                    SolverField("Integrand f(x)", intPoly) { intPoly = it }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SolverField("Lower limit a", defA, Modifier.weight(1f)) { defA = it }
                        SolverField("Upper limit b", defB, Modifier.weight(1f)) { defB = it }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton { solveAndLog(CalculusSolver.integrateDefinite(intPoly, defA, defB)) }
                }

                SolverModule.DIFF_EQ -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !deDecay, onClick = { deDecay = false }, label = { Text("Growth (+k)") })
                        FilterChip(selected = deDecay, onClick = { deDecay = true }, label = { Text("Decay (−k)") })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SolverField("N₀", deN0, Modifier.weight(1f)) { deN0 = it }
                        SolverField("Rate k", deK, Modifier.weight(1f)) { deK = it }
                        SolverField("Time t", deT, Modifier.weight(1f)) { deT = it }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton { solveAndLog(CalculusSolver.solveGrowthDecayDE(deN0, deK, deT, deDecay)) }
                }

                SolverModule.REGRESSION -> {
                    SolverField("X values (comma-separated)", regX) { regX = it }
                    Spacer(modifier = Modifier.height(8.dp))
                    SolverField("Y values (comma-separated)", regY) { regY = it }
                    Spacer(modifier = Modifier.height(8.dp))
                    SolverField("Predict Y at X = (optional)", regPredX) { regPredX = it }
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton { solveAndLog(StatsAndCommerceSolver.linearRegression(regX, regY, regPredX)) }
                }

                SolverModule.TIME_SERIES -> {
                    SolverField("Time series values (comma-separated)", tsVals) { tsVals = it }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 4, 5).forEach { p ->
                            FilterChip(selected = tsPeriod == p, onClick = { tsPeriod = p }, label = { Text("$p-yr MA") })
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton { solveAndLog(StatsAndCommerceSolver.timeSeriesMovingAverage(tsVals, tsPeriod)) }
                }

                SolverModule.INDEX_NUM -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SolverField("p₀ (base)", idxP0, Modifier.weight(1f)) { idxP0 = it }
                        SolverField("p₁ (curr)", idxP1, Modifier.weight(1f)) { idxP1 = it }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SolverField("q₀ (base)", idxQ0, Modifier.weight(1f)) { idxQ0 = it }
                        SolverField("q₁ (curr)", idxQ1, Modifier.weight(1f)) { idxQ1 = it }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton { solveAndLog(StatsAndCommerceSolver.indexNumbers(idxP0, idxP1, idxQ0, idxQ1)) }
                }

                SolverModule.CBD_BILL -> {
                    SolverField("Sum Due (₹)", billSd) { billSd = it }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SolverField("Rate % p.a.", billRate, Modifier.weight(1f)) { billRate = it }
                        SolverField("Unexpired Months", billMonths, Modifier.weight(1f)) { billMonths = it }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton { solveAndLog(StatsAndCommerceSolver.billDiscounting(billSd, billRate, billMonths)) }
                }

                SolverModule.ANNUITY -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !annDue, onClick = { annDue = false }, label = { Text("Ordinary") })
                        FilterChip(selected = annDue, onClick = { annDue = true }, label = { Text("Annuity Due") })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SolverField("Installment C (₹)", annC) { annC = it }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SolverField("Rate % / period", annRate, Modifier.weight(1f)) { annRate = it }
                        SolverField("Periods n", annN, Modifier.weight(1f)) { annN = it }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton { solveAndLog(StatsAndCommerceSolver.annuityCalculator(annC, annRate, annN, annDue)) }
                }

                SolverModule.LPP -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = lppMax, onClick = { lppMax = true }, label = { Text("Maximize Z") })
                        FilterChip(selected = !lppMax, onClick = { lppMax = false }, label = { Text("Minimize Z") })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SolverField("Z coeff x", lppObjA, Modifier.weight(1f)) { lppObjA = it }
                        SolverField("Z coeff y", lppObjB, Modifier.weight(1f)) { lppObjB = it }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SolverField("C1 (a,b,d)", lppC1, Modifier.weight(1f)) { lppC1 = it }
                        FilterChip(
                            selected = true,
                            onClick = { lppC1Op = if (lppC1Op == "<=") ">=" else "<=" },
                            label = { Text(lppC1Op) }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SolverField("C2 (a,b,d)", lppC2, Modifier.weight(1f)) { lppC2 = it }
                        FilterChip(
                            selected = true,
                            onClick = { lppC2Op = if (lppC2Op == "<=") ">=" else "<=" },
                            label = { Text(lppC2Op) }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton {
                        val oa = lppObjA.toDoubleOrNull()
                        val ob = lppObjB.toDoubleOrNull()
                        val c1 = lppC1.split(",").mapNotNull { it.trim().toDoubleOrNull() }
                        val c2 = lppC2.split(",").mapNotNull { it.trim().toDoubleOrNull() }
                        val res = if (oa != null && ob != null && c1.size == 3 && c2.size == 3) {
                            OptimizationSolver.solveLpp2Var(oa, ob, lppMax, c1[0], c1[1], lppC1Op, c1[2], c2[0], c2[1], lppC2Op, c2[2])
                        } else {
                            SolverSolution(false, "LPP", errorMessage = "Enter numeric coefficients as a, b, d.")
                        }
                        solveAndLog(res)
                    }
                }

                SolverModule.ASSIGNMENT -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !assignMax, onClick = { assignMax = false }, label = { Text("Minimize Cost") })
                        FilterChip(selected = assignMax, onClick = { assignMax = true }, label = { Text("Maximize Profit") })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SolverField("Balanced matrix (one row per line)", assignMat, singleLine = false) { assignMat = it }
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton {
                        val rows = assignMat.lines().map { it.trim() }.filter { it.isNotEmpty() }.map { line ->
                            line.split(",", " ").filter { it.isNotBlank() }.mapNotNull { it.toDoubleOrNull() }.toDoubleArray()
                        }.toTypedArray()
                        solveAndLog(OptimizationSolver.solveAssignment(rows, assignMax))
                    }
                }

                SolverModule.SEQUENCING -> {
                    SolverField("Machine 1 times (comma-separated)", seqM1) { seqM1 = it }
                    Spacer(modifier = Modifier.height(8.dp))
                    SolverField("Machine 2 times (comma-separated)", seqM2) { seqM2 = it }
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton { solveAndLog(OptimizationSolver.solveSequencing2Machines(seqM1, seqM2)) }
                }

                SolverModule.PROBABILITY -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = probMode == 0, onClick = { probMode = 0 }, label = { Text("Discrete") })
                        FilterChip(selected = probMode == 1, onClick = { probMode = 1 }, label = { Text("Binomial") })
                        FilterChip(selected = probMode == 2, onClick = { probMode = 2 }, label = { Text("Poisson") })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    when (probMode) {
                        0 -> {
                            SolverField("X values", probXList) { probXList = it }
                            Spacer(modifier = Modifier.height(8.dp))
                            SolverField("P(X) values (sum = 1)", probPList) { probPList = it }
                        }
                        1 -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SolverField("n", binN, Modifier.weight(1f)) { binN = it }
                                SolverField("p", binP, Modifier.weight(1f)) { binP = it }
                                SolverField("x", binX, Modifier.weight(1f)) { binX = it }
                            }
                        }
                        2 -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SolverField("Mean m", poiM, Modifier.weight(1f)) { poiM = it }
                                SolverField("x", poiX, Modifier.weight(1f)) { poiX = it }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SolveButton {
                        val res = when (probMode) {
                            0 -> StatsAndCommerceSolver.discreteProbability(probXList, probPList)
                            1 -> StatsAndCommerceSolver.binomialDistribution(binN, binP, binX)
                            else -> StatsAndCommerceSolver.poissonDistribution(poiM, poiX)
                        }
                        solveAndLog(res)
                    }
                }
            }
        }

        solution?.let { sol ->
            SolverSolutionCard(sol)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SolverField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 6,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MwrPrimary,
            unfocusedBorderColor = MwrBorder,
            focusedTextColor = MwrTextPrimary,
            unfocusedTextColor = MwrTextPrimary,
            focusedLabelColor = MwrAccent,
            unfocusedLabelColor = MwrTextSecondary
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun SolveButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = MwrPrimary, contentColor = MwrBackground),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("solver_calculate_button")
    ) {
        Text("Solve Step-by-Step", style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ToggleKeyboardButton(visible: Boolean, onClick: () -> Unit) {
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(if (visible) "Hide Math Keyboard" else "Show Math Keyboard", color = MwrAccent)
    }
}
