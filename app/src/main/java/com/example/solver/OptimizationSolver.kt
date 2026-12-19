package com.example.solver

import kotlin.math.abs
import kotlin.math.max

/**
 * Offline Operations Research Solver:
 * - Linear Programming (2-variable graphical corner-point method with plot coordinates)
 * - Assignment Problem (Exact Hungarian algorithm for 3x3 or 4x4 min/max matrices)
 * - Sequencing (Johnson's Rule for n jobs on 2 machines with idle time & total elapsed time)
 */
object OptimizationSolver {

    fun solveLpp2Var(
        objA: Double, objB: Double, isMaximize: Boolean,
        c1a: Double, c1b: Double, c1Op: String, c1Val: Double,
        c2a: Double, c2b: Double, c2Op: String, c2Val: Double
    ): SolverSolution {
        val constraints = listOf(
            ConstraintLine(c1a, c1b, c1Op, c1Val),
            ConstraintLine(c2a, c2b, c2Op, c2Val)
        )
        // Collect all candidate vertices from intersections of constraints and coordinate axes
        val allLines = mutableListOf<Triple<Double, Double, Double>>()
        allLines.add(Triple(c1a, c1b, c1Val))
        allLines.add(Triple(c2a, c2b, c2Val))
        allLines.add(Triple(1.0, 0.0, 0.0)) // x = 0
        allLines.add(Triple(0.0, 1.0, 0.0)) // y = 0

        val candidates = mutableListOf<Point2D>()
        for (i in allLines.indices) {
            for (j in i + 1 until allLines.size) {
                val (a1, b1, d1) = allLines[i]
                val (a2, b2, d2) = allLines[j]
                val det = a1 * b2 - a2 * b1
                if (abs(det) > 1e-9) {
                    val x = (d1 * b2 - d2 * b1) / det
                    val y = (a1 * d2 - a2 * d1) / det
                    if (x >= -1e-7 && y >= -1e-7) {
                        val pt = Point2D(max(0.0, x), max(0.0, y))
                        if (candidates.none { abs(it.x - pt.x) < 1e-5 && abs(it.y - pt.y) < 1e-5 }) {
                            candidates.add(pt)
                        }
                    }
                }
            }
        }

        val feasible = candidates.filter { pt ->
            constraints.all { con ->
                val lhs = con.a * pt.x + con.b * pt.y
                if (con.op == "<=") lhs <= con.c + 1e-6 else lhs >= con.c - 1e-6
            }
        }

        if (feasible.isEmpty()) {
            return SolverSolution(false, "Linear Programming", errorMessage = "No feasible region found (constraints conflict).")
        }

        val evaluated = feasible.map { pt -> pt to (objA * pt.x + objB * pt.y) }
        val optimal = if (isMaximize) evaluated.maxByOrNull { it.second }!! else evaluated.minByOrNull { it.second }!!
        val maxCoord = max(
            feasible.maxOf { max(it.x, it.y) },
            constraints.flatMap { con ->
                listOf(
                    if (abs(con.a) > 1e-9) con.c / con.a else 0.0,
                    if (abs(con.b) > 1e-9) con.c / con.b else 0.0
                )
            }.filter { it > 0 && it < 1e6 }.maxOrNull() ?: 10.0
        ) * 1.15

        // Sort feasible vertices counter-clockwise around centroid for polygon shading
        val cx = feasible.map { it.x }.average()
        val cy = feasible.map { it.y }.average()
        val sortedVertices = feasible.sortedBy { kotlin.math.atan2(it.y - cy, it.x - cx) }

        val steps = evaluated.map { (pt, z) ->
            "Corner (${pt.x.fmt(2)}, ${pt.y.fmt(2)})  ⇒  Z = ${objA.fmt(2)}(${pt.x.fmt(2)}) + ${objB.fmt(2)}(${pt.y.fmt(2)}) = ${z.fmt(2)}"
        }

        return SolverSolution(
            isSuccess = true,
            title = "Linear Programming (${if (isMaximize) "Maximize" else "Minimize"})",
            given = "Z = ${objA.fmt(2)}x + ${objB.fmt(2)}y\n${c1a.fmt(2)}x + ${c1b.fmt(2)}y $c1Op ${c1Val.fmt(2)}\n${c2a.fmt(2)}x + ${c2b.fmt(2)}y $c2Op ${c2Val.fmt(2)}\nx ≥ 0, y ≥ 0",
            required = "${if (isMaximize) "Maximum" else "Minimum"} value of Z and optimal (x, y)",
            formula = "Corner-Point Theorem: Optimal Z occurs at a vertex of the feasible region",
            substitution = "Evaluated Z at all ${feasible.size} feasible corner points.",
            steps = steps,
            finalAnswer = "${if (isMaximize) "Max" else "Min"} Z = ${optimal.second.fmt(2)} at (${optimal.first.x.fmt(2)}, ${optimal.first.y.fmt(2)})",
            isExact = false,
            verification = "All constraints verified at optimal point (note: check unboundedness manually for ≥ constraints).",
            lppPlot = LppPlotData(
                constraints = constraints,
                vertices = sortedVertices,
                optimalPoint = optimal.first,
                maxCoord = maxCoord.coerceAtLeast(2.0)
            )
        )
    }

    /**
     * Exact Hungarian algorithm (Kuhn-Munkres) for balanced n×n assignment matrix.
     */
    fun solveAssignment(matrix: Array<DoubleArray>, isMaximize: Boolean): SolverSolution {
        val n = matrix.size
        if (n !in 2..5 || matrix.any { it.size != n }) {
            return SolverSolution(false, "Assignment Problem", errorMessage = "Provide a square n×n matrix (n = 2..5).")
        }
        val maxVal = matrix.flatMap { it.toList() }.maxOrNull() ?: 0.0
        val cost = Array(n) { r ->
            DoubleArray(n) { c -> if (isMaximize) maxVal - matrix[r][c] else matrix[r][c] }
        }

        // Standard O(n^3) Hungarian algorithm (1-indexed internal arrays)
        val u = DoubleArray(n + 1)
        val v = DoubleArray(n + 1)
        val p = IntArray(n + 1)
        val way = IntArray(n + 1)

        for (i in 1..n) {
            p[0] = i
            var j0 = 0
            val minv = DoubleArray(n + 1) { Double.POSITIVE_INFINITY }
            val used = BooleanArray(n + 1)
            do {
                used[j0] = true
                val i0 = p[j0]
                var delta = Double.POSITIVE_INFINITY
                var j1 = 0
                for (j in 1..n) {
                    if (!used[j]) {
                        val cur = cost[i0 - 1][j - 1] - u[i0] - v[j]
                        if (cur < minv[j]) {
                            minv[j] = cur
                            way[j] = j0
                        }
                        if (minv[j] < delta) {
                            delta = minv[j]
                            j1 = j
                        }
                    }
                }
                for (j in 0..n) {
                    if (used[j]) {
                        u[p[j]] += delta
                        v[j] -= delta
                    } else {
                        minv[j] -= delta
                    }
                }
                j0 = j1
            } while (p[j0] != 0)
            do {
                val j1 = way[j0]
                p[j0] = p[j1]
                j0 = j1
            } while (j0 != 0)
        }

        val assignment = IntArray(n)
        for (j in 1..n) {
            assignment[p[j] - 1] = j - 1
        }
        val total = (0 until n).sumOf { r -> matrix[r][assignment[r]] }
        val steps = mutableListOf<String>()
        if (isMaximize) steps.add("Converted Maximization to Minimization by subtracting every entry from max = ${maxVal.fmt(2)}.")
        steps.add("Applied row/column reduction and optimal zero assignment (Hungarian method).")
        val colLabels = listOf("A", "B", "C", "D", "E")
        for (r in 0 until n) {
            val c = assignment[r]
            steps.add("Row ${r + 1} → Col ${colLabels[c]}  (Value = ${matrix[r][c].fmt(2)})")
        }

        return SolverSolution(
            isSuccess = true,
            title = "Assignment Problem (${if (isMaximize) "Maximization" else "Minimization"})",
            given = "${n}×${n} balanced matrix:\n" + matrix.joinToString("\n") { r -> r.joinToString("  ") { it.fmt(1).padStart(4) } },
            required = "Optimal 1-to-1 assignment and total ${if (isMaximize) "profit" else "cost"}",
            formula = "Hungarian Method: min lines covering all 0s = $n",
            substitution = "Evaluated optimal bijection on original matrix.",
            steps = steps,
            finalAnswer = "Optimal Total = ${total.fmt(2)}\n" +
                (0 until n).joinToString(", ") { r -> "R${r + 1}→${colLabels[assignment[r]]}" },
            isExact = true,
            verification = "Exact global optimum guaranteed by Kuhn-Munkres duality theorem ✓"
        )
    }

    /**
     * Johnson's Rule for n jobs on 2 machines (M1 then M2).
     */
    fun solveSequencing2Machines(m1Raw: String, m2Raw: String): SolverSolution {
        val m1 = parseDoubleList(m1Raw)
        val m2 = parseDoubleList(m2Raw)
        if (m1 == null || m2 == null || m1.size != m2.size || m1.size < 2 || m1.any { it < 0 } || m2.any { it < 0 }) {
            return SolverSolution(false, "Sequencing (Johnson's Rule)", errorMessage = "Enter equal lists of non-negative M1 and M2 times (at least 2 jobs).")
        }
        val n = m1.size
        val remaining = (0 until n).toMutableList()
        val front = mutableListOf<Int>()
        val back = mutableListOf<Int>()

        while (remaining.isNotEmpty()) {
            var bestJob = remaining[0]
            var bestTime = Double.POSITIVE_INFINITY
            var onM1 = true
            for (j in remaining) {
                if (m1[j] < bestTime) { bestTime = m1[j]; bestJob = j; onM1 = true }
                if (m2[j] < bestTime) { bestTime = m2[j]; bestJob = j; onM1 = false }
            }
            if (onM1) front.add(bestJob) else back.add(0, bestJob)
            remaining.remove(bestJob)
        }
        val sequence = front + back

        var t1 = 0.0
        var t2 = 0.0
        val steps = mutableListOf("Optimal sequence: " + sequence.joinToString(" → ") { "J${it + 1}" })
        for (j in sequence) {
            val in1 = t1
            val out1 = in1 + m1[j]
            val in2 = max(out1, t2)
            val out2 = in2 + m2[j]
            steps.add("J${j + 1}: M1 [${in1.fmt(1)}–${out1.fmt(1)}] | M2 [${in2.fmt(1)}–${out2.fmt(1)}]")
            t1 = out1
            t2 = out2
        }
        val elapsed = t2
        val idleM1 = elapsed - m1.sum()
        val idleM2 = elapsed - m2.sum()

        return SolverSolution(
            isSuccess = true,
            title = "Sequencing — Johnson's Rule (2 Machines)",
            given = "n = $n jobs\nM1: ${m1.joinToString { it.fmt(1) }}\nM2: ${m2.joinToString { it.fmt(1) }}",
            required = "Optimal sequence, Total Elapsed Time, Idle time on M1 & M2",
            formula = "Min on M1 → earliest slot; Min on M2 → latest slot; Idle = T − ΣMᵢ",
            substitution = "ΣM1 = ${m1.sum().fmt(2)},  ΣM2 = ${m2.sum().fmt(2)}",
            steps = steps,
            finalAnswer = "Sequence: ${sequence.joinToString(" → ") { "J${it + 1}" }}\nTotal Elapsed Time = ${elapsed.fmt(2)}\nIdle(M1) = ${idleM1.fmt(2)} | Idle(M2) = ${idleM2.fmt(2)}",
            isExact = true,
            verification = "Elapsed − ΣM2 = ${(elapsed - m2.sum()).fmt(2)} = Idle(M2) ✓"
        )
    }
}
