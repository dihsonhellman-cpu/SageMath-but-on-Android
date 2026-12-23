package com.sagecalc.app.domain

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

data class ExactValue(
    val fraction: Option<Fraction> = Option.none(),
    val bigInt: Option<BigInteger> = Option.none(),
    val decimal: Option<BigDecimal> = Option.none(),
    val symbolic: Option<String> = Option.none()
) : Comparable<ExactValue> {

    companion object {
        val Zero = ExactValue()
        val One = ExactValue(bigInt = Option.some(BigInteger.ONE))
        val NegativeOne = ExactValue(bigInt = Option.some(BigInteger.ONE.negate()))

        fun fromString(s: String): ExactValue {
            if (s.contains("/")) {
                val parts = s.split("/")
                if (parts.size == 2) {
                    try {
                        val num = BigInteger(parts[0].trim())
                        val den = BigInteger(parts[1].trim())
                        if (den != BigInteger.ZERO) {
                            return ExactValue(
                                fraction = Option.some(Fraction(num, den)),
                                symbolic = Option.none()
                            )
                        }
                    } catch (e: NumberFormatException) {}
                }
            }
            try {
                val bigInt = BigInteger(s.trim())
                return ExactValue(bigInt = Option.some(bigInt))
            } catch (e: NumberFormatException) {}
            try {
                val decimal = BigDecimal(s.trim())
                return ExactValue(decimal = Option.some(decimal))
            } catch (e: NumberFormatException) {}
            return ExactValue(symbolic = Option.some(s.trim()))
        }

        fun fromDouble(d: Double, precision: Int): ExactValue {
            val bigDecimal = BigDecimal(d).setScale(precision, RoundingMode.HALF_UP)
            return ExactValue(decimal = Option.some(bigDecimal))
        }
    }

    operator fun plus(that: ExactValue): ExactValue {
        if (this.fraction.isDefined && that.fraction.isDefined) {
            val num = this.fraction.get.numerator * that.fraction.get.denominator +
                      that.fraction.get.numerator * this.fraction.get.denominator
            val den = this.fraction.get.denominator * that.fraction.get.denominator
            return ExactValue(fraction = Option.some(Fraction(num, den)))
        }
        val d1 = this.decimal.orElse(BigDecimal(this.bigInt.orElse(BigInteger.ZERO))).bigDecimal
        val d2 = that.decimal.orElse(BigDecimal(that.bigInt.orElse(BigInteger.ZERO))).bigDecimal
        return ExactValue(decimal = Option.some(d1.add(d2)))
    }

    operator fun minus(that: ExactValue): ExactValue {
        val d1 = this.decimal.orElse(BigDecimal(this.bigInt.orElse(BigInteger.ZERO))).bigDecimal
        val d2 = that.decimal.orElse(BigDecimal(that.bigInt.orElse(BigInteger.ZERO))).bigDecimal
        return ExactValue(decimal = Option.some(d1.subtract(d2)))
    }

    operator fun times(that: ExactValue): ExactValue {
        val d1 = this.decimal.orElse(BigDecimal(this.bigInt.orElse(BigInteger.ZERO))).bigDecimal
        val d2 = that.decimal.orElse(BigDecimal(that.bigInt.orElse(BigInteger.ZERO))).bigDecimal
        return ExactValue(decimal = Option.some(d1.multiply(d2)))
    }

    operator fun div(that: ExactValue): ExactValue {
        val d1 = this.decimal.orElse(BigDecimal(this.bigInt.orElse(BigInteger.ONE))).bigDecimal
        val d2 = that.decimal.orElse(BigDecimal(that.bigInt.orElse(BigInteger.ONE))).bigDecimal
        return ExactValue(decimal = Option.some(d1.divide(d2, 50, RoundingMode.HALF_UP)))
    }

    fun pow(exp: Int): ExactValue {
        if (exp == 0) return ExactValue.One
        if (this.bigInt.isDefined) {
            if (exp > 0) {
                val result = (1..exp).fold(BigInteger.ONE) { acc, _ -> acc.multiply(this.bigInt.get) }
                return ExactValue(bigInt = Option.some(result))
            }
        }
        val d = this.decimal.orElse(BigDecimal(this.bigInt.orElse(BigInteger.ONE))).bigDecimal
        return ExactValue(decimal = Option.some(d.pow(exp)))
    }

    fun bigInt.getOrNull(): BigInteger? = value

    override fun compareTo(other: ExactValue): Int {
        val d1 = this.decimal.orElse(BigDecimal.ZERO)
        val d2 = other.decimal.orElse(BigDecimal.ZERO)
        return d1.compareTo(d2)
    }

    override fun toString(): String {
        return when {
            fraction.isDefined -> fraction.get.toString()
            bigInt.isDefined -> bigInt.get.toString()
            decimal.isDefined -> decimal.get.setScale(50, RoundingMode.HALF_UP).toPlainString()
            symbolic.isDefined -> symbolic.get
            else -> "0"
        }
    }
}

data class Fraction(
    val numerator: BigInteger,
    val denominator: BigInteger
) {
    init { require(denominator != BigInteger.ZERO) { "Denominator cannot be zero" } }
    private val gcd = numerator.gcd(denominator)
    val reducedNum: BigInteger = numerator / gcd
    val reducedDen: BigInteger = denominator / gcd
    val decimal: BigDecimal get() = BigDecimal(numerator).divide(BigDecimal(denominator), 50, RoundingMode.HALF_UP)
    override fun toString(): String = if (denominator == BigInteger.ONE) numerator.toString() else "$numerator/$denominator"
}