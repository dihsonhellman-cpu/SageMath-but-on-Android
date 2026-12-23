package com.sagecalc.app.domain
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

/**
 * Represents an exact mathematical value that can be:
 * - A fraction (kept exact, no floating point)
 * - A big integer (for large integer arithmetic)
 * - An arbitrary precision decimal (with user-configurable precision)
 * - A symbolic expression (π, e, i, sqrt(2), etc.)
 */
data class ExactValue(
    val fraction: Option<Fraction> = Option.none(),
    val bigInt: Option<BigInteger> = Option.none(),
    val decimal: Option<BigDecimal> = Option.none(),
    val symbolic: Option<String> = Option.none() // e.g. "π/2", "sqrt(2)", "e"
) : Comparable<ExactValue> {

    companion object {
        val Zero = ExactValue()
        val One = ExactValue(bigInt = Option.some(BigInteger.ONE))
        val NegativeOne = ExactValue(bigInt = Option.some(BigInteger.ONE.negate()))

        fun fromString(s: String): ExactValue {
            // Try fraction first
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
                    } catch (e: NumberFormatException) {
                        // fall through
                    }
                }
            }

            // Try big integer
            try {
                val bigInt = BigInteger(s.trim())
                return ExactValue(bigInt = Option.some(bigInt))
            } catch (e: NumberFormatException) {
                // fall through
            }

            // Try big decimal
            try {
                val decimal = BigDecimal(s.trim())
                return ExactValue(decimal = Option.some(decimal))
            } catch (e: NumberFormatException) {
                // fall through
            }

            // Try symbolic
            return ExactValue(symbolic = Option.some(s.trim()))
        }

        fun fromDouble(d: Double, precision: Int): ExactValue {
            val bigDecimal = BigDecimal(d).setScale(precision, RoundingMode.HALF_UP)
            return ExactValue(decimal = Option.some(bigDecimal))
        }
    }

    fun add(that: ExactValue): ExactValue {
        // If either has a fraction, use fraction arithmetic
        if (this.fraction.isDefined && that.fraction.isDefined) {
            val num = this.fraction.get.numerator * that.fraction.get.denominator +
                      that.fraction.get.numerator * this.fraction.get.denominator
            val den = this.fraction.get.denominator * that.fraction.get.denominator
            return ExactValue(fraction = Option.some(Fraction(num, den)))
        }

        if (this.fraction.isDefined) {
            val thatDecimal = that.decimal.orElse(BigDecimal(0)).bigDecimal
            val num = this.fraction.get.numerator * scala.math.pow(10, thatDecimal.scale - this.fraction.get.denominator.scale).toInt() +
                       thatDecimal.value * this.fraction.get.denominator
            // Simplified - let's use BigDecimal for mixed fraction/decimal
            val result = this.fraction.get.decimal + that.decimal.orElse(BigDecimal(0))
            return ExactValue(decimal = Option.some(result))
        }

        if (that.fraction.isDefined) {
            val thisDecimal = this.decimal.orElse(BigDecimal(0)).bigDecimal
            val result = that.fraction.get.decimal + this.decimal.orElse(BigDecimal(0))
            return ExactValue(decimal = Option.some(result))
        }

        // Both are decimal or bigInt
        val d1 = this.decimal.orElse(BigDecimal(this.bigInt.orElse(BigInteger.ZERO))).bigDecimal
        val d2 = that.decimal.orElse(BigDecimal(that.bigInt.orElse(BigInteger.ZERO))).bigDecimal
        val result = d1.add(d2)
        return ExactValue(decimal = Option.some(result))
    }

    fun subtract(that: ExactValue): ExactValue {
        val d1 = this.decimal.orElse(BigDecimal(this.bigInt.orElse(BigInteger.ZERO))).bigDecimal
        val d2 = that.decimal.orElse(BigDecimal(that.bigInt.orElse(BigInteger.ZERO))).bigDecimal
        val result = d1.subtract(d2)
        return ExactValue(decimal = Option.some(result))
    }

    fun multiply(that: ExactValue): ExactValue {
        // Fraction × Fraction
        if (this.fraction.isDefined && that.fraction.isDefined) {
            val num = this.fraction.get.numerator * that.fraction.get.numerator
            val den = this.fraction.get.denominator * that.fraction.get.denominator
            return ExactValue(fraction = Option.some(Fraction(num, den)))
        }

        // Fraction × Decimal
        if (this.fraction.isDefined) {
            val d = that.decimal.orElse(BigDecimal(0)).bigDecimal
            val num = this.fraction.get.numerator * d.value
            val den = this.fraction.get.denominator * scala.math.pow(10, d.scale).toInt()
            return ExactValue(fraction = Option.some(Fraction(num, den)))
        }

        if (that.fraction.isDefined) {
            val d = this.decimal.orElse(BigDecimal(0)).bigDecimal
            val num = that.fraction.get.numerator * d.value
            val den = that.fraction.get.denominator * scala.math.pow(10, d.scale).toInt()
            return ExactValue(fraction = Option.some(Fraction(num, den)))
        }

        // Decimal × Decimal
        val d1 = this.decimal.orElse(BigDecimal(this.bigInt.orElse(BigInteger.ZERO))).bigDecimal
        val d2 = that.decimal.orElse(BigDecimal(that.bigInt.orElse(BigInteger.ZERO))).bigDecimal
        val result = d1.multiply(d2)
        return ExactValue(decimal = Option.some(result))
    }

    fun divide(that: ExactValue): ExactValue {
        if (that.fraction.isDefined && that.fraction.get.numerator != 0 && that.fraction.get.denominator != 0) {
            if (this.fraction.isDefined) {
                // Fraction ÷ Fraction
                val num = this.fraction.get.numerator * that.fraction.get.denominator
                val den = this.fraction.get.denominator * that.fraction.get.numerator
                return ExactValue(fraction = Option.some(Fraction(num, den)))
            } else {
                // Decimal ÷ Fraction
                val d = this.decimal.orElse(BigDecimal(0)).bigDecimal
                val result = d.divide(that.fraction.get.decimal.orElse(BigDecimal(1)), 50, RoundingMode.HALF_UP)
                return ExactValue(decimal = Option.some(result))
            }
        }

        if (this.fraction.isDefined && this.fraction.get.numerator != 0) {
            val d = that.decimal.orElse(BigDecimal(1)).bigDecimal
            val result = this.fraction.get.decimal.divide(d, 50, RoundingMode.HALF_UP)
            return ExactValue(decimal = Option.some(result))
        }

        val d1 = this.decimal.orElse(BigDecimal(this.bigInt.orElse(BigInteger.ONE))).bigDecimal
        val d2 = that.decimal.orElse(BigDecimal(that.bigInt.orElse(BigInteger.ONE))).bigDecimal
        val result = d1.divide(d2, 50, RoundingMode.HALF_UP)
        return ExactValue(decimal = Option.some(result))
    }

    fun pow(exp: Int): ExactValue {
        if (exp == 0) return ExactValue.One
        if (this.bigInt.isDefined) {
            val base = this.bigInt.get
            if (exp > 0) {
                val result = (1 to exp).fold(BigInteger.ONE) { acc, _ => acc.multiply(base) }
                return ExactValue(bigInt = Option.some(result))
            }
        }
        // For non-integer exponents, use decimal
        val d = this.decimal.orElse(BigDecimal(this.bigInt.orElse(BigInteger.ONE))).bigDecimal
        val result = d.pow(exp)
        return ExactValue(decimal = Option.some(result))
    }

    override fun compareTo(other: ExactValue): Int {
        // Compare based on decimal values for simplicity
        val d1 = this.decimal.orElse(BigDecimal.ZERO)
        val d2 = other.decimal.orElse(BigDecimal.ZERO)
        return d1.compareTo(d2)
    }

    override fun toString(): String {
        return when {
            fraction.isDefined -> fraction.get.toString()
            bigInt.isDefined -> bigInt.get.toString()
            decimal.isDefined -> decimal.get.setScale(precision, RoundingMode.HALF_UP).toPlainString()
            symbolic.isDefined -> symbolic.get
            else -> "0"
        }
    }
}

/**
 * Simple fraction representation with exact arithmetic
 */
data class Fraction(
    val numerator: BigInteger,
    val denominator: BigInteger
) {
    require(denominator != BigInteger.ZERO) { "Denominator cannot be zero" }

    // Auto-reduce
    private val gcd = numerator.gcd(denominator)
    val reducedNum: BigInteger = numerator / gcd
    val reducedDen: BigInteger = denominator / gcd
    val decimal: BigDecimal get() = BigDecimal(numerator).divide(BigDecimal(denominator), 50, RoundingMode.HALF_UP)

    override fun toString(): String = if (denominator == BigInteger.ONE) numerator.toString() else "$numerator/$denominator"

    operator fun plus(that: Fraction): Fraction = Fraction(
        this.numerator * that.denominator + that.numerator * this.denominator,
        this.denominator * that.denominator
    )

    operator fun minus(that: Fraction): Fraction = Fraction(
        this.numerator * that.denominator - that.numerator * this.denominator,
        this.denominator * that.denominator
    )

    operator fun times(that: Fraction): Fraction = Fraction(
        this.numerator * that.numerator,
        this.denominator * that.denominator
    )

    operator fun div(that: Fraction): Fraction = Fraction(
        this.numerator * that.denominator,
        this.denominator * that.numerator
    )
}

/**
 * Option type for Kotlin (since we don't use Optional)
 */
enum class Option {
    some,
    none
}

object Option {
    fun some<T>(value: T): Option<T> = Option.some
    fun none<T>: Option<T> = Option.none

    fun get<T>(opt: Option<T>): T {
        return when (opt) {
            is Option.some -> value
            is Option.none -> throw IllegalStateException("Option is none")
        }
    }

    // Safe get with default
    fun getOrElse<T>(opt: Option<T>, default: T): T {
        return when (opt) {
            is Option.some -> value
            is Option.none -> default
        }
    }
}