package garden.ephemeral.hex.interpreters.numbers.floats.types

import io.kotest.matchers.Matcher
import io.kotest.matchers.MatcherResult
import io.kotest.matchers.doubles.plusOrMinus

class ToleranceMatcher(
    expected: AbstractBinaryFloat<*, *>,
    tolerance: AbstractBinaryFloat<*, *>,
) : Matcher<AbstractBinaryFloat<*, *>?> {
    private val expectedDouble = expected.convertTo(targetType = Float64).toDouble()
    private val toleranceDouble = tolerance.convertTo(targetType = Float64).toDouble()
    private val delegate = expectedDouble plusOrMinus toleranceDouble

    override fun test(value: AbstractBinaryFloat<*, *>?): MatcherResult {
        val valueDouble = value?.convertTo(targetType = Float64)?.toDouble()
        return delegate.test(valueDouble)
    }
}

infix fun AbstractBinaryFloat<*, *>.plusOrMinus(tolerance: AbstractBinaryFloat<*, *>): ToleranceMatcher =
    ToleranceMatcher(expected = this, tolerance = tolerance)
