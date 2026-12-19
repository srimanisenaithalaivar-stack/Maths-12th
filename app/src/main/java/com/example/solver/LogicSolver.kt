package com.example.solver

/**
 * Real offline recursive-descent parser & truth table engine for Propositional Logic.
 * Supports variables p, q, r and operators: ¬/~ (NOT), ∧/& (AND), ∨/| (OR), →/-> (IMPLIES), ↔/<-> (IFF).
 */
object LogicSolver {

    private sealed class Expr {
        data class Var(val name: String) : Expr()
        data class Not(val inner: Expr) : Expr()
        data class And(val left: Expr, val right: Expr) : Expr()
        data class Or(val left: Expr, val right: Expr) : Expr()
        data class Imp(val left: Expr, val right: Expr) : Expr()
        data class Iff(val left: Expr, val right: Expr) : Expr()
    }

    private fun tokenize(raw: String): List<String> {
        val normalized = raw
            .replace("<->", "↔")
            .replace("->", "→")
            .replace("~", "¬")
            .replace("!", "¬")
            .replace("&", "∧")
            .replace("|", "∨")
            .replace(" ", "")
        val tokens = mutableListOf<String>()
        for (ch in normalized) {
            when (ch) {
                'p', 'q', 'r', 'P', 'Q', 'R' -> tokens.add(ch.lowercase())
                '¬', '∧', '∨', '→', '↔', '(', ')' -> tokens.add(ch.toString())
                else -> throw IllegalArgumentException("Unsupported symbol '$ch'. Use p, q, r, ¬, ∧, ∨, →, ↔, ( ).")
            }
        }
        return tokens
    }

    private class Parser(private val tokens: List<String>) {
        private var pos = 0

        fun parse(): Expr {
            val expr = parseIff()
            if (pos < tokens.size) {
                throw IllegalArgumentException("Unexpected token '${tokens[pos]}'")
            }
            return expr
        }

        private fun parseIff(): Expr {
            var left = parseImp()
            while (pos < tokens.size && tokens[pos] == "↔") {
                pos++
                val right = parseImp()
                left = Expr.Iff(left, right)
            }
            return left
        }

        private fun parseImp(): Expr {
            var left = parseOr()
            while (pos < tokens.size && tokens[pos] == "→") {
                pos++
                val right = parseOr()
                left = Expr.Imp(left, right)
            }
            return left
        }

        private fun parseOr(): Expr {
            var left = parseAnd()
            while (pos < tokens.size && tokens[pos] == "∨") {
                pos++
                val right = parseAnd()
                left = Expr.Or(left, right)
            }
            return left
        }

        private fun parseAnd(): Expr {
            var left = parseNot()
            while (pos < tokens.size && tokens[pos] == "∧") {
                pos++
                val right = parseNot()
                left = Expr.And(left, right)
            }
            return left
        }

        private fun parseNot(): Expr {
            if (pos < tokens.size && tokens[pos] == "¬") {
                pos++
                return Expr.Not(parseNot())
            }
            return parsePrimary()
        }

        private fun parsePrimary(): Expr {
            if (pos >= tokens.size) throw IllegalArgumentException("Incomplete expression.")
            val tok = tokens[pos++]
            return when (tok) {
                "p", "q", "r" -> Expr.Var(tok)
                "(" -> {
                    val inner = parseIff()
                    if (pos >= tokens.size || tokens[pos] != ")") {
                        throw IllegalArgumentException("Missing closing bracket ')'.")
                    }
                    pos++
                    inner
                }
                else -> throw IllegalArgumentException("Unexpected token '$tok'")
            }
        }
    }

    private fun eval(expr: Expr, env: Map<String, Boolean>): Boolean = when (expr) {
        is Expr.Var -> env[expr.name] ?: false
        is Expr.Not -> !eval(expr.inner, env)
        is Expr.And -> eval(expr.left, env) && eval(expr.right, env)
        is Expr.Or -> eval(expr.left, env) || eval(expr.right, env)
        is Expr.Imp -> !eval(expr.left, env) || eval(expr.right, env)
        is Expr.Iff -> eval(expr.left, env) == eval(expr.right, env)
    }

    private fun collectVars(expr: Expr, out: MutableSet<String>) {
        when (expr) {
            is Expr.Var -> out.add(expr.name)
            is Expr.Not -> collectVars(expr.inner, out)
            is Expr.And -> { collectVars(expr.left, out); collectVars(expr.right, out) }
            is Expr.Or -> { collectVars(expr.left, out); collectVars(expr.right, out) }
            is Expr.Imp -> { collectVars(expr.left, out); collectVars(expr.right, out) }
            is Expr.Iff -> { collectVars(expr.left, out); collectVars(expr.right, out) }
        }
    }

    fun generateTruthTable(expression: String): SolverSolution {
        val raw = expression.trim()
        if (raw.isEmpty()) {
            return SolverSolution(false, "Truth Table", errorMessage = "Enter a logic expression like (p → q) ↔ (¬p ∨ q).")
        }
        return try {
            val tokens = tokenize(raw)
            val ast = Parser(tokens).parse()
            val varsSet = linkedSetOf<String>()
            collectVars(ast, varsSet)
            val vars = varsSet.sorted()
            val numRows = 1 shl vars.size
            val rows = mutableListOf<List<String>>()
            var trueCount = 0

            for (i in 0 until numRows) {
                val env = mutableMapOf<String, Boolean>()
                val row = mutableListOf<String>()
                for ((idx, v) in vars.withIndex()) {
                    val value = ((i shr (vars.size - 1 - idx)) and 1) == 0 // T first
                    env[v] = value
                    row.add(if (value) "T" else "F")
                }
                val result = eval(ast, env)
                if (result) trueCount++
                row.add(if (result) "T" else "F")
                rows.add(row)
            }

            val classification = when {
                trueCount == numRows -> "Tautology (Always True)"
                trueCount == 0 -> "Contradiction / Fallacy (Always False)"
                else -> "Contingency ($trueCount True, ${numRows - trueCount} False)"
            }

            val displayExpr = raw.replace("->", "→").replace("<->", "↔").replace("~", "¬").replace("&", "∧").replace("|", "∨")
            SolverSolution(
                isSuccess = true,
                title = "Truth Table & Pattern Classification",
                given = "Compound statement: $displayExpr\nVariables: ${vars.joinToString(", ")} (${numRows} rows = 2^${vars.size})",
                required = "Construct full truth table and classify statement pattern",
                formula = "¬T=F, p∧q true iff both T, p∨q false iff both F, p→q false iff T→F, p↔q true iff same",
                substitution = "Evaluated across all ${numRows} truth assignments of (${vars.joinToString(", ")}).",
                steps = listOf(
                    "Parsed expression with variables: ${vars.joinToString(", ")}.",
                    "Generated all $numRows combinations (starting with all T).",
                    "Evaluated final column: $trueCount True row(s) and ${numRows - trueCount} False row(s).",
                    "Classification: $classification."
                ),
                finalAnswer = classification,
                isExact = true,
                verification = "Exact boolean evaluation across all 2^${vars.size} = $numRows rows.",
                truthTable = TruthTableData(
                    headers = vars + displayExpr,
                    rows = rows,
                    classification = classification
                )
            )
        } catch (e: Exception) {
            SolverSolution(false, "Truth Table", errorMessage = e.message ?: "Invalid logic expression.")
        }
    }

    fun checkEquivalence(exprA: String, exprB: String): SolverSolution {
        return try {
            val astA = Parser(tokenize(exprA)).parse()
            val astB = Parser(tokenize(exprB)).parse()
            val varsSet = linkedSetOf<String>()
            collectVars(astA, varsSet)
            collectVars(astB, varsSet)
            val vars = varsSet.sorted()
            val numRows = 1 shl vars.size
            val rows = mutableListOf<List<String>>()
            var allMatch = true
            var mismatchDesc = ""

            for (i in 0 until numRows) {
                val env = mutableMapOf<String, Boolean>()
                val row = mutableListOf<String>()
                for ((idx, v) in vars.withIndex()) {
                    val value = ((i shr (vars.size - 1 - idx)) and 1) == 0
                    env[v] = value
                    row.add(if (value) "T" else "F")
                }
                val rA = eval(astA, env)
                val rB = eval(astB, env)
                if (rA != rB && allMatch) {
                    allMatch = false
                    mismatchDesc = env.entries.joinToString(", ") { "${it.key}=${if (it.value) "T" else "F"}" }
                }
                row.add(if (rA) "T" else "F")
                row.add(if (rB) "T" else "F")
                rows.add(row)
            }

            val verdict = if (allMatch) "Logically Equivalent (A ≡ B)" else "NOT Equivalent (differs at $mismatchDesc)"
            SolverSolution(
                isSuccess = true,
                title = "Logical Equivalence Check",
                given = "Statement A: $exprA\nStatement B: $exprB",
                required = "Check whether A ≡ B",
                formula = "A ≡ B iff A and B have identical truth values in every row",
                substitution = "Compared across $numRows rows for variables ${vars.joinToString(", ")}.",
                steps = listOf(
                    "Evaluated Statement A across all $numRows assignments.",
                    "Evaluated Statement B across all $numRows assignments.",
                    if (allMatch) "Every row matches identically." else "Counterexample found at $mismatchDesc."
                ),
                finalAnswer = verdict,
                isExact = true,
                verification = if (allMatch) "Verified tautology: A ↔ B is True in all $numRows rows." else "Disproven by counterexample ($mismatchDesc).",
                truthTable = TruthTableData(
                    headers = vars + listOf("A", "B"),
                    rows = rows,
                    classification = verdict
                )
            )
        } catch (e: Exception) {
            SolverSolution(false, "Logical Equivalence", errorMessage = e.message ?: "Invalid expression.")
        }
    }
}
