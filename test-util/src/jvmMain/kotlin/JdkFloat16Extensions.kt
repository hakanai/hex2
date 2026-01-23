package garden.ephemeral.hex.testing

import jdk.incubator.vector.Float16 as JdkFloat16

private class ClosedFloat16Range(start: JdkFloat16, endInclusive: JdkFloat16) : ClosedFloatingPointRange<JdkFloat16> {
    private val _start = start
    private val _endInclusive = endInclusive
    override val start: JdkFloat16 get() = _start
    override val endInclusive: JdkFloat16 get() = _endInclusive

    override fun lessThanOrEquals(a: JdkFloat16, b: JdkFloat16): Boolean = a <= b

    // We _are_ the range class, silly.
    @Suppress("ConvertTwoComparisonsToRangeCheck")
    override fun contains(value: JdkFloat16): Boolean = value >= _start && value <= _endInclusive
    override fun isEmpty(): Boolean = _start > _endInclusive

    override fun equals(other: Any?): Boolean {
        if (other === this) return true
        if (other !is ClosedFloat16Range) return false
        return (isEmpty() && other.isEmpty() || _start == other._start && _endInclusive == other._endInclusive)
    }

    override fun hashCode(): Int {
        return if (isEmpty()) -1 else 31 * _start.hashCode() + _endInclusive.hashCode()
    }

    override fun toString(): String = "$_start..$_endInclusive"
}

operator fun JdkFloat16.plus(other: JdkFloat16): JdkFloat16 = JdkFloat16.add(this, other)
operator fun JdkFloat16.minus(other: JdkFloat16): JdkFloat16 = JdkFloat16.subtract(this, other)
operator fun JdkFloat16.times(other: JdkFloat16): JdkFloat16 = JdkFloat16.multiply(this, other)
operator fun JdkFloat16.div(other: JdkFloat16): JdkFloat16 = JdkFloat16.divide(this, other)
operator fun JdkFloat16.unaryMinus(): JdkFloat16 = JdkFloat16.negate(this)
operator fun JdkFloat16.rangeTo(that: JdkFloat16): ClosedFloatingPointRange<JdkFloat16> =
    ClosedFloat16Range(start = this, endInclusive = that)

operator fun JdkFloat16.plus(other: Int): JdkFloat16 = JdkFloat16.add(this, other.toJdkFloat16())
operator fun JdkFloat16.minus(other: Int): JdkFloat16 = JdkFloat16.subtract(this, other.toJdkFloat16())
operator fun JdkFloat16.times(other: Int): JdkFloat16 = JdkFloat16.multiply(this, other.toJdkFloat16())
operator fun JdkFloat16.div(other: Int): JdkFloat16 = JdkFloat16.divide(this, other.toJdkFloat16())

operator fun Int.plus(other: JdkFloat16): JdkFloat16 = JdkFloat16.add(this.toJdkFloat16(), other)
operator fun Int.minus(other: JdkFloat16): JdkFloat16 = JdkFloat16.subtract(this.toJdkFloat16(), other)
operator fun Int.times(other: JdkFloat16): JdkFloat16 = JdkFloat16.multiply(this.toJdkFloat16(), other)
operator fun Int.div(other: JdkFloat16): JdkFloat16 = JdkFloat16.divide(this.toJdkFloat16(), other)

val JdkFloat16.absoluteValue: JdkFloat16 get() = JdkFloat16.abs(this)
fun JdkFloat16.isFinite(): Boolean = JdkFloat16.isFinite(this)
fun JdkFloat16.isInfinite(): Boolean = JdkFloat16.isInfinite(this)
fun JdkFloat16.isNaN(): Boolean = JdkFloat16.isNaN(this)

fun Int.toJdkFloat16(): JdkFloat16 = JdkFloat16.valueOf(this)
fun Float.toJdkFloat16(): JdkFloat16 = JdkFloat16.valueOf(this)
fun Double.toJdkFloat16(): JdkFloat16 = JdkFloat16.valueOf(this)

// Matching the Float and Double APIs. Sadly, we can't add a fromBits extension method on JdkFloat16 companion. :(
fun JdkFloat16.toBits() = JdkFloat16.float16ToShortBits(this)
fun JdkFloat16.toRawBits() = JdkFloat16.float16ToRawShortBits(this)

val one: JdkFloat16 = 1.toJdkFloat16()
val zero: JdkFloat16 = 0.toJdkFloat16()

