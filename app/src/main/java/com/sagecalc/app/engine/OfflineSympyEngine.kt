package com.sagecalc.app.engine

import com.sagecalc.app.domain.ExactValue
import com.sagecalc.app.domain.Option
import com.sagecalc.app.domain.Fraction
import java.math.BigInteger
import java.math.BigDecimal

/**
 * Offline engine with basic exact arithmetic parsing.
 * Used as a fallback when Python is unavailable.
 */
class OfflineSympyEngine : CasEngine() {

    override fun evaluate(expression: String): ExactValue {
        val cleaned = expression.trim()
        if (cleaned.isEmpty()) {
            throw CalculationError("Cannot evaluate an empty expression")
        }
        // Simple binary operation parser: a+b, a-b, a*b, a/b, a^b, with parentheses
        val expr = parseExpression(cleaned)
        if (expr is BinaryOp) {
            val left = ExactValue.fromString(expr.left)
            val right = ExactValue.fromString(expr.right)
            return when (expr.op) {
                "+" -> left.add(right)
                "-" -> left.subtract(right)
                "*" -> left.multiply(right)
                "/" -> left.divide(right)
                "^" -> left.pow(right.bigInt.getOrNull()?.toInt() ?: 2)
            }
        }
        // Fallback: try number parsing, else symbolic
        return ExactValue.fromString(cleaned)
    }

    private sealed class Expr
    private class NumberExpr(val s: String) : Expr()
    private class BinaryOp(val op: String, val left: String, val right: String) : Expr()

    private fun parseExpression(expr: String): Expr? {
        // Find top-level operator outside parentheses
        var depth = 0
        for (i in expr.indices) {
            when (expr[i]) {
                '(' -> depth++
                ')' -> depth--
                else -> if (depth == 0 && expr[i] in "+-*/^") {
                    val left = expr.substring(0, i).trim()
                    val right = expr.substring(i + 1).trim()
                    if (left.isEmpty() || right.isEmpty()) return null
                    return BinaryOp(expr[i].toString(), left, right)
                }
            }
        }
        return null
    }

    override fun simplify(expression: String): ExactValue {
        return evaluate(expression)
    }

    override fun factor(expression: String): ExactValue {
        return evaluate(expression)
    }

    override fun differentiate(expression: String, variable: String): ExactValue {
        throw CalculationError("Differentiation is not available in offline mode")
    }

    override fun integrate(expression: String, variable: String): ExactValue {
        throw CalculationError("Integration is not available in offline mode")
    }

    override fun solve(equation: String, variable: String): List<ExactValue> {
        throw CalculationError("Equation solving is not available in offline mode")
    }

    override fun expand(expression: String): ExactValue {
        return evaluate(expression)
    }
}
