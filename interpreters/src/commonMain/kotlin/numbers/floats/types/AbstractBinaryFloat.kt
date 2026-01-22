package garden.ephemeral.hex.interpreters.numbers.floats.types

import garden.ephemeral.hex.interpreters.numbers.floats.FloatingPoint
import garden.ephemeral.hex.interpreters.util.UnsignedInt

/**
 * Abstraction of arbitrary IEEE 754 floating point values.
 *
 * Implementation is generic, to support any type that you can create a
 * [BinaryFloatingPointFormat] for.
 *
 * @param type the format this value is in.
 * @param bits the packed bits of the value.
 * @param B the unsigned type of the same bit size, used to store the packed bits.
 */
abstract class AbstractBinaryFloat<F : AbstractBinaryFloat<F, B>, B : UnsignedInt<B>> internal constructor(
    private val type: BinaryFloatingPointCompanion<F, B>,
    protected val bits: B,
) : Comparable<AbstractBinaryFloat<*, *>>, FloatingPoint<B> {

    private val rawSign: B
        get() = type.sign.field.evaluate(bits)

    override val sign: Int
        get() = rawSign.toInt()

    private val rawExponent: B
        get() = type.exponent.field.evaluate(bits)

    override val exponent: Int
        get() = type.exponent.removeBias(rawExponent)

    override val mantissa: B
        get() = type.mantissa.field.evaluate(bits)

    override val kind: FloatingPoint.Kind
        get() = when (exponent) {
            type.exponent.overMax -> when (mantissa) {
                type.mantissa.min -> FloatingPoint.Kind.Infinity
                else -> FloatingPoint.Kind.NaN
            }

            type.exponent.underMin -> when (mantissa) {
                type.mantissa.min -> FloatingPoint.Kind.Zero
                else -> FloatingPoint.Kind.Subnormal
            }

            else -> FloatingPoint.Kind.Normal
        }

    internal fun <TF : AbstractBinaryFloat<TF, TB>, TB : UnsignedInt<TB>> convertTo(
        targetType: BinaryFloatingPointCompanion<TF, TB>,
    ): TF {
        return convertBetween(sourceType = type, targetType = targetType, value = this)
    }

    // Base 16 `toString` only for now, but it would be nice to have
    // a general solution to this one for arbitrary radix.
    override fun toString(): String = buildString {
        val kind = this@AbstractBinaryFloat.kind

        fun StringBuilder.appendNumeric() {
            // Numeric prefix
            append("0x")

            // Normal numbers will always have a 1. at the front, at least if we're matching Java's formatting.
            append(if (kind == FloatingPoint.Kind.Normal) "1." else "0.")

            val significand = this@AbstractBinaryFloat.mantissa.toString(radix = 16)
            append(significand.trimEnd('0').ifEmpty { "0" })

            // Exponent is in base 10 even though the rest of the number isn't
            append('p')
            append(if (kind == FloatingPoint.Kind.Normal) exponent else type.exponent.min)

            // Numeric suffix currently blank
        }

        // NaN is the only value that doesn't get a `-` sign even if it has the bit set.
        if (kind != FloatingPoint.Kind.NaN && sign != 0) {
            append("-")
        }

        when (kind) {
            FloatingPoint.Kind.Infinity -> append("Infinity")
            FloatingPoint.Kind.NaN -> append("NaN")
            // Zero would produce the right result even if it went to be formatted using the same logic
            // as subnormals, but 0.0 is relatively common and hard-coding it will run faster.
            FloatingPoint.Kind.Zero -> append("0x0.0p0")
            else -> appendNumeric()
        }
    }

    override fun compareTo(other: AbstractBinaryFloat<*, *>): Int {
        // Sorts NaN last
        val comp = (kind != FloatingPoint.Kind.NaN).compareTo(other.kind != FloatingPoint.Kind.NaN)
        if (comp != 0) {
            return comp
        }

        // TODO: Be a bit more conservative about upsizing these
        return convertTo(targetType = Float128).bits
            .compareTo(other.convertTo(targetType = Float128).bits)
    }
}
