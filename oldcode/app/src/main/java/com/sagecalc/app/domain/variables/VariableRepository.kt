package com.sagecalc.app.domain.variables
import com.sagecalc.app.domain.Option

import com.sagecalc.app.domain.ExactValue

/**
 * Repository for persisting variables between CAS cells.
 * Variables survive across cell executions and are accessible
 * from any cell in the current session.
 */
class VariableRepository {
    private val variables = mutableMapOf<String, ExactValue>()

    /**
     * Define a variable with an exact value.
     */
    fun define(name: String, value: ExactValue) {
        variables[name] = value
    }

    /**
     * Get a variable's value, or throw if not defined.
     */
    fun get(name: String): ExactValue {
        return variables[name]
            ?.let { ExactValue.fromString(it.toString()) }
            ?: throw IllegalArgumentException("Variable '$name' is not defined")
    }

    /**
     * Check if a variable is defined.
     */
    fun exists(name: String): Boolean {
        return variables.containsKey(name)
    }

    /**
     * Undefine/remove a variable.
     */
    fun undefine(name: String) {
        variables.remove(name)
    }

    /**
     * Get all defined variable names.
     */
    fun getAllNames(): List<String> {
        return variables.keys.toList()
    }

    /**
     * Get all variables as key-value pairs.
     */
    fun getAll(): Map<String, ExactValue> {
        return variables
    }

    /**
     * Clear all variables (e.g., new notebook session).
     */
    fun clear() {
        variables.clear()
    }

    /**
     * Look up a variable, returning None if not defined.
     */
    fun getOption(name: String): Option<ExactValue> {
        return if (variables.containsKey(name)) {
            Option.some(get(name))
        } else {
            Option.none
        }
    }
}

/**
 * Companion with some pre-defined mathematical constants
 */
object VariableRepository {
    val Pi = ExactValue.symbolic("π")
    val E = ExactValue.symbolic("e")
    val Tau = ExactValue.symbolic("τ")
    val Phi = ExactValue.symbolic("φ")
    val Sqrt2 = ExactValue.symbolic("sqrt(2)")

    fun initSession(repo: VariableRepository) {
        repo.define("π", Pi)
        repo.define("e", E)
        repo.define("τ", ExactValue.symbolic("2*π"))
        repo.define("φ", Phi)
        repo.define("sqrt(2)", ExactValue.symbolic("sqrt(2)"))
        repo.define("catalan", ExactValue.symbolic("C"))
        repo.define("euler_gamma", ExactValue.symbolic("γ"))
    }
}