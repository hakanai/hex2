package garden.ephemeral.hex.testing

import garden.ephemeral.hex.testing.shouldBe
import io.kotest.matchers.Matcher
import io.kotest.matchers.MatcherResult
import io.kotest.matchers.doubles.exactlyByBits
import io.kotest.matchers.doubles.shouldNotBeExactly
import io.kotest.matchers.floats.exactlyByBits
import io.kotest.matchers.floats.shouldBeExactly
import io.kotest.matchers.shouldNotBe
import jdk.incubator.vector.Float16 as JdkFloat16

/**
 * Matcher performing the comparison by the raw bits.
 * Differs from [exactlyByBits] in that they _don't_ use the raw bits, despite their name.
 */
fun equalByRawBits(expected: Double): Matcher<Double> = Matcher { value: Double ->
    MatcherResult(
        passed = value.toRawBits() == expected.toRawBits(),
        failureMessageFn = { "$value is not equal to expected value $expected" },
        negatedFailureMessageFn = { "$value should not equal $expected" }
    )
}

/**
 * Matcher performing the comparison by the raw bits.
 * Differs from [exactlyByBits] in that they _don't_ use the raw bits, despite their name.
 */
fun equalByRawBits(expected: Float): Matcher<Float> = Matcher { value: Float ->
    MatcherResult(
        passed = value.toRawBits() == expected.toRawBits(),
        failureMessageFn = { "$value is not equal to expected value $expected" },
        negatedFailureMessageFn = { "$value should not equal $expected" }
    )
}

/**
 * Alternative to [shouldBeExactly] which uses the raw bits for the comparison.
 * It boggles the mind why kotest doesn't already do this, for that matcher.
 */
infix fun Double.shouldBePrecisely(other: Double): Double =
    this shouldBe equalByRawBits(expected = other)

/**
 * Alternative to [shouldNotBeExactly] which uses the raw bits for the comparison.
 * It boggles the mind why kotest doesn't already do this, for that matcher.
 */
infix fun Double.shouldNotBePrecisely(other: Double): Double =
    this shouldNotBe equalByRawBits(expected = other)

/**
 * Alternative to [shouldBeExactly] which uses the raw bits for the comparison.
 * It boggles the mind why kotest doesn't already do this, for that matcher.
 */
infix fun Float.shouldBePrecisely(other: Float): Float =
    this shouldBe equalByRawBits(expected = other)

/**
 * Alternative to [shouldNotBeExactly] which uses the raw bits for the comparison.
 * It boggles the mind why kotest doesn't already do this, for that matcher.
 */
infix fun Float.shouldNotBePrecisely(other: Float): Float =
    this shouldNotBe equalByRawBits(expected = other)
