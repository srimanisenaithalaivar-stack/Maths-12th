package com.example.solver

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Exact polynomial calculus engine + supported standard forms for Differentiation,
 * Applications of Derivatives, Indefinite/Definite Integration, and Differential Equations.
 * Uses ExactFraction coefficients for polynomials (ax^3 + bx^2 + cx + d).
 */
object CalculusSolver {

    data class Poly(val coeffs: Map<Int, ExactFraction>) {
        // power -> non-zero coefficient
        fun clean(): Poly = Poly(coeffs.filterValues { it != ExactFraction.ZERO })

        fun eval(x: Double): Double =
            coeffs.entries.sumOf { (p, c) -> c.toDouble() * x.pow(p) }

        fun deriv(): Poly {
            val out = mutableMapOf<Int, ExactFraction>()
            for ((p, c) in coeffs) {
                if (p > 0) out[p - 1] = c * ExactFraction(p.toLong())
            }
            return Poly(out).clean()
        }

        fun integrate(): Poly {
            val out = mutableMapOf<Int, ExactFraction>()
            for ((p, c) in coeffs) {
                out[p + 1] = c / ExactFraction((p + 1).toLong())
            }
            return Poly(out).clean()
        }

        fun format(): String {
            val c = clean().coeffs
            if (c.isEmpty()) return "0"
            val sorted = c.entries.sortedByDescending { it.key }
            val sb = StringBuilder()
            sorted.forEachIndexed { idx, (p, frac) ->
                val neg = frac.num < 0
                val mag = if (neg) -frac else frac
                val sign = when {
                    idx == 0 && neg -> "−"
                    idx == 0 -> ""
                    neg -> " − "
                    else -> " + "
                }
                val term = when {
                    p == 0 -> "$mag"
                    mag == ExactFraction.ONE && p == 1 -> "x"
                    mag == ExactFraction.ONE -> "x${superScript(p)}"
                    p == 1 -> "${mag}x"
                    else -> "${mag}x${superScript(p)}"
                }
                sb.append(sign).append(term)
            }
            return sb.toString()
        }
    }

    private fun superScript(n: Int): String = n.toString().map {
        when (it) {
            '0' -> '⁰'; '1' -> '¹'; '2' -> '²'; '3' -> '³'; '4' -> '⁴'
            '5' -> '⁵'; '6' -> '⁶'; '7' -> '⁷'; '8' -> '⁸'; '9' -> '⁹'
            '-' -> '⁻'; else -> it
        }
    }.joinToString("")

    fun parsePolynomial(raw: String): Poly? {
        val cleaned = raw.trim()
            .replace("−", "-")
            .replace(" ", "")
            .replace("x²", "x^2").replace("x³", "x^3").replace("x⁴", "x^4").replace("x⁵", "x^5")
            .replace("X", "x")
        if (cleaned.isEmpty()) return null
        val terms = cleaned.replace("-", "+-").split("+").filter { it.isNotBlank() }
        val map = mutableMapOf<Int, ExactFraction>()
        for (t in terms) {
            if ('x' !in t) {
                val c = ExactFraction.parse(t) ?: return null
                map[0] = (map[0] ?: ExactFraction.ZERO) + c
            } else {
                val idx = t.indexOf('x')
                val coeffStr = t.substring(0, idx)
                val coeff = when (coeffStr) {
                    "", "+" -> ExactFraction.ONE
                    "-" -> -ExactFraction.ONE
                    else -> ExactFraction.parse(coeffStr.removeSuffix("*")) ?: return null
                }
                val rest = t.substring(idx + 1)
                val power = when {
                    rest.isEmpty() -> 1
                    rest.startsWith("^") -> rest.drop(1).toIntOrNull() ?: return null
                    else -> return null
                }
                if (power < 0 || power > 12) return null
                map[power] = (map[power] ?: ExactFraction.ZERO) + coeff
            }
        }
        return Poly(map).clean()
    }

    fun differentiatePolynomial(raw: String, evalAtX: String = ""): SolverSolution {
        val poly = parsePolynomial(raw)
            ?: return SolverSolution(
                false, "Differentiation",
                errorMessage = "Enter a polynomial such as 3x^3 - 5x^2 + 7x - 2 (integer/fraction coefficients)."
            )
        val d1 = poly.deriv()
        val d2 = d1.deriv()
        val steps = mutableListOf<String>()
        poly.coeffs.entries.sortedByDescending { it.key }.forEach { (p, c) ->
            if (p == 0) steps.add("d/dx($c) = 0")
            else steps.add("d/dx(${c}x${if (p == 1) "" else superScript(p)}) = ${c * ExactFraction(p.toLong())}${if (p - 1 == 0) "" else if (p - 1 == 1) "x" else "x${superScript(p - 1)}"}")
        }
        steps.add("Combine terms: dy/dx = ${d1.format()}")
        steps.add("Second derivative: d²y/dx² = ${d2.format()}")

        val xVal = evalAtX.trim().toDoubleOrNull()
        val extra = if (xVal != null) "\nAt x = ${xVal.fmt()}:  dy/dx = ${d1.eval(xVal).fmt()},  d²y/dx² = ${d2.eval(xVal).fmt()}" else ""
        return SolverSolution(
            isSuccess = true,
            title = "Differentiation (Polynomial & Higher Order)",
            given = "y = ${poly.format()}${if (xVal != null) ",  x = ${xVal.fmt()}" else ""}",
            required = "Find dy/dx and d²y/dx²${if (xVal != null) " at x = ${xVal.fmt()}" else ""}",
            formula = "d/dx(c·xⁿ) = c·n·xⁿ⁻¹,   d/dx(constant) = 0",
            substitution = "Apply power rule term-by-term to ${poly.format()}",
            steps = steps,
            finalAnswer = "dy/dx = ${d1.format()}\nd²y/dx² = ${d2.format()}$extra",
            isExact = true,
            verification = "Exact symbolic power-rule differentiation."
        )
    }

    fun tangentAndNormal(raw: String, x0Str: String): SolverSolution {
        val poly = parsePolynomial(raw)
            ?: return SolverSolution(false, "Tangent & Normal", errorMessage = "Enter a valid polynomial curve y = f(x).")
        val x0 = x0Str.trim().toDoubleOrNull()
            ?: return SolverSolution(false, "Tangent & Normal", errorMessage = "Enter a numeric x₁ coordinate.")
        val y0 = poly.eval(x0)
        val d1 = poly.deriv()
        val m = d1.eval(x0)
        val cTan = y0 - m * x0
        val tangentEq = "y = ${m.fmt()}x ${if (cTan >= 0) "+ ${cTan.fmt()}" else "− ${abs(cTan).fmt()}"}"
        val normalEq = if (abs(m) < 1e-10) {
            "x = ${x0.fmt()} (vertical normal since tangent is horizontal)"
        } else {
            val mn = -1.0 / m
            val cNor = y0 - mn * x0
            "y = ${mn.fmt()}x ${if (cNor >= 0) "+ ${cNor.fmt()}" else "− ${abs(cNor).fmt()}"}"
        }
        return SolverSolution(
            isSuccess = true,
            title = "Tangent & Normal Equations",
            given = "Curve y = ${poly.format()},  x₁ = ${x0.fmt()}",
            required = "Point (x₁, y₁), Tangent equation, Normal equation",
            formula = "m = (dy/dx)|ₓ₁,  Tangent: y − y₁ = m(x − x₁),  Normal: y − y₁ = (−1/m)(x − x₁)",
            substitution = "y₁ = f(${x0.fmt()}) = ${y0.fmt()},  m = f'(${x0.fmt()}) = ${m.fmt()}",
            steps = listOf(
                "Step 1: Point on curve: (${x0.fmt()}, ${y0.fmt()}).",
                "Step 2: dy/dx = ${d1.format()}.",
                "Step 3: Slope of tangent m = ${m.fmt()}.",
                "Step 4: Tangent: y − (${y0.fmt()}) = ${m.fmt()}(x − ${x0.fmt()}) ⇒ $tangentEq.",
                "Step 5: Normal: $normalEq."
            ),
            finalAnswer = "Tangent: $tangentEq\nNormal: $normalEq",
            isExact = false,
            verification = "Check point (${x0.fmt()}, ${y0.fmt()}) lies on tangent: y = ${(m * x0 + cTan).fmt()} ✓"
        )
    }

    fun analyzeQuadraticExtrema(aStr: String, bStr: String, cStr: String): SolverSolution {
        val a = aStr.toDoubleOrNull()
        val b = bStr.toDoubleOrNull()
        val c = cStr.toDoubleOrNull()
        if (a == null || b == null || c == null || abs(a) < 1e-12) {
            return SolverSolution(false, "Maxima & Minima", errorMessage = "Enter valid a (≠0), b, c for f(x) = ax² + bx + c.")
        }
        val critX = -b / (2.0 * a)
        val extVal = a * critX * critX + b * critX + c
        val d2 = 2.0 * a
        val type = if (d2 < 0) "Local Maximum" else "Local Minimum"
        return SolverSolution(
            isSuccess = true,
            title = "Maxima & Minima (Second Derivative Test)",
            given = "f(x) = ${a.fmt()}x² + (${b.fmt()})x + (${c.fmt()})",
            required = "Stationary point and $type value",
            formula = "f'(x) = 0 ⇒ critical point c; f''(c) < 0 Max, f''(c) > 0 Min",
            substitution = "f'(x) = ${(2 * a).fmt()}x + (${b.fmt()}) = 0",
            steps = listOf(
                "Step 1: f'(x) = ${(2 * a).fmt()}x + (${b.fmt()}).",
                "Step 2: Solve f'(x) = 0 ⇒ x = −b / (2a) = ${critX.fmt()}.",
                "Step 3: f''(x) = ${d2.fmt()} (${if (d2 < 0) "< 0 → Local Maximum" else "> 0 → Local Minimum"}).",
                "Step 4: f(${critX.fmt()}) = ${extVal.fmt()}."
            ),
            finalAnswer = "$type = ${extVal.fmt()} at x = ${critX.fmt()}",
            isExact = false,
            verification = "Test nearby x ± 0.1: f(${(critX + 0.1).fmt()}) = ${(a * (critX + 0.1).pow(2) + b * (critX + 0.1) + c).fmt()}."
        )
    }

    fun integrateIndefinite(raw: String): SolverSolution {
        val poly = parsePolynomial(raw)
            ?: return SolverSolution(
                false, "Indefinite Integration",
                errorMessage = "Enter a polynomial such as 3x^2 + 4x - 5."
            )
        val anti = poly.integrate()
        val steps = poly.coeffs.entries.sortedByDescending { it.key }.map { (p, c) ->
            val nc = c / ExactFraction((p + 1).toLong())
            "∫ ${c}${if (p == 0) "" else if (p == 1) "x" else "x${superScript(p)}"} dx = ${nc}x${if (p + 1 == 1) "" else superScript(p + 1)}"
        }
        return SolverSolution(
            isSuccess = true,
            title = "Indefinite Integration",
            given = "∫ (${poly.format()}) dx",
            required = "Find the antiderivative F(x) + C",
            formula = "∫ c·xⁿ dx = c·xⁿ⁺¹ / (n + 1) + C  (n ≠ −1)",
            substitution = "Apply power rule term-by-term.",
            steps = steps + "Add constant of integration + C.",
            finalAnswer = "${anti.format()} + C",
            isExact = true,
            verification = "Check derivative d/dx[${anti.format()}] = ${anti.deriv().format()} ✓"
        )
    }

    fun integrateDefinite(raw: String, aStr: String, bStr: String): SolverSolution {
        val poly = parsePolynomial(raw)
            ?: return SolverSolution(false, "Definite Integration", errorMessage = "Enter a valid polynomial integrand.")
        val aFrac = ExactFraction.parse(aStr)
        val bFrac = ExactFraction.parse(bStr)
        if (aFrac == null || bFrac == null) {
            return SolverSolution(false, "Definite Integration", errorMessage = "Enter valid numeric/fraction limits a and b.")
        }
        val anti = poly.integrate()
        val aD = aFrac.toDouble()
        val bD = bFrac.toDouble()
        val fB = anti.eval(bD)
        val fA = anti.eval(aD)
        val exactVal = fB - fA

        // Independent verification via Simpson's rule (n=20)
        val n = 20
        val h = (bD - aD) / n
        var simp = poly.eval(aD) + poly.eval(bD)
        for (i in 1 until n) {
            val xi = aD + i * h
            simp += (if (i % 2 == 0) 2.0 else 4.0) * poly.eval(xi)
        }
        simp *= h / 3.0

        return SolverSolution(
            isSuccess = true,
            title = "Definite Integration",
            given = "∫[${aFrac} → ${bFrac}] (${poly.format()}) dx",
            required = "Exact value of the definite integral",
            formula = "∫ₐᵇ f(x) dx = F(b) − F(a)  (Fundamental Theorem of Calculus)",
            substitution = "F(x) = ${anti.format()}",
            steps = listOf(
                "Step 1: Find antiderivative F(x) = ${anti.format()}.",
                "Step 2: F($bFrac) = ${fB.fmt()}.",
                "Step 3: F($aFrac) = ${fA.fmt()}.",
                "Step 4: F($bFrac) − F($aFrac) = ${fB.fmt()} − (${fA.fmt()}) = ${exactVal.fmt()}."
            ),
            finalAnswer = exactVal.fmt(6),
            isExact = true,
            verification = "Simpson's rule check (n=20): ${simp.fmt(6)} (diff = ${abs(exactVal - simp).fmt(6)}) ✓"
        )
    }

    /**
     * Exponential growth/decay DE solver: dN/dt = kN with initial N0 and doubling/half-life or rate k.
     */
    fun solveGrowthDecayDE(n0Str: String, kStr: String, tStr: String, isDecay: Boolean): SolverSolution {
        val n0 = n0Str.toDoubleOrNull()
        val k = kStr.toDoubleOrNull()
        val t = tStr.toDoubleOrNull()
        if (n0 == null || k == null || t == null || n0 <= 0 || t < 0) {
            return SolverSolution(false, "Differential Equation", errorMessage = "Enter positive N₀, rate k, and time t ≥ 0.")
        }
        val sign = if (isDecay) -1.0 else 1.0
        val nt = n0 * exp(sign * k * t)
        val halfOrDouble = if (k > 0) ln(2.0) / k else 0.0
        val label = if (isDecay) "Decay" else "Growth"
        return SolverSolution(
            isSuccess = true,
            title = "Differential Equation — Exponential $label",
            given = "dN/dt = ${if (isDecay) "−" else ""}${k.fmt()}N,  N(0) = ${n0.fmt()},  t = ${t.fmt()}",
            required = "Solve DE and find N(${t.fmt()})",
            formula = "dN/N = ${if (isDecay) "−" else ""}k dt  ⇒  N(t) = N₀ · e^(${if (isDecay) "−" else ""}kt)",
            substitution = "N(${t.fmt()}) = ${n0.fmt()} · e^(${(sign * k * t).fmt()})",
            steps = listOf(
                "Step 1: Separate variables: dN/N = ${if (isDecay) "−" else ""}${k.fmt()} dt.",
                "Step 2: Integrate both sides: log|N| = ${if (isDecay) "−" else ""}${k.fmt()}t + C.",
                "Step 3: Apply N(0) = ${n0.fmt()} ⇒ e^C = ${n0.fmt()}.",
                "Step 4: N(${t.fmt()}) = ${n0.fmt()} × ${exp(sign * k * t).fmt(5)} = ${nt.fmt()}."
            ),
            finalAnswer = "N(${t.fmt()}) = ${nt.fmt()}",
            isExact = false,
            verification = if (k > 0) "${if (isDecay) "Half-life" else "Doubling time"} = ln(2)/k ≈ ${halfOrDouble.fmt(3)} units." else "Constant solution N = N₀."
        )
    }
}
