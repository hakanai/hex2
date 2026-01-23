package garden.ephemeral.hex.testing

import io.kotest.matchers.Matcher
import io.kotest.matchers.MatcherResult
import io.kotest.matchers.shouldNotBe
import jdk.incubator.vector.Float16 as JdkFloat16

/**
 * Additional overload for `equalByRawBits` for matching JDK `Float16`s.
 */
fun equalByRawBits(expected: JdkFloat16): Matcher<JdkFloat16> = Matcher { value: JdkFloat16 ->
    MatcherResult(
        passed = value.toRawBits() == expected.toRawBits(),
        failureMessageFn = { "$value is not equal to expected value $expected" },
        negatedFailureMessageFn = { "$value should not equal $expected" }
    )
}


/**
 * Additional overload for `shouldBePrecisely` for matching on JDK `Float16`s.
 */
infix fun JdkFloat16.shouldBePrecisely(other: JdkFloat16): JdkFloat16 =
    this shouldBe equalByRawBits(expected = other)

/**
 * Additional overload for `shouldNotBePrecisely` for matching on JDK `Float16`s.
 */
infix fun JdkFloat16.shouldNotBePrecisely(other: JdkFloat16): JdkFloat16 =
    this shouldNotBe equalByRawBits(expected = other)
