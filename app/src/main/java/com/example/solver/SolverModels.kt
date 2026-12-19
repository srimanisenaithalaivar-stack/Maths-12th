package com.example.solver

import kotlin.math.abs
import kotlin.math.roundToLong

data class TruthTableData(
    val headers: List<String>,
    val rows: List<List<String>>,
    val classification: String
)

data class Point2D(val x: Double, val y: Double)

data class ConstraintLine(
    val a: Double,
    val b: Double,
    val op: String, // "<=" or ">="
    val c: Double
)

data class LppPlotData(
    val constraints: List<ConstraintLine>,
    val vertices: List<Point2D>,
    val optimalPoint: Point2D,
    val maxCoord: Double
)

data class SolverSolution(
    val isSuccess: Boolean,
    val title: String,
    val given: String = "",
    val required: String = "",
    val formula: String = "",
    val substitution: String = "",
    val steps: List<String> = emptyList(),
    val finalAnswer: String = "",
    val isExact: Boolean = true,
    val verification: String = "",
    val errorMessage: String = "",
    val truthTable: TruthTableData? = null,
    val lppPlot: LppPlotData? = null
)

/**
 * Exact rational arithmetic for matrices, determinants, inverses, and fractions.
 */
data class ExactFraction(val num: Long, val den: Long = 1L) : Comparable<ExactFraction> {
    init {
        require(den != 0L) { "Denominator cannot be zero" }
    }

    val reduced: ExactFraction
        get() {
            if (num == 0L) return ZERO
            val sign = if (den < 0L) -1L else 1L
            val n = num * sign
            val d = abs(den)
            val g = gcd(abs(n), d)
            return ExactFraction(n / g, d / g)
        }

    operator fun plus(other: ExactFraction): ExactFraction {
        val g = gcd(abs(den), abs(other.den))
        val lcmDen = (den / g) * other.den
        val n = num * (other.den / g) + other.num * (den / g)
        return ExactFraction(n, lcmDen).reduced
    }

    operator fun minus(other: ExactFraction): ExactFraction =
        this + ExactFraction(-other.num, other.den)

    operator fun times(other: ExactFraction): ExactFraction =
        ExactFraction(num * other.num, den * other.den).reduced

    operator fun div(other: ExactFraction): ExactFraction {
        require(other.num != 0L) { "Division by zero" }
        return ExactFraction(num * other.den, den * other.num).reduced
    }

    operator fun unaryMinus(): ExactFraction = ExactFraction(-num, den).reduced

    fun toDouble(): Double = num.toDouble() / den.toDouble()

    override fun compareTo(other: ExactFraction): Int =
        this.toDouble().compareTo(other.toDouble())

    override fun toString(): String {
        val r = reduced
        return if (r.den == 1L) "${r.num}" else "${r.num}/${r.den}"
    }

    companion object {
        val ZERO = ExactFraction(0, 1)
        val ONE = ExactFraction(1, 1)

        fun gcd(a: Long, b: Long): Long {
            var x = abs(a)
            var y = abs(b)
            while (y != 0L) {
                val t = x % y
                x = y
                y = t
            }
            return if (x == 0L) 1L else x
        }

        fun parse(raw: String): ExactFraction? {
            val s = raw.trim().replace("−", "-").replace(" ", "")
            if (s.isEmpty()) return null
            if ('/' in s) {
                val parts = s.split("/")
                if (parts.size != 2) return null
                val n = parts[0].toLongOrNull() ?: return null
                val d = parts[1].toLongOrNull() ?: return null
                if (d == 0L) return null
                return ExactFraction(n, d).reduced
            }
            if ('.' in s) {
                val dVal = s.toDoubleOrNull() ?: return null
                val scale = 10000L
                return ExactFraction((dVal * scale).roundToLong(), scale).reduced
            }
            return s.toLongOrNull()?.let { ExactFraction(it, 1L) }
        }
    }
}

fun Double.fmt(decimals: Int = 4): String {
    if (this.isNaN() || this.isInfinite()) return "Undefined"
    val cleaned = if (abs(this) < 1e-10) 0.0 else this
    val rounded = String.format("%.${decimals}f", cleaned)
    return rounded.trimEnd('0').trimEnd('.').ifEmpty { "0" }
}

fun parseDoubleList(raw: String): List<Double>? {
    val tokens = raw.replace("−", "-").split(",", " ", ";", "\n").filter { it.isNotBlank() }
    if (tokens.isEmpty()) return null
    val out = mutableListOf<Double>()
    for (t in tokens) {
        val v = t.toDoubleOrNull() ?: return null
        out.add(v)
    }
    return out
}
