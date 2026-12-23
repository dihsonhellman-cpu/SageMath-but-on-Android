package com.sagecalc.app.engine

import com.sagecalc.app.domain.ExactValue
import com.sagecalc.app.domain.Option
import com.sagecalc.app.engine.CasEngine
import com.sagecalc.app.engine.CasEngine.CalculationError

import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform

/**
 * Offline SymPy engine backed by Chaquopy's embedded Python.
 * Calls SymPy directly (sympify / simplify) and converts results to ExactValue.
 * Python is expected to be started by MainActivity before evaluation runs.
 */
class SymPyEngine : CasEngine() {

    private val symbols: Map<String, Any> by lazy {
        val py = Python.getInstance()
        val sympy = py.getModule("sympy")
        val x = sympy.callAttr("symbols", "x y z t")
        val builtins = py.getBuiltins()
        val d = builtins.callAttr("dict")
        d.callAttr("__setitem__", "x", x[0])
        d.callAttr("__setitem__", "y", x[1])
        d.callAttr("__setitem__", "z", x[2])
        d.callAttr("__setitem__", "t", x[3])
        d.callAttr("__setitem__", "pi", sympy.pi)
        d.callAttr("__setitem__", "e", sympy.E)
        d.callAttr("__setitem__", "I", sympy.I)
        d.callAttr("__setitem__", "sqrt", sympy.sqrt)
        d
    }

    private fun eval(expr: String): String {
        val py = Python.getInstance()
        val parser = py.getModule("sympy.parsing.sympy_parser")
        val parsed = parser.callAttr("parse_expr", expr, symbols.value)
        val simplified = py.getModule("sympy").callAttr("simplify", parsed)
        return simplified.toString()
    }

    override fun evaluate(expression: String): ExactValue {
        val resultStr = try {
            eval(expression)
        } catch (e: Exception) {
            throw CalculationError("Evaluation failed: ${e.message}")
        }
        if (resultStr.startsWith("Error:")) {
            throw CalculationError(resultStr)
        }
        return ExactValue.fromString(resultStr.trim())
    }

    override fun simplify(expression: String): ExactValue {
        try {
            return ExactValue.fromString(eval(expression).trim())
        } catch (e: Exception) {
            throw CalculationError("Simplification failed: ${e.message}")
        }
    }

    override fun factor(expression: String): ExactValue {
        try {
            val py = Python.getInstance()
            val sympy = py.getModule("sympy")
            val parsed = sympy.callAttr("sympify", expression)
            val result = sympy.callAttr("factor", parsed)
            return ExactValue.fromString(result.toString())
        } catch (e: Exception) {
            throw CalculationError("Factoring failed: ${e.message}")
        }
    }

    override fun differentiate(expression: String, variable: String): ExactValue {
        try {
            val py = Python.getInstance()
            val sympy = py.getModule("sympy")
            val parsed = sympy.callAttr("sympify", expression)
            val result = sympy.callAttr("diff", parsed, variable)
            return ExactValue.fromString(result.toString())
        } catch (e: Exception) {
            throw CalculationError("Differentiation failed: ${e.message}")
        }
    }

    override fun integrate(expression: String, variable: String): ExactValue {
        try {
            val py = Python.getInstance()
            val sympy = py.getModule("sympy")
            val parsed = sympy.callAttr("sympify", expression)
            val result = sympy.callAttr("integrate", parsed, variable)
            return ExactValue.fromString(result.toString())
        } catch (e: Exception) {
            throw CalculationError("Integration failed: ${e.message}")
        }
    }

    override fun solve(equation: String, variable: String): List<ExactValue> {
        throw CalculationError("Equation solving not yet available offline")
    }

    override fun expand(expression: String): ExactValue {
        try {
            val py = Python.getInstance()
            val sympy = py.getModule("sympy")
            val parsed = sympy.callAttr("sympify", expression)
            val result = sympy.callAttr("expand", parsed)
            return ExactValue.fromString(result.toString())
        } catch (e: Exception) {
            throw CalculationError("Expansion failed: ${e.message}")
        }
    }
}