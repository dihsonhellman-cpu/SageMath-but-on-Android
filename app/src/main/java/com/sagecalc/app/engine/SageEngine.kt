package com.sagecalc.app.engine

import com.sagecalc.app.domain.ExactValue
import com.sagecalc.app.domain.Option

import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform

/**
 * Offline SymPy engine backed by Chaquopy's embedded Python.
 * Calls the sagecalc.py module's evaluate() and converts the result.
 */
class SageEngine : CasEngine() {

    init {
        Python.start(AndroidPlatform(object : com.chaquo.python.android.AndroidPlatform.Listener() {
            override fun onCreate() {
            }

            override fun onStop() {
            }
        })))
    }

    private fun py(): com.chaquo.python.Python = Python.getInstance()

    override fun evaluate(expression: String): ExactValue {
        val pyCode = py.getModule("sagecalc")
        val func = pyCode.callAttr("evaluate")
        val result = func.callAttr(expression)
        val resultStr = result.toString()
        if (resultStr.startsWith("Error:")) {
            throw CalculationError(resultStr)
        }
        return ExactValue.fromString(resultStr.trim())
    }

    override fun simplify(expression: String): ExactValue {
        val pyCode = py.getModule("sagecalc")
        val result = pyCode.callAttr("simplify")(expression)
        return ExactValue.fromString(result.toString())
    }

    override fun factor(expression: String): ExactValue {
        val pyCode = py.getModule("sagecalc")
        val result = pyCode.callAttr("factor")(expression)
        return ExactValue.fromString(result.toString())
    }

    override fun differentiate(expression: String, variable: String): ExactValue {
        val pyCode = py.getModule("sagecalc")
        val result = pyCode.callAttr("diff")(expression, variable)
        return ExactValue.fromString(result.toString())
    }

    override fun integrate(expression: String, variable: String): ExactValue {
        val pyCode = py.getModule("sagecalc")
        val result = pyCode.callAttr("integrate")(expression, variable)
        return ExactValue.fromString(result.toString())
    }

    override fun solve(equation: String, variable: String): List<ExactValue> {
        throw CalculationError("Online solving requires network connection")
    }

    override fun expand(expression: String): ExactValue {
        val pyCode = py.getModule("sagecalc")
        val result = pyCode.callAttr("expand")(expression)
        return ExactValue.fromString(result.toString())
    }
}
