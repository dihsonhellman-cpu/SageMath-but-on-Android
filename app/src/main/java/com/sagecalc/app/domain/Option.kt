package com.sagecalc.app.domain
import java.math.BigDecimal
data class Option<T>(val value: T? = null) {
 val get: T get() = value!!
 val isDefined: Boolean get() = value != null
 val isPresent: Boolean get() = value != null
 val isEmpty: Boolean get() = value == null
 val isNone: Boolean get() = value == null
 fun orElse(other: T): T = value ?: other
 fun orNull(): T? = value
 fun <R> map(f: (T) -> R): Option<R> = if (value == null) none() else some(f(value))
 fun <R> flatMap(f: (T) -> Option<R>): Option<R> = if (value == null) none() else f(value)
 fun filter(p: (T) -> Boolean): Option<T> = if (value != null && p(value)) this else none()
 fun ifPresent(f: (T) -> Unit) { value?.let(f) }
 companion object {
  fun <T> some(v: T): Option<T> = Option(v)
  fun <T> of(v: T): Option<T> = Option(v)
  fun <T> none(): Option<T> = Option(null)
  fun <T> empty(): Option<T> = Option(null)
 }
}
val BigDecimal.bigDecimal: BigDecimal get() = this
