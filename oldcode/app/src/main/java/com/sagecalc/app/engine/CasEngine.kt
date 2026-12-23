package com.sagecalc.app.engine
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import java.math.BigInteger
import java.math.BigDecimal

import com.sagecalc.app.domain.ExactValue

/**
 * Abstract interface for Computer Algebra Engine implementations.
 * Engines can be swapped (OfflineSympyEngine, SageCellEngine) without
 * affecting the UI or higher layers.
 */
abstract class CasEngine {

    /**
     * Evaluate a mathematical expression string.
     * @param expression The expression in Sage/Python/SymPy syntax
     * @return ExactValue result, or throws CalculationError on failure
     */
    abstract fun evaluate(expression: String): ExactValue

    /**
     * Simplify a mathematical expression.
     */
    abstract fun simplify(expression: String): ExactValue

    /**
     * Solve an equation for a variable.
     * @param equation Equation string, e.g. "x^2 - 4 = 0"
     * @param variable Variable to solve for
     */
    abstract fun solve(equation: String, variable: String): List<ExactValue>

    /**
     * Differentiate an expression.
     */
    abstract fun differentiate(expression: String, variable: String): ExactValue

    /**
     * Integrate an expression.
     */
    abstract fun integrate(expression: String, variable: String): ExactValue

    /**
     * Factor a polynomial or expression.
     */
    abstract fun factor(expression: String): ExactValue

    /**
     * Expand a mathematical expression.
     */
    abstract fun expand(expression: String): ExactValue

    /**
     * Get human-readable error information.
     */
    data class CalculationError(
        val message: String,
        val suggestion: String? = null,
        val rawError: Throwable? = null
    ) : Exception()
}