package garden.ephemeral.hex.testing

import io.kotest.property.Arb
import io.kotest.property.Shrinker
import io.kotest.property.arbitrary.FloatShrinker
import io.kotest.property.arbitrary.arbitrary
import jdk.incubator.vector.Float16 as JdkFloat16

private val numericEdgeCases: List<JdkFloat16> = listOf(
    one, -one,
    zero, -zero,
    JdkFloat16.MIN_VALUE, -JdkFloat16.MIN_VALUE,
)

private val nonFiniteEdgeCases: List<JdkFloat16> = listOf(
    JdkFloat16.POSITIVE_INFINITY, JdkFloat16.NEGATIVE_INFINITY,
    JdkFloat16.NaN,
)

private fun getNonFiniteEdgeCases(range: ClosedFloatingPointRange<JdkFloat16>, includeNonFiniteEdgeCases: Boolean) : List<JdkFloat16> {
    return if (includeNonFiniteEdgeCases) {
        if (range == -JdkFloat16.MAX_VALUE..JdkFloat16.MAX_VALUE) nonFiniteEdgeCases
        else if (range.start == -JdkFloat16.MAX_VALUE) nonFiniteEdgeCases.filter { it <= range.endInclusive }
        else if (range.endInclusive == JdkFloat16.MAX_VALUE) nonFiniteEdgeCases.filter { it >= range.start }
        else emptyList()
    } else emptyList()
}

object Float16Shrinker : Shrinker<JdkFloat16> {
    override fun shrink(value: JdkFloat16): List<JdkFloat16> =
        if (value == zero || !value.isFinite() || value.absoluteValue.compareTo(10 * JdkFloat16.MIN_VALUE))
            emptyList()
        else
            FloatShrinker.shrink(value.toFloat()).map(JdkFloat16::valueOf)
}

fun Arb.Companion.jdkFloat16(
    range: ClosedFloatingPointRange<JdkFloat16> = (-JdkFloat16.MAX_VALUE)..(JdkFloat16.MAX_VALUE),
    includeNonFiniteEdgeCases: Boolean = true,
): Arb<JdkFloat16> = arbitrary(
    edgecases = (numericEdgeCases.filter { it in range } +
            listOf(range.start, range.endInclusive)
            ).distinct() +
            getNonFiniteEdgeCases(range, includeNonFiniteEdgeCases),
    shrinker = Float16Shrinker
) {
    // Would use nextFloat, but it doesn't support passing the range. :(
    it.random.nextDouble(range.start.toDouble(), range.endInclusive.toDouble()).toJdkFloat16()
}
