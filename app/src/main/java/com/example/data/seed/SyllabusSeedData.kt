package com.example.data.seed

import com.example.data.local.ChapterEntity
import com.example.data.local.DifficultyLevel
import com.example.data.local.SubjectEntity
import com.example.data.local.TopicEntity

object SyllabusSeedData {

    val subjects = listOf(
        SubjectEntity(
            id = 1,
            code = "PART I",
            title = "Mathematics & Statistics 1",
            subtitle = "Logic, Matrices, Calculus & Differential Equations",
            totalMarksWithoutOptions = 40,
            totalMarksWithOptions = 58
        ),
        SubjectEntity(
            id = 2,
            code = "PART II",
            title = "Mathematics & Statistics 2",
            subtitle = "Commercial Maths, Statistics, Operations Research & Probability",
            totalMarksWithoutOptions = 40,
            totalMarksWithOptions = 58
        )
    )

    val chapters = listOf(
        // PART I (Chapters 1..8) — Verified MSBSHSE Subject 88 Commerce weightages
        ChapterEntity(
            id = 1, subjectId = 1, chapterNumber = 1,
            title = "Mathematical Logic", shortTitle = "Logic",
            marksWithoutOptions = 6, marksWithOptions = 8,
            introduction = "Mathematical logic studies declarative statements, logical connectives, truth tables, logical equivalences, and quantifiers. It forms the foundation of deductive reasoning and is one of the highest-scoring chapters in Part I.",
            keyDefinitions = "• Statement: A declarative sentence that is either True (T) or False (F), not both.\n• Tautology: A compound statement whose truth value is always T.\n• Contradiction (Fallacy): A compound statement whose truth value is always F.\n• Contingency: Neither a tautology nor a contradiction.\n• Quantifiers: ∀ (for all / universal), ∃ (there exists / existential).",
            importantQuestionTypes = "• Construct truth table & classify tautology/contradiction/contingency (3–4 marks)\n• Prove logical equivalence using truth table or algebra of statements (3 marks)\n• Symbolic form and truth value of compound statements (2 marks)\n• Negation of compound and quantified statements (2 marks)\n• Converse, inverse, and contrapositive of p → q (2–3 marks)",
            difficultyRating = 1
        ),
        ChapterEntity(
            id = 2, subjectId = 1, chapterNumber = 2,
            title = "Matrices", shortTitle = "Matrices",
            marksWithoutOptions = 5, marksWithOptions = 8,
            introduction = "Matrices organize numbers in rectangular arrays to solve systems of linear equations efficiently using row/column transformations, adjoint inversion, and matrix multiplication.",
            keyDefinitions = "• Singular Matrix: A square matrix A with |A| = 0 (inverse does not exist).\n• Non-Singular Matrix: |A| ≠ 0 (inverse A⁻¹ exists).\n• Transpose (Aᵀ): Rows and columns interchanged.\n• Adjoint (adj A): Transpose of the cofactor matrix of A.\n• Symmetric: Aᵀ = A; Skew-Symmetric: Aᵀ = −A.",
            importantQuestionTypes = "• Find A⁻¹ using elementary row transformations or adjoint method (3–4 marks)\n• Solve 2×2 or 3×3 linear equations by matrix inversion / reduction method (4 marks)\n• Find matrix product AB and verify (AB)ᵀ = BᵀAᵀ (3 marks)\n• Check singularity and solve for unknown scalar k (2 marks)",
            difficultyRating = 2
        ),
        ChapterEntity(
            id = 3, subjectId = 1, chapterNumber = 3,
            title = "Differentiation", shortTitle = "Differentiation",
            marksWithoutOptions = 5, marksWithOptions = 7,
            introduction = "Differentiation computes the instantaneous rate of change of a function. Mastering chain rule, implicit, parametric, and logarithmic differentiation unlocks Applications of Derivatives.",
            keyDefinitions = "• Derivative: dy/dx = lim(h→0) [f(x+h) − f(x)] / h.\n• Composite Function: y = f(g(x)), differentiated via the Chain Rule.\n• Implicit Function: x and y are mixed in F(x, y) = 0.\n• Parametric Form: x = f(t), y = g(t) with dy/dx = (dy/dt)/(dx/dt).",
            importantQuestionTypes = "• Differentiate composite functions using chain rule (2–3 marks)\n• Logarithmic differentiation for y = [f(x)]^g(x) (3–4 marks)\n• Implicit and parametric differentiation (3 marks)\n• Second-order derivative d²y/dx² (3 marks)",
            difficultyRating = 2
        ),
        ChapterEntity(
            id = 4, subjectId = 1, chapterNumber = 4,
            title = "Applications of Derivatives", shortTitle = "App. of Derivatives",
            marksWithoutOptions = 6, marksWithOptions = 9,
            introduction = "Applies derivatives directly to geometry (tangents & normals), curve behavior (increasing/decreasing, maxima/minima), and Commerce economics (marginal cost, revenue, elasticity of demand).",
            keyDefinitions = "• Marginal Cost (MC) = dC/dx, Average Cost (AC) = C/x.\n• Marginal Revenue (MR) = dR/dx, Profit P(x) = R(x) − C(x).\n• Elasticity of Demand: η = −(p/D)·(dD/dp).\n• Increasing: f'(x) > 0; Decreasing: f'(x) < 0.\n• Local Max: f'(c) = 0 and f''(c) < 0; Local Min: f'(c) = 0 and f''(c) > 0.",
            importantQuestionTypes = "• Equations of tangent and normal at a given point (3 marks)\n• Intervals where f(x) is increasing or decreasing (3 marks)\n• Local maxima/minima and profit maximization (4 marks)\n• Elasticity of demand and relation MR = AR(1 − 1/η) (3–4 marks)",
            difficultyRating = 2
        ),
        ChapterEntity(
            id = 5, subjectId = 1, chapterNumber = 5,
            title = "Integration", shortTitle = "Integration",
            marksWithoutOptions = 6, marksWithOptions = 7,
            introduction = "Indefinite integration reverses differentiation to recover antiderivatives up to an arbitrary constant C, using standard forms, substitution, integration by parts, and partial fractions.",
            keyDefinitions = "• Indefinite Integral: ∫ f(x) dx = F(x) + C where F'(x) = f(x).\n• Substitution: Replace inner function g(x) = t so g'(x)dx = dt.\n• LIATE Rule: Priority order for u in integration by parts — Logarithmic, Inverse, Algebraic, Trigonometric, Exponential.",
            importantQuestionTypes = "• Standard integrals and algebraic simplification (2 marks)\n• Integration by substitution (3 marks)\n• Integration by parts using ∫ u·v dx (3–4 marks)\n• Partial fractions for rational algebraic functions (4 marks)",
            difficultyRating = 3
        ),
        ChapterEntity(
            id = 6, subjectId = 1, chapterNumber = 6,
            title = "Definite Integration", shortTitle = "Definite Int.",
            marksWithoutOptions = 3, marksWithOptions = 5,
            introduction = "Evaluates integrals between fixed lower limit a and upper limit b, yielding a numerical value governed by the Fundamental Theorem of Calculus and symmetry properties.",
            keyDefinitions = "• FTC: ∫ₐᵇ f(x) dx = F(b) − F(a).\n• King's Property: ∫₀ᵃ f(x) dx = ∫₀ᵃ f(a − x) dx.\n• Even function f(−x) = f(x): ∫₋ₐᵃ f(x) dx = 2∫₀ᵃ f(x) dx.\n• Odd function f(−x) = −f(x): ∫₋ₐᵃ f(x) dx = 0.",
            importantQuestionTypes = "• Direct evaluation with substitution of limits (2–3 marks)\n• Symmetry property problems with ∫₀ᵃ f(x)dx (3–4 marks)\n• Even/odd function quick evaluations (2 marks)",
            difficultyRating = 2
        ),
        ChapterEntity(
            id = 7, subjectId = 1, chapterNumber = 7,
            title = "Applications of Definite Integration", shortTitle = "App. of Def. Int.",
            marksWithoutOptions = 3, marksWithOptions = 4,
            introduction = "Uses definite integration to find the exact area bounded by curves, lines, and coordinate axes.",
            keyDefinitions = "• Area under y = f(x) above x-axis from x = a to b: A = ∫ₐᵇ |f(x)| dx.\n• Area between two curves y₁ ≥ y₂: A = ∫ₐᵇ (y₁ − y₂) dx.\n• Always express area in square units (sq. units).",
            importantQuestionTypes = "• Area bounded by a curve, x-axis, and ordinates x = a, x = b (3 marks)\n• Area enclosed by a parabola and a straight line (3–4 marks)\n• Area of circle/ellipse using symmetry (4 marks)",
            difficultyRating = 2
        ),
        ChapterEntity(
            id = 8, subjectId = 1, chapterNumber = 8,
            title = "Differential Equations and Applications", shortTitle = "Diff. Equations",
            marksWithoutOptions = 6, marksWithOptions = 10,
            introduction = "One of the highest-weightage Part I chapters (10 marks with options). Covers order/degree, forming DEs, solving first-order equations (variable separable, homogeneous, linear), and growth/decay models.",
            keyDefinitions = "• Order: Highest derivative order present in the DE.\n• Degree: Power of the highest-order derivative after removing radicals/fractions.\n• General Solution: Contains arbitrary constants equal to the order.\n• Particular Solution: Constants found using initial conditions.",
            importantQuestionTypes = "• Find order and degree (1–2 marks)\n• Form DE by eliminating arbitrary constants (2–3 marks)\n• Variable separable & linear first-order DE (3–4 marks)\n• Population growth / radioactive decay / Newton's cooling applications (4 marks)",
            difficultyRating = 3
        ),

        // PART II (Chapters 9..16) — Verified MSBSHSE Subject 88 Commerce weightages
        ChapterEntity(
            id = 9, subjectId = 2, chapterNumber = 1,
            title = "Commission, Brokerage and Discount", shortTitle = "Commission & Discount",
            marksWithoutOptions = 5, marksWithOptions = 6,
            introduction = "Real-world commercial arithmetic covering agents, brokers, del credere commission, trade & cash discounts, and bill discounting (Present Worth, True Discount, Banker's Discount, Banker's Gain).",
            keyDefinitions = "• Net Selling Price = Marked Price − Trade Discount − Cash Discount.\n• Sum Due (SD) = Present Worth (PW) + True Discount (TD).\n• Banker's Discount (BD) = Simple interest on SD for unexpired period.\n• Banker's Gain (BG) = BD − TD = Interest on TD.",
            importantQuestionTypes = "• Total sales and commission with del credere bonus (3 marks)\n• Successive trade discount and cash discount problems (3 marks)\n• Find PW, TD, BD, BG, and Cash Value of a bill (3–4 marks)",
            difficultyRating = 1
        ),
        ChapterEntity(
            id = 10, subjectId = 2, chapterNumber = 2,
            title = "Insurance and Annuity", shortTitle = "Insurance & Annuity",
            marksWithoutOptions = 3, marksWithOptions = 4,
            introduction = "Covers fire/property insurance claims under the average clause and time-value-of-money calculations for ordinary annuities and annuities due.",
            keyDefinitions = "• Claim (with Average Clause) = (Policy Value / Property Value) × Loss.\n• Annuity Immediate (Ordinary): Payments at the END of each period.\n• Annuity Due: Payments at the BEGINNING of each period.\n• Note: Use i = r / 100 per compounding period.",
            importantQuestionTypes = "• Fire insurance claim with policy value < property value (2–3 marks)\n• Accumulated value (A) of ordinary annuity or annuity due (3 marks)\n• Present value (P) of annuity for loans/EMIs (3–4 marks)",
            difficultyRating = 2
        ),
        ChapterEntity(
            id = 11, subjectId = 2, chapterNumber = 3,
            title = "Linear Regression", shortTitle = "Linear Regression",
            marksWithoutOptions = 5, marksWithOptions = 8,
            introduction = "Models the linear relationship between two variables X and Y to predict one from the other using regression coefficients b_yx and b_xy and correlation coefficient r.",
            keyDefinitions = "• b_yx = Cov(X,Y)/Var(X): slope of Y on X.\n• b_xy = Cov(X,Y)/Var(Y): slope of X on Y.\n• Signs of b_yx, b_xy, and r are always identical.\n• Geometric mean relation: r² = b_yx · b_xy, with 0 ≤ r² ≤ 1.",
            importantQuestionTypes = "• Find regression lines from raw data or summary sums (4 marks)\n• Predict Y given X (and X given Y) using appropriate line (3 marks)\n• Given two regression equations, identify which is Y on X, find means (x̄, ȳ) and r (4 marks)",
            difficultyRating = 2
        ),
        ChapterEntity(
            id = 12, subjectId = 2, chapterNumber = 4,
            title = "Time Series", shortTitle = "Time Series",
            marksWithoutOptions = 5, marksWithOptions = 7,
            introduction = "Analyzes observations indexed chronologically to separate long-term trend from seasonal, cyclical, and irregular variations using graphical, moving-average, and least-squares methods.",
            keyDefinitions = "• Four Components: Secular Trend (T), Seasonal (S), Cyclical (C), Irregular (I).\n• Additive Model: Y = T + S + C + I.\n• Multiplicative Model: Y = T × S × C × I.\n• Moving averages smooth out periodic fluctuations.",
            importantQuestionTypes = "• Compute 3-yearly, 4-yearly (centered), or 5-yearly moving averages (3–4 marks)\n• Fit straight-line trend y = a + bx by least squares and estimate future value (4 marks)\n• Identify time series components (1–2 marks)",
            difficultyRating = 1
        ),
        ChapterEntity(
            id = 13, subjectId = 2, chapterNumber = 5,
            title = "Index Numbers", shortTitle = "Index Numbers",
            marksWithoutOptions = 5, marksWithOptions = 7,
            introduction = "Constructs statistical measures of relative price, quantity, and value change across periods, including Laspeyres', Paasche's, Dorbish-Bowley's, Marshall-Edgeworth's, Fisher's Ideal, and Cost of Living indices.",
            keyDefinitions = "• Base period denoted by 0 (p₀, q₀); current period denoted by 1 (p₁, q₁).\n• Price Index P₀₁ measures relative price change.\n• Fisher's Ideal Index satisfies both Time Reversal and Factor Reversal tests.",
            importantQuestionTypes = "• Compute Laspeyres, Paasche, Dorbish-Bowley, Fisher & Marshall-Edgeworth indices (4 marks)\n• Cost of Living Index (CLI) by Aggregate Expenditure or Family Budget method (3–4 marks)\n• Simple aggregate / price relative index and unknown p₁ problems (2–3 marks)",
            difficultyRating = 1
        ),
        ChapterEntity(
            id = 14, subjectId = 2, chapterNumber = 6,
            title = "Linear Programming", shortTitle = "Linear Programming",
            marksWithoutOptions = 4, marksWithOptions = 6,
            introduction = "Formulates business resource-allocation problems as linear inequalities and finds the optimal maximum or minimum of the objective function Z = ax + by graphically.",
            keyDefinitions = "• Decision Variables: x, y ≥ 0 (non-negativity constraints).\n• Feasible Region: Intersection of all half-planes satisfying constraints.\n• Corner-Point Theorem: Optimal value of Z occurs at a vertex of the bounded feasible region.",
            importantQuestionTypes = "• Formulate LPP from a word problem (3 marks)\n• Solve 2-variable LPP graphically showing feasible region & corner points (4 marks)\n• Note: Rough neat sketch is accepted in HSC board exam (no graph paper needed).",
            difficultyRating = 2
        ),
        ChapterEntity(
            id = 15, subjectId = 2, chapterNumber = 7,
            title = "Assignment Problem and Sequencing", shortTitle = "Assignment & Seq.",
            marksWithoutOptions = 6, marksWithOptions = 9,
            introduction = "High-weightage Operations Research chapter (9 marks with options). Uses the Hungarian method for 1-to-1 optimal assignment and Johnson's algorithm for minimizing total elapsed time on machines.",
            keyDefinitions = "• Assignment Problem: Balanced when rows = columns; add dummy row/col with 0s if unbalanced.\n• Maximization assignment: Convert to minimization by subtracting every element from the largest element.\n• Total Elapsed Time (T): Completion time of the last job on the last machine.",
            importantQuestionTypes = "• Hungarian method for minimization/maximization 3×3 or 4×4 matrix (4 marks)\n• Johnson's rule for n jobs on 2 machines (or 3 machines reducible to 2) (4 marks)\n• Compute idle time for each machine (3–4 marks)",
            difficultyRating = 2
        ),
        ChapterEntity(
            id = 16, subjectId = 2, chapterNumber = 8,
            title = "Probability Distributions", shortTitle = "Probability Dist.",
            marksWithoutOptions = 7, marksWithOptions = 11,
            introduction = "Highest-weightage chapter in the entire paper (7 compulsory / 11 with options!). Covers discrete random variables, expected value, variance, Binomial distribution, and Poisson distribution.",
            keyDefinitions = "• Probability Mass Function (PMF): pᵢ ≥ 0 and Σ pᵢ = 1.\n• Expected Value: E(X) = Σ xᵢ·pᵢ.\n• Variance: Var(X) = E(X²) − [E(X)]².\n• Binomial: Fixed n independent trials, p constant.\n• Poisson: Rare events with average rate m = np.",
            importantQuestionTypes = "• Find k from Σpᵢ = 1, compute E(X), Var(X), and SD(X) (3–4 marks)\n• Binomial probabilities P(X = x), P(X ≤ x), mean np, variance npq (3–4 marks)\n• Poisson distribution probabilities using e^(−m) (3–4 marks)",
            difficultyRating = 2
        )
    )

    val topics: List<TopicEntity> = listOf(
        // Ch 1: Mathematical Logic
        TopicEntity(101, 1, 1, "Statements & Truth Values", DifficultyLevel.BEGINNER,
            "Only declarative sentences that are definitively True (T) or False (F) are statements. Questions, commands, exclamations, and open sentences like 'x + 2 = 5' are NOT statements.",
            "Every statement takes exactly one truth value: T or F.",
            "Q: Is '2 + 3 = 6' a statement?\nA: Yes, it is declarative and False (F)."),
        TopicEntity(102, 1, 2, "Logical Connectives", DifficultyLevel.BEGINNER,
            "Five connectives combine simple statements: Negation (~), Conjunction (∧ = AND), Disjunction (∨ = OR), Conditional (→ = if...then), Biconditional (↔ = if and only if).",
            "p → q is False ONLY when p is True and q is False.",
            "If p=T, q=F:\np∧q = F, p∨q = T, p→q = F, p↔q = F."),
        TopicEntity(103, 1, 3, "Truth Tables & Statement Patterns", DifficultyLevel.INTERMEDIATE,
            "With n variables, a truth table has 2ⁿ rows (4 rows for 2 variables, 8 for 3). Check the final column: all T = Tautology, all F = Contradiction, mixed = Contingency.",
            "2 variables → 4 rows (TT, TF, FT, FF). 3 variables → 8 rows.",
            "p ∨ ~p gives T, T → Tautology.\np ∧ ~p gives F, F → Contradiction."),
        TopicEntity(104, 1, 4, "Quantifiers & Negation Rules", DifficultyLevel.INTERMEDIATE,
            "When negating quantified statements, swap ∀ with ∃ and negate the predicate. Apply De Morgan's Laws for ~ (p ∧ q) and ~ (p ∨ q).",
            "~(p → q) ≡ p ∧ ~q (very common board question!).",
            "Negation of '∀x ∈ N, x + 1 > 0' is '∃x ∈ N such that x + 1 ≤ 0'."),
        TopicEntity(105, 1, 5, "Algebra of Statements & Converse/Inverse", DifficultyLevel.BOARD,
            "For p → q: Converse is q → p, Inverse is ~p → ~q, Contrapositive is ~q → ~p. Notice p → q ≡ ~q → ~p.",
            "Conditional ≡ Contrapositive; Converse ≡ Inverse.",
            "If it rains (p), ground is wet (q).\nContrapositive: If ground is not wet, it did not rain."),

        // Ch 2: Matrices
        TopicEntity(201, 2, 1, "Types & Algebra of Matrices", DifficultyLevel.BEGINNER,
            "Two matrices can be added or subtracted only if they have the same order (m×n). To multiply A(m×n) and B(n×p), inner dimensions must match, yielding order m×p.",
            "Matrix multiplication is NOT commutative: AB ≠ BA in general.",
            "[[1,2],[3,4]] + [[2,0],[1,5]] = [[3,2],[4,9]]."),
        TopicEntity(202, 2, 2, "Determinants & Singularity", DifficultyLevel.BEGINNER,
            "For A = [[a,b],[c,d]], |A| = ad − bc. If |A| = 0, A is singular and has no inverse.",
            "Only square non-singular matrices (|A| ≠ 0) are invertible.",
            "For A = [[2,3],[4,6]], |A| = 12 − 12 = 0 → Singular."),
        TopicEntity(203, 2, 3, "Adjoint & Inverse of a Matrix", DifficultyLevel.INTERMEDIATE,
            "Find cofactor matrix C, transpose it to get adj(A), then divide by |A|: A⁻¹ = (1/|A|)·adj(A). For 2×2, swap diagonal and negate off-diagonal.",
            "Always verify A · A⁻¹ = I.",
            "A = [[2,1],[5,3]] → |A| = 1 → A⁻¹ = [[3,−1],[−5,2]]."),
        TopicEntity(204, 2, 4, "Elementary Row Transformations", DifficultyLevel.BOARD,
            "Write A · A⁻¹ = I and apply row swaps (Rᵢ↔Rⱼ), scaling (kRᵢ), or addition (Rᵢ + kRⱼ) until A becomes I; the right side becomes A⁻¹.",
            "Never mix row and column operations in the same inverse problem.",
            "Convert column 1 first, then column 2 to reach [[1,0],[0,1]]."),
        TopicEntity(205, 2, 5, "Solving Linear Equations (AX = B)", DifficultyLevel.BOARD,
            "Rewrite equations as matrix form AX = B. Inversion method: X = A⁻¹B. Reduction method: reduce A to upper triangular and back-substitute.",
            "Reduction method is often faster for 3×3 systems.",
            "2x + y = 5, x + 3y = 5 → A=[[2,1],[1,3]], |A|=5 → x=2, y=1."),

        // Ch 3: Differentiation
        TopicEntity(301, 3, 1, "Standard Derivatives & Basic Rules", DifficultyLevel.BEGINNER,
            "Learn the core derivative table: xⁿ, eˣ, aˣ, log x, √x, and 1/x, plus sum, difference, and constant multiple rules.",
            "d/dx(c) = 0, d/dx(xⁿ) = n·xⁿ⁻¹, d/dx(eˣ) = eˣ.",
            "d/dx(3x⁴ − 2x + 7) = 12x³ − 2."),
        TopicEntity(302, 3, 2, "Product & Quotient Rules", DifficultyLevel.BEGINNER,
            "Product rule for u·v: differentiate one at a time and add. Quotient rule for u/v: (v·u' − u·v') / v².",
            "Order matters in quotient rule: denominator times numerator' first!",
            "d/dx(x·eˣ) = x·eˣ + eˣ·1 = eˣ(x + 1)."),
        TopicEntity(303, 3, 3, "Chain Rule (Composite Functions)", DifficultyLevel.INTERMEDIATE,
            "Differentiate the outer function keeping the inner untouched, then multiply by the derivative of the inner function.",
            "dy/dx = (dy/du)·(du/dx).",
            "d/dx((3x + 2)⁵) = 5(3x + 2)⁴ · 3 = 15(3x + 2)⁴."),
        TopicEntity(304, 3, 4, "Logarithmic, Implicit & Parametric", DifficultyLevel.BOARD,
            "Take log on both sides whenever variable appears in both base and exponent (xˣ). For implicit equations, differentiate every y term and attach dy/dx.",
            "For y = xˣ: log y = x log x ⇒ dy/dx = xˣ(1 + log x).",
            "x² + y² = 25 ⇒ 2x + 2y(dy/dx) = 0 ⇒ dy/dx = −x/y."),
        TopicEntity(305, 3, 5, "Second-Order Derivatives", DifficultyLevel.BOARD,
            "Differentiate dy/dx once more with respect to x to get d²y/dx². Useful for proofs and maxima/minima tests.",
            "d²y/dx² ≠ (dy/dx)².",
            "If y = e³ˣ, dy/dx = 3e³ˣ, d²y/dx² = 9e³ˣ."),

        // Ch 4: Applications of Derivatives
        TopicEntity(401, 4, 1, "Tangents & Normals", DifficultyLevel.BEGINNER,
            "The slope of the tangent at (x₁, y₁) is m = dy/dx evaluated at that point. The normal is perpendicular, so its slope is −1/m.",
            "Tangent: y − y₁ = m(x − x₁).",
            "y = x² at (2,4): m = 4. Tangent: y − 4 = 4(x − 2) ⇒ 4x − y − 4 = 0."),
        TopicEntity(402, 4, 2, "Increasing & Decreasing Functions", DifficultyLevel.INTERMEDIATE,
            "Compute f'(x). Solve f'(x) > 0 for increasing intervals and f'(x) < 0 for decreasing intervals using a sign table.",
            "Find critical points from f'(x) = 0 first.",
            "f(x) = x² − 4x ⇒ f'(x) = 2x − 4. Increasing for x > 2, decreasing for x < 2."),
        TopicEntity(403, 4, 3, "Maxima & Minima", DifficultyLevel.BOARD,
            "Set f'(x) = 0 to find stationary points. Plug each into f''(x): negative means local maximum, positive means local minimum.",
            "f''(c) < 0 → MAX; f''(c) > 0 → MIN.",
            "f(x) = −x² + 6x ⇒ f'(x) = −2x + 6 = 0 ⇒ x=3; f''(3)=−2 < 0 → Max at x=3, value 9."),
        TopicEntity(404, 4, 4, "Economics: Marginal Cost, Revenue & Elasticity", DifficultyLevel.BOARD,
            "Commerce favourite! Marginal Cost = dC/dx, Marginal Revenue = dR/dx, Price Elasticity η = −(p/D)·(dD/dp). At maximum profit, MR = MC.",
            "MR = AR·(1 − 1/η). Demand is elastic if η > 1.",
            "If C(x) = x² + 5x + 100, MC = 2x + 5; at x = 10, MC = 25."),

        // Ch 5: Integration
        TopicEntity(501, 5, 1, "Standard Integrals", DifficultyLevel.BEGINNER,
            "Integration undoes differentiation. Always add the constant of integration + C to indefinite integrals.",
            "∫ xⁿ dx = xⁿ⁺¹/(n+1) + C (for n ≠ −1); ∫ (1/x) dx = log|x| + C.",
            "∫ (3x² + 4) dx = x³ + 4x + C."),
        TopicEntity(502, 5, 2, "Integration by Substitution", DifficultyLevel.INTERMEDIATE,
            "Spot a function f(x) and its derivative f'(x) in the integrand. Substitute t = f(x) so dt = f'(x)dx.",
            "∫ [f'(x)/f(x)] dx = log|f(x)| + C.",
            "∫ 2x·e^(x²) dx: let t = x², dt = 2x dx → ∫ eᵗ dt = e^(x²) + C."),
        TopicEntity(503, 5, 3, "Integration by Parts", DifficultyLevel.BOARD,
            "Use LIATE rule to pick u (first to differentiate) and v (to integrate): ∫ u·v dx = u∫v dx − ∫(u'·∫v dx) dx.",
            "LIATE: Log, Inverse, Algebraic, Trig, Exponential.",
            "∫ x·eˣ dx = x·eˣ − ∫ eˣ dx = eˣ(x − 1) + C."),
        TopicEntity(504, 5, 4, "Partial Fractions", DifficultyLevel.BOARD,
            "Split proper rational expressions P(x)/Q(x) into simpler linear fractions A/(x−a) + B/(x−b) before integrating into logarithms.",
            "Check degree(numerator) < degree(denominator) first.",
            "1/[(x−1)(x−2)] = −1/(x−1) + 1/(x−2) → log|(x−2)/(x−1)| + C."),

        // Ch 6: Definite Integration
        TopicEntity(601, 6, 1, "Fundamental Theorem of Calculus", DifficultyLevel.BEGINNER,
            "Integrate normally (no + C needed), substitute upper limit b, substitute lower limit a, and subtract: F(b) − F(a).",
            "Upper limit minus lower limit!",
            "∫₁³ 2x dx = [x²]₁³ = 9 − 1 = 8."),
        TopicEntity(602, 6, 2, "Substitution with Changing Limits", DifficultyLevel.INTERMEDIATE,
            "When substituting t = g(x) in a definite integral, update both lower and upper limits directly in terms of t.",
            "Never plug x-limits into a t-expression.",
            "∫₀¹ 2x(x²+1) dx: t=x²+1, limits 1 to 2 → [t²/2]₁² = 2 − 0.5 = 1.5."),
        TopicEntity(603, 6, 3, "Symmetry & Standard Properties", DifficultyLevel.BOARD,
            "Property ∫₀ᵃ f(x)dx = ∫₀ᵃ f(a−x)dx simplifies fractions of symmetric functions. Often adding original I and transformed I gives 2I = ∫₀ᵃ 1 dx = a.",
            "For ∫₀ᵃ f(x)/[f(x)+f(a−x)] dx, the answer is always a/2.",
            "∫₀⁴ √x / [√x + √(4−x)] dx = 4/2 = 2."),

        // Ch 7: Applications of Definite Integration
        TopicEntity(701, 7, 1, "Area Under a Single Curve", DifficultyLevel.BEGINNER,
            "Draw a quick sketch to check if the curve stays above or below the x-axis. Integrate y dx from left x-limit to right x-limit.",
            "Always write 'sq. units' at the end.",
            "Area under y = x² from x=0 to x=3: ∫₀³ x² dx = 9 sq. units."),
        TopicEntity(702, 7, 2, "Area Between Two Curves", DifficultyLevel.BOARD,
            "First find points of intersection by setting y₁ = y₂. Then compute ∫ₐᵇ (Upper − Lower) dx.",
            "Intersection x-values become the limits a and b.",
            "Between y = x² and y = x on [0,1]: ∫₀¹ (x − x²) dx = 1/2 − 1/3 = 1/6 sq. units."),
        TopicEntity(703, 7, 3, "Area Using Symmetry", DifficultyLevel.BOARD,
            "For circles or parabolas symmetric about an axis, compute the first-quadrant area and multiply by 2 or 4.",
            "Total area = 2 × (upper half) or 4 × (first quadrant).",
            "Area of circle x² + y² = r² is 4 × ∫₀ʳ √(r²−x²) dx = πr²."),

        // Ch 8: Differential Equations
        TopicEntity(801, 8, 1, "Order & Degree of a DE", DifficultyLevel.BEGINNER,
            "Order is the highest derivative present. Degree is its exponent ONLY after clearing fractions and radicals involving derivatives.",
            "If derivative sits inside sin(dy/dx) or e^(dy/dx), degree is NOT defined.",
            "(d²y/dx²)³ + dy/dx = 0 → Order = 2, Degree = 3."),
        TopicEntity(802, 8, 2, "Formation of Differential Equations", DifficultyLevel.INTERMEDIATE,
            "Differentiate the given equation as many times as there are arbitrary constants, then eliminate those constants.",
            "Number of constants = order of resulting DE.",
            "y = c·e²ˣ ⇒ dy/dx = 2c·e²ˣ = 2y ⇒ dy/dx − 2y = 0."),
        TopicEntity(803, 8, 3, "Variable Separable Method", DifficultyLevel.BOARD,
            "Group all y-terms with dy on the LHS and all x-terms with dx on the RHS, then integrate both sides and add C.",
            "∫ g(y) dy = ∫ f(x) dx + C.",
            "dy/dx = x/y ⇒ ∫ y dy = ∫ x dx ⇒ y²/2 = x²/2 + c ⇒ y² − x² = C."),
        TopicEntity(804, 8, 4, "Growth, Decay & Linear DEs", DifficultyLevel.BOARD,
            "Population growth: dP/dt = kP ⇒ P = P₀e^(kt). Decay uses −k. Linear DE dy/dx + Py = Q uses integrating factor IF = e^(∫P dx).",
            "If population doubles in T years, e^(kT) = 2.",
            "General linear solution: y·(IF) = ∫ Q·(IF) dx + C."),

        // Ch 9: Commission, Brokerage & Discount
        TopicEntity(901, 9, 1, "Commission, Brokerage & Del Credere", DifficultyLevel.BEGINNER,
            "Agents earn commission as a percentage of sales. Brokers earn brokerage from buyer and/or seller. Del credere agents guarantee bad debts for extra commission.",
            "Net amount to principal = Total Sales − Total Commission.",
            "5% commission on ₹40,000 sales = ₹2,000; Net received = ₹38,000."),
        TopicEntity(902, 9, 2, "Trade Discount & Cash Discount", DifficultyLevel.BEGINNER,
            "Trade discount is applied FIRST on Marked/List Price to get Invoice Price. Cash discount is applied SECOND on Invoice Price for prompt payment.",
            "Never simply add trade % + cash % together!",
            "MP=₹1000, TD=10% → IP=₹900. CD=5% on ₹900 = ₹45 → Net = ₹855."),
        TopicEntity(903, 9, 3, "True Discount, Banker's Discount & BG", DifficultyLevel.BOARD,
            "SD = PW + TD where TD = (PW·n·r)/100. BD = (SD·n·r)/100. Banker's Gain BG = BD − TD = (TD·n·r)/100.",
            "Cash Value of bill = SD − BD. Always convert months/days to years for n.",
            "SD=₹5,200, r=8%, n=6/12 yr: BD=₹208, PW=₹5,000, TD=₹200, BG=₹8."),

        // Ch 10: Insurance & Annuity
        TopicEntity(1001, 10, 1, "Fire Insurance & Average Clause", DifficultyLevel.BEGINNER,
            "When property is under-insured (Policy Value < Property Value), the insurer only pays the proportionate loss under the Average Clause.",
            "Claim = (Policy Value / Property Value) × Actual Loss.",
            "Property=₹5L, Policy=₹4L, Loss=₹1L → Claim = (4/5)×1L = ₹80,000."),
        TopicEntity(1002, 10, 2, "Annuity Immediate (Ordinary Annuity)", DifficultyLevel.INTERMEDIATE,
            "Equal payments C are made at the END of each period. Accumulated value A = (C/i)[(1+i)ⁿ − 1]; Present value P = (C/i)[1 − (1+i)⁻ⁿ].",
            "i = r / 100 (adjust if compounded half-yearly/quarterly).",
            "C=₹1000, r=10% (i=0.1), n=2 → A = 10,000[(1.21)−1] = ₹2,100."),
        TopicEntity(1003, 10, 3, "Annuity Due", DifficultyLevel.BOARD,
            "Equal payments C are made at the BEGINNING of each period, earning one extra period of interest compared to ordinary annuity.",
            "A_due = A_ordinary × (1 + i); P_due = P_ordinary × (1 + i).",
            "C=₹1000, i=0.1, n=2 → A_due = 2,100 × 1.1 = ₹2,310."),

        // Ch 11: Linear Regression
        TopicEntity(1101, 11, 1, "Regression Coefficients b_yx & b_xy", DifficultyLevel.BEGINNER,
            "Regression coefficients measure average change in one variable per unit change in the other. Use raw deviations or shift-of-origin totals.",
            "b_yx = [nΣxy − ΣxΣy] / [nΣx² − (Σx)²].",
            "Use b_yx for estimating Y from X; use b_xy for estimating X from Y."),
        TopicEntity(1102, 11, 2, "Lines of Regression & Prediction", DifficultyLevel.INTERMEDIATE,
            "Both regression lines ALWAYS pass through the mean point (x̄, ȳ). Plug given X into the Y-on-X line to estimate Y.",
            "Y − ȳ = b_yx(X − x̄)  and  X − x̄ = b_xy(Y − ȳ).",
            "If x̄=5, ȳ=10, b_yx=2 → Y − 10 = 2(X − 5) ⇒ Y = 2X."),
        TopicEntity(1103, 11, 3, "Correlation Coefficient & Identifying Lines", DifficultyLevel.BOARD,
            "Given two equations, assume one is Y on X and the other X on Y; check b_yx·b_xy ≤ 1. If > 1, swap your assumption! Solve them simultaneously to get (x̄, ȳ).",
            "r = ±√(b_yx · b_xy), taking the common sign of b_yx and b_xy.",
            "If b_yx = 0.8 and b_xy = 0.45 → r = +√0.36 = +0.6."),

        // Ch 12: Time Series
        TopicEntity(1201, 12, 1, "Components & Models of Time Series", DifficultyLevel.BEGINNER,
            "Time series combines Secular Trend (T), Seasonal Variation (S), Cyclical Variation (C), and Irregular Variation (I).",
            "Additive: Y = T+S+C+I; Multiplicative: Y = T×S×C×I.",
            "Festive retail spikes are Seasonal (S); recessions are Cyclical (C)."),
        TopicEntity(1202, 12, 2, "Moving Averages (3, 4 & 5 Yearly)", DifficultyLevel.INTERMEDIATE,
            "For odd periods (3 or 5), average goes directly against the middle year. For even period (4), compute 4-yearly totals then 2-period centered averages.",
            "Even-period moving averages require centering!",
            "Values 10, 20, 30 → 3-yr MA for middle year = (10+20+30)/3 = 20."),
        TopicEntity(1203, 12, 3, "Least Squares Straight-Line Trend", DifficultyLevel.BOARD,
            "Shift origin to the middle year so Σu = 0. Then a = Σy / n and b = Σuy / Σu². Trend line is y = a + bu.",
            "For even n years, use u = (year − mid) / 0.5 so u = −3, −1, +1, +3...",
            "With n=5, Σy=100, Σuy=40, Σu²=10 → a=20, b=4 → y = 20 + 4u."),

        // Ch 13: Index Numbers
        TopicEntity(1301, 13, 1, "Simple Aggregate & Weighted Basics", DifficultyLevel.BEGINNER,
            "Simple Aggregate Price Index compares sum of current prices to sum of base prices multiplied by 100. Base year index is always 100.",
            "P₀₁ = (Σp₁ / Σp₀) × 100.",
            "If Σp₀ = 200 and Σp₁ = 250 → P₀₁ = (250/200)×100 = 125."),
        TopicEntity(1302, 13, 2, "Laspeyres, Paasche & Fisher Indices", DifficultyLevel.BOARD,
            "Compute four columns: p₀q₀, p₁q₀, p₀q₁, p₁q₁. Laspeyres uses base weights (q₀); Paasche uses current weights (q₁); Fisher is their geometric mean.",
            "F = √(L × P) — Fisher's Ideal Index satisfies TRT & FRT.",
            "If L = 121 and P = 144 → F = √(121×144) = 11 × 12 = 132."),
        TopicEntity(1303, 13, 3, "Cost of Living Index (CLI)", DifficultyLevel.BOARD,
            "CLI measures impact of price changes on household budgets. Two methods: Aggregate Expenditure (same formula as Laspeyres) and Family Budget (ΣIW / ΣW).",
            "I = (p₁/p₀)×100 and W = p₀q₀.",
            "ΣIW = 15,000, ΣW = 100 → CLI = 150 (50% rise in cost of living)."),

        // Ch 14: Linear Programming
        TopicEntity(1401, 14, 1, "Formulating an LPP", DifficultyLevel.BEGINNER,
            "Identify decision variables x, y; write objective function Maximize/Minimize Z = ax + by; translate resource limits into ≤ or ≥ constraints; add x ≥ 0, y ≥ 0.",
            "≤ for available resources/budget; ≥ for minimum requirements.",
            "Profit ₹50 on A, ₹40 on B → Max Z = 50x + 40y."),
        TopicEntity(1402, 14, 2, "Graphical Method & Corner Points", DifficultyLevel.BOARD,
            "Plot boundary lines by putting x=0 and y=0. Test (0,0) to shade each half-plane. Find vertices of common feasible region and evaluate Z at every vertex.",
            "Pick the vertex giving largest Z (for Max) or smallest Z (for Min).",
            "Vertices (0,0),(4,0),(2,3),(0,4) for Z=3x+2y → Max at (2,3) & (4,0): Z=12."),

        // Ch 15: Assignment Problem & Sequencing
        TopicEntity(1501, 15, 1, "Hungarian Method (Assignment)", DifficultyLevel.BOARD,
            "1) Subtract row minima. 2) Subtract column minima. 3) Cover all zeros with minimum lines. If lines = n, assign one zero per row & column. Otherwise adjust by smallest uncovered element.",
            "For Maximization, subtract every entry from matrix max first.",
            "If row 1→C, row 2→A, row 3→B, sum original matrix entries at those positions."),
        TopicEntity(1502, 15, 2, "Johnson's Rule (n Jobs, 2 Machines)", DifficultyLevel.BOARD,
            "Find smallest processing time across M1 & M2. If on M1, schedule earliest open slot; if on M2, schedule latest open slot. Repeat, then compute In/Out table.",
            "Idle(M2) starts with first job's M1 time plus gaps where M2 finishes early.",
            "Total Elapsed Time = final Out time on Machine 2."),
        TopicEntity(1503, 15, 3, "3 Machines Reducible to 2", DifficultyLevel.BOARD,
            "Allowed ONLY if min(M1) ≥ max(M2) OR min(M3) ≥ max(M2). Create virtual machines G = M1 + M2 and H = M2 + M3, then apply Johnson's rule.",
            "Always verify the condition before forming G and H.",
            "Compute final In/Out times using original M1, M2, M3 times!"),

        // Ch 16: Probability Distributions
        TopicEntity(1601, 16, 1, "Discrete RV, PMF, E(X) & Var(X)", DifficultyLevel.BEGINNER,
            "For a valid PMF, every pᵢ ≥ 0 and Σpᵢ = 1. Expected value is the weighted mean E(X) = Σxᵢpᵢ; variance measures spread: E(X²) − [E(X)]².",
            "Standard Deviation SD(X) = √Var(X).",
            "P(X=0)=0.2, P(X=1)=0.5, P(X=2)=0.3 → E(X)=1.1, E(X²)=1.7, Var=0.49."),
        TopicEntity(1602, 16, 2, "Binomial Distribution", DifficultyLevel.INTERMEDIATE,
            "Used for fixed n independent Bernoulli trials with success probability p and q = 1 − p. P(X = x) = ⁿCₓ pˣ qⁿ⁻ˣ.",
            "Mean = np, Variance = npq (always Mean > Variance).",
            "n=4, p=1/2 → P(X=2) = ⁶⁄₁₆ = 3/8, Mean = 2, Var = 1."),
        TopicEntity(1603, 16, 3, "Poisson Distribution", DifficultyLevel.BOARD,
            "Models rare events over time/space when n is large and p is small. Parameter m = np. P(X = x) = (e⁻ᵐ · mˣ) / x!.",
            "Mean = m and Variance = m (both equal!).",
            "If m = 2: P(X = 0) = e⁻², P(X = 1) = 2e⁻².")
    )
}
