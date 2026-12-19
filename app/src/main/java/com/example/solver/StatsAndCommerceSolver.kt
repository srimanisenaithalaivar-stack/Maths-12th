package com.example.solver

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Offline solver for Maharashtra HSC Commerce Part II:
 * Linear Regression, Time Series, Index Numbers, Commercial Maths (CBD & Annuity),
 * and Probability Distributions (Discrete RV, Binomial, Poisson).
 */
object StatsAndCommerceSolver {

    fun linearRegression(xRaw: String, yRaw: String, predictX: String = ""): SolverSolution {
        val xs = parseDoubleList(xRaw)
        val ys = parseDoubleList(yRaw)
        if (xs == null || ys == null || xs.size != ys.size || xs.size < 2) {
            return SolverSolution(false, "Linear Regression", errorMessage = "Enter equal lists of at least 2 numeric X and Y values.")
        }
        val n = xs.size
        val sumX = xs.sum()
        val sumY = ys.sum()
        val sumXY = xs.indices.sumOf { xs[it] * ys[it] }
        val sumX2 = xs.sumOf { it * it }
        val sumY2 = ys.sumOf { it * it }
        val meanX = sumX / n
        val meanY = sumY / n
        val num = n * sumXY - sumX * sumY
        val denX = n * sumX2 - sumX * sumX
        val denY = n * sumY2 - sumY * sumY
        if (abs(denX) < 1e-12 || abs(denY) < 1e-12) {
            return SolverSolution(false, "Linear Regression", errorMessage = "Variance of X or Y is zero; regression line is undefined.")
        }
        val byx = num / denX
        val bxy = num / denY
        val rSign = if (byx >= 0) 1.0 else -1.0
        val r = (rSign * sqrt((byx * bxy).coerceIn(0.0, 1.0)))
        val interceptY = meanY - byx * meanX
        val interceptX = meanX - bxy * meanY
        val lineY = "Y = ${byx.fmt()}X ${if (interceptY >= 0) "+ ${interceptY.fmt()}" else "− ${abs(interceptY).fmt()}"}"
        val lineX = "X = ${bxy.fmt()}Y ${if (interceptX >= 0) "+ ${interceptX.fmt()}" else "− ${abs(interceptX).fmt()}"}"
        val px = predictX.trim().toDoubleOrNull()
        val predStr = if (px != null) "\nPredicted Y at X = ${px.fmt()}: ${(interceptY + byx * px).fmt()}" else ""

        return SolverSolution(
            isSuccess = true,
            title = "Linear Regression Analysis",
            given = "n = $n,  X = [${xs.joinToString { it.fmt(2) }}],  Y = [${ys.joinToString { it.fmt(2) }}]",
            required = "b_yx, b_xy, r, regression lines${if (px != null) ", and estimated Y" else ""}",
            formula = "b_yx = [nΣxy − ΣxΣy] / [nΣx² − (Σx)²],  r = ±√(b_yx · b_xy)",
            substitution = "Σx=${sumX.fmt(2)}, Σy=${sumY.fmt(2)}, Σxy=${sumXY.fmt(2)}, Σx²=${sumX2.fmt(2)}, Σy²=${sumY2.fmt(2)}",
            steps = listOf(
                "Step 1: Means: x̄ = ${meanX.fmt()}, ȳ = ${meanY.fmt()}.",
                "Step 2: b_yx = ${num.fmt()} / ${denX.fmt()} = ${byx.fmt()}.",
                "Step 3: b_xy = ${num.fmt()} / ${denY.fmt()} = ${bxy.fmt()}.",
                "Step 4: Correlation r = ${r.fmt()} (check r² = b_yx·b_xy = ${(byx * bxy).fmt()}).",
                "Step 5: Y on X: $lineY",
                "Step 6: X on Y: $lineX"
            ),
            finalAnswer = "b_yx = ${byx.fmt()},  b_xy = ${bxy.fmt()},  r = ${r.fmt()}\n$lineY$predStr",
            isExact = false,
            verification = "Both lines pass through (${meanX.fmt()}, ${meanY.fmt()}) and 0 ≤ r² ≤ 1 ✓"
        )
    }

    fun timeSeriesMovingAverage(valuesRaw: String, period: Int): SolverSolution {
        val vals = parseDoubleList(valuesRaw)
        if (vals == null || vals.size < period || period !in 3..5) {
            return SolverSolution(false, "Moving Averages", errorMessage = "Enter at least $period numeric values (period 3, 4, or 5).")
        }
        val steps = mutableListOf<String>()
        val resultList = mutableListOf<String>()
        if (period % 2 == 1) {
            val half = period / 2
            for (i in 0..vals.size - period) {
                val slice = vals.subList(i, i + period)
                val sum = slice.sum()
                val avg = sum / period
                steps.add("Index ${i + half + 1}: (${slice.joinToString("+") { it.fmt(2) }}) / $period = ${avg.fmt()}")
                resultList.add(avg.fmt(2))
            }
        } else {
            // 4-yearly centered moving average
            val rawMAs = mutableListOf<Double>()
            for (i in 0..vals.size - period) {
                val slice = vals.subList(i, i + period)
                rawMAs.add(slice.sum() / period)
            }
            for (i in 0 until rawMAs.size - 1) {
                val centered = (rawMAs[i] + rawMAs[i + 1]) / 2.0
                steps.add("Centered #${i + 1}: (${rawMAs[i].fmt(2)} + ${rawMAs[i + 1].fmt(2)}) / 2 = ${centered.fmt()}")
                resultList.add(centered.fmt(2))
            }
        }
        return SolverSolution(
            isSuccess = true,
            title = "$period-Period Moving Average${if (period % 2 == 0) " (Centered)" else ""}",
            given = "Series (n=${vals.size}): ${vals.joinToString(", ") { it.fmt(2) }}",
            required = "$period-period trend values",
            formula = if (period % 2 == 1) "MA = Sum of $period consecutive terms / $period" else "4-yr MA centered by averaging adjacent pairs",
            substitution = "Sliding window of size $period across ${vals.size} observations.",
            steps = steps,
            finalAnswer = "Trend values: ${resultList.joinToString(", ")}",
            isExact = false,
            verification = "Generated ${resultList.size} smoothed trend values."
        )
    }

    fun indexNumbers(p0Raw: String, p1Raw: String, q0Raw: String, q1Raw: String): SolverSolution {
        val p0 = parseDoubleList(p0Raw)
        val p1 = parseDoubleList(p1Raw)
        val q0 = parseDoubleList(q0Raw)
        val q1 = parseDoubleList(q1Raw)
        if (p0 == null || p1 == null || q0 == null || q1 == null ||
            p0.size != p1.size || p0.size != q0.size || p0.size != q1.size
        ) {
            return SolverSolution(false, "Index Numbers", errorMessage = "Provide equal-length lists for p₀, p₁, q₀, and q₁.")
        }
        val sp0q0 = p0.indices.sumOf { p0[it] * q0[it] }
        val sp1q0 = p0.indices.sumOf { p1[it] * q0[it] }
        val sp0q1 = p0.indices.sumOf { p0[it] * q1[it] }
        val sp1q1 = p0.indices.sumOf { p1[it] * q1[it] }
        if (sp0q0 <= 0 || sp0q1 <= 0) {
            return SolverSolution(false, "Index Numbers", errorMessage = "Σp₀q₀ and Σp₀q₁ must be positive.")
        }
        val L = (sp1q0 / sp0q0) * 100.0
        val P = (sp1q1 / sp0q1) * 100.0
        val DB = (L + P) / 2.0
        val F = sqrt(L * P)
        val ME = ((sp1q0 + sp1q1) / (sp0q0 + sp0q1)) * 100.0
        val simpleAgg = (p1.sum() / p0.sum()) * 100.0

        return SolverSolution(
            isSuccess = true,
            title = "Complete Price Index Table",
            given = "n = ${p0.size} commodities\nΣp₀q₀=${sp0q0.fmt(2)}, Σp₁q₀=${sp1q0.fmt(2)}, Σp₀q₁=${sp0q1.fmt(2)}, Σp₁q₁=${sp1q1.fmt(2)}",
            required = "Simple Aggregate, Laspeyres, Paasche, Dorbish-Bowley, Fisher & Marshall-Edgeworth indices",
            formula = "L=(Σp₁q₀/Σp₀q₀)×100, P=(Σp₁q₁/Σp₀q₁)×100, F=√(L·P), DB=(L+P)/2",
            substitution = "L=(${sp1q0.fmt(2)}/${sp0q0.fmt(2)})×100, P=(${sp1q1.fmt(2)}/${sp0q1.fmt(2)})×100",
            steps = listOf(
                "Simple Aggregate Index = ${simpleAgg.fmt(2)}",
                "Laspeyres P₀₁(L) = ${L.fmt(2)}",
                "Paasche P₀₁(P) = ${P.fmt(2)}",
                "Dorbish-Bowley P₀₁(DB) = (${L.fmt(2)} + ${P.fmt(2)}) / 2 = ${DB.fmt(2)}",
                "Fisher's Ideal P₀₁(F) = √(${L.fmt(2)} × ${P.fmt(2)}) = ${F.fmt(2)}",
                "Marshall-Edgeworth P₀₁(ME) = ${ME.fmt(2)}"
            ),
            finalAnswer = "L = ${L.fmt(2)} | P = ${P.fmt(2)} | F = ${F.fmt(2)}\nDB = ${DB.fmt(2)} | ME = ${ME.fmt(2)}",
            isExact = false,
            verification = "AM ≥ GM check: DB (${DB.fmt(2)}) ≥ Fisher (${F.fmt(2)}) ✓"
        )
    }

    fun billDiscounting(sdStr: String, rateStr: String, monthsStr: String): SolverSolution {
        val sd = sdStr.toDoubleOrNull()
        val r = rateStr.toDoubleOrNull()
        val months = monthsStr.toDoubleOrNull()
        if (sd == null || r == null || months == null || sd <= 0 || r <= 0 || months <= 0) {
            return SolverSolution(false, "Bill Discounting", errorMessage = "Enter positive Sum Due, Rate %, and unexpired months.")
        }
        val n = months / 12.0
        val pw = sd / (1.0 + (n * r) / 100.0)
        val td = sd - pw
        val bd = (sd * n * r) / 100.0
        val bg = bd - td
        val cv = sd - bd
        val bgCheck = (td * n * r) / 100.0

        return SolverSolution(
            isSuccess = true,
            title = "Bill Discounting (PW, TD, BD, BG, CV)",
            given = "SD = ₹${sd.fmt(2)},  r = ${r.fmt(2)}% p.a.,  n = ${months.fmt(1)}/12 = ${n.fmt(4)} yr",
            required = "Present Worth, True Discount, Banker's Discount, Banker's Gain, Cash Value",
            formula = "SD = PW(1 + nr/100),  TD = SD − PW,  BD = SD·n·r/100,  BG = BD − TD,  CV = SD − BD",
            substitution = "PW = ${sd.fmt(2)} / (1 + ${(n * r / 100.0).fmt(4)})",
            steps = listOf(
                "Step 1: Present Worth (PW) = ₹${pw.fmt(2)}.",
                "Step 2: True Discount (TD) = SD − PW = ₹${td.fmt(2)}.",
                "Step 3: Banker's Discount (BD) = ₹${bd.fmt(2)}.",
                "Step 4: Banker's Gain (BG) = BD − TD = ₹${bg.fmt(2)}.",
                "Step 5: Cash Value (CV) = SD − BD = ₹${cv.fmt(2)}."
            ),
            finalAnswer = "PW = ₹${pw.fmt(2)} | TD = ₹${td.fmt(2)}\nBD = ₹${bd.fmt(2)} | BG = ₹${bg.fmt(2)} | CV = ₹${cv.fmt(2)}",
            isExact = false,
            verification = "Check BG = (TD·n·r)/100 = ₹${bgCheck.fmt(2)} ✓"
        )
    }

    fun annuityCalculator(cStr: String, rateStr: String, nStr: String, isDue: Boolean): SolverSolution {
        val c = cStr.toDoubleOrNull()
        val r = rateStr.toDoubleOrNull()
        val n = nStr.toIntOrNull()
        if (c == null || r == null || n == null || c <= 0 || r <= 0 || n <= 0) {
            return SolverSolution(false, "Annuity Calculator", errorMessage = "Enter positive installment C, rate %, and periods n.")
        }
        val i = r / 100.0
        val factor = (1.0 + i).pow(n)
        val aOrd = (c / i) * (factor - 1.0)
        val pOrd = (c / i) * (1.0 - 1.0 / factor)
        val mult = if (isDue) (1.0 + i) else 1.0
        val A = aOrd * mult
        val P = pOrd * mult
        val kind = if (isDue) "Annuity Due" else "Annuity Immediate (Ordinary)"
        return SolverSolution(
            isSuccess = true,
            title = kind,
            given = "C = ₹${c.fmt(2)},  i = ${r.fmt(2)}/100 = ${i.fmt(4)},  n = $n periods",
            required = "Accumulated Value (A) and Present Value (P)",
            formula = if (isDue) "A' = (C/i)(1+i)[(1+i)ⁿ−1],  P' = (C/i)(1+i)[1−(1+i)⁻ⁿ]" else "A = (C/i)[(1+i)ⁿ−1],  P = (C/i)[1−(1+i)⁻ⁿ]",
            substitution = "(1 + i)ⁿ = (1 + ${i.fmt(4)})^$n = ${factor.fmt(5)}",
            steps = listOf(
                "Step 1: Compute growth factor (1+i)ⁿ = ${factor.fmt(5)}.",
                "Step 2: Accumulated Value (A) = ₹${A.fmt(2)}.",
                "Step 3: Present Value (P) = ₹${P.fmt(2)}."
            ),
            finalAnswer = "Accumulated Value A = ₹${A.fmt(2)}\nPresent Value P = ₹${P.fmt(2)}",
            isExact = false,
            verification = "Relation check: A / P = (1+i)ⁿ ⇒ ${(A / P).fmt(4)} = ${factor.fmt(4)} ✓"
        )
    }

    fun discreteProbability(xRaw: String, pRaw: String): SolverSolution {
        val xs = parseDoubleList(xRaw)
        val ps = parseDoubleList(pRaw)
        if (xs == null || ps == null || xs.size != ps.size || xs.isEmpty()) {
            return SolverSolution(false, "Discrete Distribution", errorMessage = "Enter equal lists of X values and probabilities P(X).")
        }
        val sumP = ps.sum()
        if (ps.any { it < 0 } || abs(sumP - 1.0) > 1e-3) {
            return SolverSolution(false, "Discrete Distribution", errorMessage = "Invalid PMF: all pᵢ must be ≥ 0 and Σpᵢ must equal 1 (got ${sumP.fmt()}).")
        }
        val ex = xs.indices.sumOf { xs[it] * ps[it] }
        val ex2 = xs.indices.sumOf { xs[it] * xs[it] * ps[it] }
        val variance = (ex2 - ex * ex).coerceAtLeast(0.0)
        val sd = sqrt(variance)
        return SolverSolution(
            isSuccess = true,
            title = "Discrete Probability Distribution",
            given = "X = [${xs.joinToString { it.fmt(2) }}],  P(X) = [${ps.joinToString { it.fmt(3) }}]",
            required = "E(X), Var(X), and SD(X)",
            formula = "E(X) = Σxᵢpᵢ,  Var(X) = Σxᵢ²pᵢ − [E(X)]²,  SD = √Var(X)",
            substitution = "Σpᵢ = ${sumP.fmt(4)} ✓",
            steps = listOf(
                "Step 1: E(X) = Σxᵢpᵢ = ${ex.fmt(4)}.",
                "Step 2: E(X²) = Σxᵢ²pᵢ = ${ex2.fmt(4)}.",
                "Step 3: Var(X) = ${ex2.fmt(4)} − (${ex.fmt(4)})² = ${variance.fmt(4)}.",
                "Step 4: SD(X) = √${variance.fmt(4)} = ${sd.fmt(4)}."
            ),
            finalAnswer = "E(X) = ${ex.fmt(4)}\nVar(X) = ${variance.fmt(4)}  |  SD(X) = ${sd.fmt(4)}",
            isExact = false,
            verification = "PMF sum check Σpᵢ = ${sumP.fmt(4)} ≈ 1.0000 ✓"
        )
    }

    private fun comb(n: Int, k: Int): Double {
        if (k < 0 || k > n) return 0.0
        var res = 1.0
        val kk = minOf(k, n - k)
        for (i in 1..kk) {
            res = res * (n - kk + i) / i
        }
        return res
    }

    private fun fact(n: Int): Double {
        var r = 1.0
        for (i in 2..n) r *= i
        return r
    }

    fun binomialDistribution(nStr: String, pStr: String, xStr: String): SolverSolution {
        val n = nStr.toIntOrNull()
        val p = pStr.toDoubleOrNull()
        val x = xStr.toIntOrNull()
        if (n == null || p == null || x == null || n < 1 || n > 30 || p < 0 || p > 1 || x < 0 || x > n) {
            return SolverSolution(false, "Binomial Distribution", errorMessage = "Ensure 1 ≤ n ≤ 30, 0 ≤ p ≤ 1, and 0 ≤ x ≤ n.")
        }
        val q = 1.0 - p
        val c = comb(n, x)
        val px = c * p.pow(x) * q.pow(n - x)
        val pLe = (0..x).sumOf { comb(n, it) * p.pow(it) * q.pow(n - it) }
        val mean = n * p
        val variance = n * p * q
        return SolverSolution(
            isSuccess = true,
            title = "Binomial Distribution B($n, ${p.fmt(3)})",
            given = "n = $n,  p = ${p.fmt(3)},  q = ${q.fmt(3)},  x = $x",
            required = "P(X = $x), P(X ≤ $x), Mean, Variance",
            formula = "P(X = x) = ⁿCₓ · pˣ · qⁿ⁻ˣ,  Mean = np,  Var = npq",
            substitution = "$n C $x × (${p.fmt(3)})^$x × (${q.fmt(3)})^${n - x}",
            steps = listOf(
                "Step 1: ${n}C${x} = ${c.fmt(0)}.",
                "Step 2: P(X = $x) = ${c.fmt(0)} × ${p.pow(x).fmt(5)} × ${q.pow(n - x).fmt(5)} = ${px.fmt(5)}.",
                "Step 3: P(X ≤ $x) = ${pLe.fmt(5)}.",
                "Step 4: Mean = np = ${mean.fmt(4)},  Variance = npq = ${variance.fmt(4)}."
            ),
            finalAnswer = "P(X = $x) = ${px.fmt(5)}\nP(X ≤ $x) = ${pLe.fmt(5)}\nMean = ${mean.fmt(3)} | Var = ${variance.fmt(3)}",
            isExact = false,
            verification = "Mean ≥ Variance check: ${mean.fmt(3)} ≥ ${variance.fmt(3)} ✓"
        )
    }

    fun poissonDistribution(mStr: String, xStr: String): SolverSolution {
        val m = mStr.toDoubleOrNull()
        val x = xStr.toIntOrNull()
        if (m == null || x == null || m <= 0 || x < 0 || x > 25) {
            return SolverSolution(false, "Poisson Distribution", errorMessage = "Enter m > 0 and integer 0 ≤ x ≤ 25.")
        }
        val eNegM = exp(-m)
        val px = (eNegM * m.pow(x)) / fact(x)
        val pLe = (0..x).sumOf { (eNegM * m.pow(it)) / fact(it) }
        return SolverSolution(
            isSuccess = true,
            title = "Poisson Distribution P(m = ${m.fmt(3)})",
            given = "m = ${m.fmt(3)},  x = $x",
            required = "P(X = $x), P(X ≤ $x), Mean, Variance",
            formula = "P(X = x) = (e⁻ᵐ · mˣ) / x!,   Mean = Var = m",
            substitution = "(e⁻${m.fmt(3)} × ${m.fmt(3)}^$x) / $x!",
            steps = listOf(
                "Step 1: e^(−${m.fmt(3)}) = ${eNegM.fmt(5)}.",
                "Step 2: ${m.fmt(3)}^$x = ${m.pow(x).fmt(5)},  $x! = ${fact(x).fmt(0)}.",
                "Step 3: P(X = $x) = ${px.fmt(5)}.",
                "Step 4: P(X ≤ $x) = ${pLe.fmt(5)}."
            ),
            finalAnswer = "P(X = $x) = ${px.fmt(5)}\nP(X ≤ $x) = ${pLe.fmt(5)}\nMean = Var = ${m.fmt(3)}",
            isExact = false,
            verification = "Cumulative probability P(X ≤ $x) ∈ [0, 1] ✓"
        )
    }
}
