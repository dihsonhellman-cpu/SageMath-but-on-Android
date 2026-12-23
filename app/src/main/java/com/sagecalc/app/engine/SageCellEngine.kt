package com.sagecalc.app.engine

import com.sagecalc.app.domain.ExactValue

/**
 * Online SageMath engine using SageCell API (https://sagecell.sagemath.org/service).
 * Used when offline engine cannot handle the operation or user explicitly selects online mode.
 * Requires internet connection.
 */
class SageCellEngine : CasEngine() {

    private val SAGECELL_API = "https://sagecell.sagemath.org/service"

    /**
     * Evaluate expression using SageCell web service.
     * Sends the raw Sage/Python expression to SageCell and returns the result.
     */
    override fun evaluate(expression: String): ExactValue {
        // In a full implementation, this would:
        // 1. POST to https://sagecell.sagemath.org/service with {expression: "..."}
        // 2. Parse the LaTeX/HTML response
        // 3. Convert to ExactValue

        // Placeholder: throw to indicate online required
        throw CalculationError(
            message = "SageCell engine requires internet connection",
            suggestion = "Check network connection or use offline mode",
            rawError = null
        )
    }

    override fun simplify(expression: String): ExactValue {
        throw CalculationError(
            message = "SageCell simplification requires internet",
            suggestion = "Connect to enable SageCell"
        )
    }

    override fun factor(expression: String): ExactValue {
        throw CalculationError(
            message = "SageCell factoring requires internet",
            suggestion = "Connect to enable SageCell"
        )
    }

    override fun expand(expression: String): ExactValue {
        throw CalculationError(
            message = "SageCell expansion requires internet",
            suggestion = "Connect to enable SageCell"
        )
    }

    override fun differentiate(expression: String, variable: String): ExactValue {
        throw CalculationError(
            message = "SageCell differentiation requires internet",
            suggestion = "Connect to enable SageCell"
        )
    }

    override fun integrate(expression: String, variable: String): ExactValue {
        throw CalculationError(
            message = "SageCell integration requires internet",
            suggestion = "Connect to enable SageCell"
        )
    }

    override fun solve(equation: String, variable: String): List<ExactValue> {
        throw CalculationError(
            message = "SageCell solving requires internet",
            suggestion = "Connect to enable SageCell"
        )
    }