package com.example

import com.example.solver.CalculusSolver
import com.example.solver.ExactFraction
import com.example.solver.LogicSolver
import com.example.solver.MatrixSolver
import com.example.solver.OptimizationSolver
import com.example.solver.StatsAndCommerceSolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SolverUnitTest {

    @Test
    fun exactFraction_arithmeticAndReduction() {
        val a = ExactFraction.parse("1/2")!!
        val b = ExactFraction.parse("1/3")!!
        assertEquals("5/6", (a + b).toString())
        assertEquals("1/6", (a - b).toString())
        assertEquals("1/6", (a * b).toString())
        assertEquals("3/2", (a / b).toString())
        assertEquals("-2/3", ExactFraction(-4, 6).reduced.toString())
    }

    @Test
    fun logicSolver_tautologyAndContradiction() {
        val taut = LogicSolver.generateTruthTable("(p -> q) <-> (~p | q)")
        assertTrue(taut.isSuccess)
        assertTrue(taut.finalAnswer.contains("Tautology"))
        assertEquals(4, taut.truthTable?.rows?.size)

        val contra = LogicSolver.generateTruthTable("p & ~p")
        assertTrue(contra.isSuccess)
        assertTrue(contra.finalAnswer.contains("Contradiction"))

        val equiv = LogicSolver.checkEquivalence("~(p -> q)", "p & ~q")
        assertTrue(equiv.isSuccess)
        assertTrue(equiv.finalAnswer.contains("Logically Equivalent"))
    }

    @Test
    fun matrixSolver_determinantInverseAndLinearSystem() {
        val m = MatrixSolver.parseMatrix2x2(listOf("2", "1", "5", "3"))!!
        val inv = MatrixSolver.determinantAndInverse2x2(m)
        assertTrue(inv.isSuccess)
        assertTrue(inv.finalAnswer.contains("|A| = 1"))
        assertTrue(inv.verification.contains("= I"))

        val sys = MatrixSolver.solveLinearSystem2x2(
            ExactFraction(2), ExactFraction(1), ExactFraction(5),
            ExactFraction(1), ExactFraction(3), ExactFraction(5)
        )
        assertTrue(sys.isSuccess)
        assertTrue(sys.finalAnswer.contains("x = 2"))
        assertTrue(sys.finalAnswer.contains("y = 1"))

        val singular = MatrixSolver.parseMatrix2x2(listOf("2", "4", "1", "2"))!!
        val singRes = MatrixSolver.determinantAndInverse2x2(singular)
        assertTrue(singRes.finalAnswer.contains("does NOT exist"))
    }

    @Test
    fun matrixSolver_3x3Inverse() {
        val m3 = MatrixSolver.parseMatrix3x3(listOf("1", "2", "3", "0", "1", "4", "5", "6", "0"))!!
        val res = MatrixSolver.determinantAndInverse3x3(m3)
        assertTrue(res.isSuccess)
        assertTrue(res.finalAnswer.contains("|A| = 1"))
        assertTrue(res.verification.contains("[1, 1, 1]"))
    }

    @Test
    fun calculusSolver_diffIntegrateAndDefinite() {
        val diff = CalculusSolver.differentiatePolynomial("3x^3 - 5x^2 + 7x - 2", "1")
        assertTrue(diff.isSuccess)
        assertTrue(diff.finalAnswer.contains("9x² − 10x + 7"))
        assertTrue(diff.finalAnswer.contains("dy/dx = 6"))

        val integ = CalculusSolver.integrateIndefinite("3x^2 + 4x")
        assertTrue(integ.isSuccess)
        assertTrue(integ.finalAnswer.contains("x³ + 2x² + C"))

        val def = CalculusSolver.integrateDefinite("3x^2 + 1", "0", "2")
        assertTrue(def.isSuccess)
        assertEquals("10", def.finalAnswer)

        val extrema = CalculusSolver.analyzeQuadraticExtrema("-1", "6", "2")
        assertTrue(extrema.isSuccess)
        assertTrue(extrema.finalAnswer.contains("Local Maximum = 11"))
    }

    @Test
    fun statsAndCommerceSolver_allModulesVerified() {
        // Bill Discounting: SD=5200, r=8%, 6 months -> PW=5000, TD=200, BD=208, BG=8
        val bill = StatsAndCommerceSolver.billDiscounting("5200", "8", "6")
        assertTrue(bill.isSuccess)
        assertTrue(bill.finalAnswer.contains("PW = ₹5000"))
        assertTrue(bill.finalAnswer.contains("TD = ₹200"))
        assertTrue(bill.finalAnswer.contains("BD = ₹208"))
        assertTrue(bill.finalAnswer.contains("BG = ₹8"))

        // Ordinary Annuity: C=1000, r=10%, n=2 -> A=2100
        val ann = StatsAndCommerceSolver.annuityCalculator("1000", "10", "2", false)
        assertTrue(ann.isSuccess)
        assertTrue(ann.finalAnswer.contains("₹2100"))

        // Discrete Probability: E(X)=1.1, Var(X)=0.49
        val disc = StatsAndCommerceSolver.discreteProbability("0, 1, 2", "0.2, 0.5, 0.3")
        assertTrue(disc.isSuccess)
        assertTrue(disc.finalAnswer.contains("E(X) = 1.1"))
        assertTrue(disc.finalAnswer.contains("Var(X) = 0.49"))

        // Invalid PMF rejected
        val badPmf = StatsAndCommerceSolver.discreteProbability("0, 1", "0.4, 0.4")
        assertFalse(badPmf.isSuccess)

        // Binomial: n=10, p=0.4 -> Mean=4, Var=2.4
        val bin = StatsAndCommerceSolver.binomialDistribution("10", "0.4", "4")
        assertTrue(bin.isSuccess)
        assertTrue(bin.finalAnswer.contains("Mean = 4"))
        assertTrue(bin.finalAnswer.contains("Var = 2.4"))

        // Linear Regression
        val reg = StatsAndCommerceSolver.linearRegression("1, 2, 3, 4", "2, 4, 6, 8", "5")
        assertTrue(reg.isSuccess)
        assertTrue(reg.finalAnswer.contains("b_yx = 2"))
        assertTrue(reg.finalAnswer.contains("r = 1"))
        assertTrue(reg.finalAnswer.contains("10"))

        // Index Numbers: equal p0=p1 -> all 100
        val idx = StatsAndCommerceSolver.indexNumbers("10, 20", "10, 20", "5, 3", "6, 4")
        assertTrue(idx.isSuccess)
        assertTrue(idx.finalAnswer.contains("F = 100"))

        // Moving average 3-yr
        val ma = StatsAndCommerceSolver.timeSeriesMovingAverage("10, 20, 30, 40", 3)
        assertTrue(ma.isSuccess)
        assertTrue(ma.finalAnswer.contains("20, 30"))
    }

    @Test
    fun optimizationSolver_lppAssignmentAndSequencing() {
        val lpp = OptimizationSolver.solveLpp2Var(
            3.0, 2.0, true,
            1.0, 1.0, "<=", 5.0,
            2.0, 1.0, "<=", 8.0
        )
        assertTrue(lpp.isSuccess)
        assertNotNull(lpp.lppPlot)
        // Corner points: (0,0)->0, (4,0)->12, (3,2)->13, (0,5)->10 => Max Z = 13 at (3, 2)
        assertTrue(lpp.finalAnswer.contains("Max Z = 13"))

        val assign = OptimizationSolver.solveAssignment(
            arrayOf(
                doubleArrayOf(9.0, 2.0, 7.0),
                doubleArrayOf(6.0, 4.0, 3.0),
                doubleArrayOf(5.0, 8.0, 1.0)
            ),
            isMaximize = false
        )
        assertTrue(assign.isSuccess)
        // Optimal: R1->B(2), R2->A(6), R3->C(1) => Total = 9
        assertTrue(assign.finalAnswer.contains("Optimal Total = 9"))

        val seq = OptimizationSolver.solveSequencing2Machines("5, 1, 9, 3, 10", "2, 6, 7, 8, 4")
        assertTrue(seq.isSuccess)
        assertTrue(seq.finalAnswer.contains("Sequence:"))
        assertTrue(seq.verification.contains("Idle(M2)"))
    }
}
