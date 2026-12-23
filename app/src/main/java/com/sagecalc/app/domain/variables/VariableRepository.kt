package com.sagecalc.app.domain.variables

import com.sagecalc.app.domain.Option
import com.sagecalc.app.domain.ExactValue

class VariableRepository {
    private val variables = mutableMapOf<String, ExactValue>()

    fun define(name: String, value: ExactValue) {
        variables[name] = value
    }

    fun get(name: String): ExactValue {
        return variables[name]
            ?.let { ExactValue.fromString(it.toString()) }
            ?: throw IllegalArgumentException("Variable '$name' is not defined")
    }

    fun exists(name: String): Boolean {
        return variables.containsKey(name)
    }

    fun undefine(name: String) {
        variables.remove(name)
    }

    fun getAllNames(): List<String> {
        return variables.keys.toList()
    }

    fun getAll(): Map<String, ExactValue> {
        return variables
    }

    fun clear() {
        variables.clear()
    }

    fun getOption(name: String): Option<ExactValue> {
        return if (variables.containsKey(name)) {
            Option.some(get(name))
        } else {
            Option.none
        }
    }
}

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