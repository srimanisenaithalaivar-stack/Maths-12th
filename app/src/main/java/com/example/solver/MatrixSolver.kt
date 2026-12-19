package com.example.solver

/**
 * Exact rational arithmetic Matrix Solver for 2x2 and 3x3 matrices.
 */
object MatrixSolver {

    private fun formatMatrix(m: Array<Array<ExactFraction>>): String =
        m.joinToString("\n") { row ->
            "[ " + row.joinToString("   ") { it.toString().padStart(5) } + " ]"
        }

    fun parseMatrix2x2(entries: List<String>): Array<Array<ExactFraction>>? {
        if (entries.size != 4) return null
        val f = entries.map { ExactFraction.parse(it) ?: return null }
        return arrayOf(arrayOf(f[0], f[1]), arrayOf(f[2], f[3]))
    }

    fun parseMatrix3x3(entries: List<String>): Array<Array<ExactFraction>>? {
        if (entries.size != 9) return null
        val f = entries.map { ExactFraction.parse(it) ?: return null }
        return arrayOf(
            arrayOf(f[0], f[1], f[2]),
            arrayOf(f[3], f[4], f[5]),
            arrayOf(f[6], f[7], f[8])
        )
    }

    fun addSub2x2(a: Array<Array<ExactFraction>>, b: Array<Array<ExactFraction>>, isAdd: Boolean): SolverSolution {
        val op = if (isAdd) "+" else "−"
        val res = Array(2) { r ->
            Array(2) { c -> if (isAdd) a[r][c] + b[r][c] else a[r][c] - b[r][c] }
        }
        return SolverSolution(
            isSuccess = true,
            title = if (isAdd) "Matrix Addition (2×2)" else "Matrix Subtraction (2×2)",
            given = "A =\n${formatMatrix(a)}\nB =\n${formatMatrix(b)}",
            required = "Compute A $op B",
            formula = "(A $op B)ᵢⱼ = aᵢⱼ $op bᵢⱼ",
            substitution = "Element-wise ${if (isAdd) "addition" else "subtraction"} of matching positions.",
            steps = listOf(
                "c₁₁ = ${a[0][0]} $op (${b[0][0]}) = ${res[0][0]}",
                "c₁₂ = ${a[0][1]} $op (${b[0][1]}) = ${res[0][1]}",
                "c₂₁ = ${a[1][0]} $op (${b[1][0]}) = ${res[1][0]}",
                "c₂₂ = ${a[1][1]} $op (${b[1][1]}) = ${res[1][1]}"
            ),
            finalAnswer = formatMatrix(res),
            isExact = true,
            verification = "Both matrices are 2×2; exact rational arithmetic used."
        )
    }

    fun multiply2x2(a: Array<Array<ExactFraction>>, b: Array<Array<ExactFraction>>): SolverSolution {
        val res = Array(2) { r ->
            Array(2) { c ->
                a[r][0] * b[0][c] + a[r][1] * b[1][c]
            }
        }
        return SolverSolution(
            isSuccess = true,
            title = "Matrix Multiplication (2×2)",
            given = "A =\n${formatMatrix(a)}\nB =\n${formatMatrix(b)}",
            required = "Compute AB",
            formula = "(AB)ᵢⱼ = Σ aᵢₖ · bₖⱼ",
            substitution = "Dot product of Row i of A with Column j of B.",
            steps = listOf(
                "c₁₁ = (${a[0][0]})(${b[0][0]}) + (${a[0][1]})(${b[1][0]}) = ${res[0][0]}",
                "c₁₂ = (${a[0][0]})(${b[0][1]}) + (${a[0][1]})(${b[1][1]}) = ${res[0][1]}",
                "c₂₁ = (${a[1][0]})(${b[0][0]}) + (${a[1][1]})(${b[1][0]}) = ${res[1][0]}",
                "c₂₂ = (${a[1][0]})(${b[0][1]}) + (${a[1][1]})(${b[1][1]}) = ${res[1][1]}"
            ),
            finalAnswer = formatMatrix(res),
            isExact = true,
            verification = "Order check: (2×2)·(2×2) → (2×2). Exact fractions preserved."
        )
    }

    fun determinantAndInverse2x2(a: Array<Array<ExactFraction>>): SolverSolution {
        val det = a[0][0] * a[1][1] - a[0][1] * a[1][0]
        if (det == ExactFraction.ZERO) {
            return SolverSolution(
                isSuccess = true,
                title = "Determinant & Inverse (2×2)",
                given = "A =\n${formatMatrix(a)}",
                required = "Find |A| and A⁻¹",
                formula = "|A| = ad − bc,  A⁻¹ = (1/|A|)·[[d,−b],[−c,a]]",
                substitution = "|A| = (${a[0][0]})(${a[1][1]}) − (${a[0][1]})(${a[1][0]})",
                steps = listOf(
                    "Compute |A| = ${a[0][0] * a[1][1]} − (${a[0][1] * a[1][0]}) = 0.",
                    "Since |A| = 0, matrix A is SINGULAR."
                ),
                finalAnswer = "|A| = 0; A⁻¹ does NOT exist (Singular Matrix)",
                isExact = true,
                verification = "Singular matrices have zero determinant and cannot be inverted."
            )
        }
        val adj = arrayOf(
            arrayOf(a[1][1], -a[0][1]),
            arrayOf(-a[1][0], a[0][0])
        )
        val inv = Array(2) { r -> Array(2) { c -> adj[r][c] / det } }
        val p00 = a[0][0] * inv[0][0] + a[0][1] * inv[1][0]
        val p11 = a[1][0] * inv[0][1] + a[1][1] * inv[1][1]
        val p01 = a[0][0] * inv[0][1] + a[0][1] * inv[1][1]
        val p10 = a[1][0] * inv[0][0] + a[1][1] * inv[1][0]

        return SolverSolution(
            isSuccess = true,
            title = "Determinant & Inverse (2×2)",
            given = "A =\n${formatMatrix(a)}",
            required = "Find |A|, adj(A), and A⁻¹",
            formula = "|A| = ad − bc,   A⁻¹ = (1/|A|)·adj(A)",
            substitution = "|A| = (${a[0][0]})(${a[1][1]}) − (${a[0][1]})(${a[1][0]}) = $det",
            steps = listOf(
                "Step 1: Determinant |A| = $det (≠ 0, so A⁻¹ exists).",
                "Step 2: Adjoint adj(A) (swap main diagonal, negate off-diagonal):\n${formatMatrix(adj)}",
                "Step 3: Divide every entry of adj(A) by |A| = $det."
            ),
            finalAnswer = "|A| = $det\nA⁻¹ =\n${formatMatrix(inv)}",
            isExact = true,
            verification = "Check A · A⁻¹ = [[$p00, $p01], [$p10, $p11]] = I ✓"
        )
    }

    fun determinantAndInverse3x3(a: Array<Array<ExactFraction>>): SolverSolution {
        fun minor(rSkip: Int, cSkip: Int): ExactFraction {
            val vals = mutableListOf<ExactFraction>()
            for (r in 0..2) {
                if (r == rSkip) continue
                for (c in 0..2) {
                    if (c == cSkip) continue
                    vals.add(a[r][c])
                }
            }
            return vals[0] * vals[3] - vals[1] * vals[2]
        }

        val cofactors = Array(3) { r ->
            Array(3) { c ->
                val sign = if ((r + c) % 2 == 0) ExactFraction.ONE else -ExactFraction.ONE
                sign * minor(r, c)
            }
        }
        val det = a[0][0] * cofactors[0][0] + a[0][1] * cofactors[0][1] + a[0][2] * cofactors[0][2]
        if (det == ExactFraction.ZERO) {
            return SolverSolution(
                isSuccess = true,
                title = "Determinant & Inverse (3×3)",
                given = "A =\n${formatMatrix(a)}",
                required = "Find |A| and A⁻¹",
                formula = "|A| = a₁₁C₁₁ + a₁₂C₁₂ + a₁₃C₁₃",
                substitution = "(${a[0][0]})(${cofactors[0][0]}) + (${a[0][1]})(${cofactors[0][1]}) + (${a[0][2]})(${cofactors[0][2]})",
                steps = listOf(
                    "Row 1 cofactors: C₁₁=${cofactors[0][0]}, C₁₂=${cofactors[0][1]}, C₁₃=${cofactors[0][2]}",
                    "|A| = 0 ⇒ Singular matrix."
                ),
                finalAnswer = "|A| = 0; A⁻¹ does NOT exist (Singular Matrix)",
                isExact = true,
                verification = "Zero determinant confirms linear dependence of rows."
            )
        }
        val adj = Array(3) { r -> Array(3) { c -> cofactors[c][r] } }
        val inv = Array(3) { r -> Array(3) { c -> adj[r][c] / det } }
        val checkDiag0 = a[0][0] * inv[0][0] + a[0][1] * inv[1][0] + a[0][2] * inv[2][0]
        val checkDiag1 = a[1][0] * inv[0][1] + a[1][1] * inv[1][1] + a[1][2] * inv[2][1]
        val checkDiag2 = a[2][0] * inv[0][2] + a[2][1] * inv[1][2] + a[2][2] * inv[2][2]

        return SolverSolution(
            isSuccess = true,
            title = "Determinant & Inverse (3×3)",
            given = "A =\n${formatMatrix(a)}",
            required = "Find |A|, adj(A), and A⁻¹",
            formula = "A⁻¹ = (1 / |A|) · adj(A),  adj(A) = Cᵀ",
            substitution = "|A| = (${a[0][0]})(${cofactors[0][0]}) + (${a[0][1]})(${cofactors[0][1]}) + (${a[0][2]})(${cofactors[0][2]}) = $det",
            steps = listOf(
                "Step 1: Cofactor matrix C:\n${formatMatrix(cofactors)}",
                "Step 2: Determinant |A| = $det (≠ 0, invertible).",
                "Step 3: Adjoint adj(A) = Cᵀ:\n${formatMatrix(adj)}",
                "Step 4: Divide every element of adj(A) by |A| = $det."
            ),
            finalAnswer = "|A| = $det\nA⁻¹ =\n${formatMatrix(inv)}",
            isExact = true,
            verification = "Diagonal of A·A⁻¹ = [$checkDiag0, $checkDiag1, $checkDiag2] = [1, 1, 1] ✓"
        )
    }

    fun solveLinearSystem2x2(
        a1: ExactFraction, b1: ExactFraction, c1: ExactFraction,
        a2: ExactFraction, b2: ExactFraction, c2: ExactFraction
    ): SolverSolution {
        val det = a1 * b2 - a2 * b1
        if (det == ExactFraction.ZERO) {
            return SolverSolution(
                isSuccess = true,
                title = "Linear Equations (AX = B)",
                given = "${a1}x + (${b1})y = $c1\n${a2}x + (${b2})y = $c2",
                required = "Find x and y",
                formula = "X = A⁻¹B",
                substitution = "|A| = ($a1)($b2) − ($a2)($b1) = 0",
                steps = listOf("Determinant |A| = 0, so unique solution does not exist (lines are parallel or coincident)."),
                finalAnswer = "No unique solution (|A| = 0)",
                isExact = true,
                verification = "Check ratios a₁/a₂ and b₁/b₂."
            )
        }
        val x = (c1 * b2 - c2 * b1) / det
        val y = (a1 * c2 - a2 * c1) / det
        val chk1 = a1 * x + b1 * y
        val chk2 = a2 * x + b2 * y
        return SolverSolution(
            isSuccess = true,
            title = "Linear Equations (Matrix Inversion)",
            given = "${a1}x + (${b1})y = $c1\n${a2}x + (${b2})y = $c2",
            required = "Solve for x and y using X = A⁻¹B",
            formula = "A = [[a₁,b₁],[a₂,b₂]],  X = (1/|A|)·adj(A)·B",
            substitution = "|A| = ($a1)($b2) − ($a2)($b1) = $det",
            steps = listOf(
                "Step 1: Determinant |A| = $det (≠ 0).",
                "Step 2: adj(A) = [[$b2, ${-b1}], [${-a2}, $a1]].",
                "Step 3: x = [($b2)($c1) + (${-b1})($c2)] / $det = $x.",
                "Step 4: y = [(${-a2})($c1) + ($a1)($c2)] / $det = $y."
            ),
            finalAnswer = "x = $x,  y = $y",
            isExact = true,
            verification = "Eq 1: $chk1 = $c1 ✓ | Eq 2: $chk2 = $c2 ✓"
        )
    }
}
