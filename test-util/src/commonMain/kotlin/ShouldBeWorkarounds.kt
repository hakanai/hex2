package garden.ephemeral.hex.testing

import io.kotest.matchers.Matcher
import io.kotest.matchers.be
import io.kotest.matchers.should
import io.kotest.matchers.shouldNotBe

/**
 * Works around shouldBe not being able to return `this` elegantly,
 * by defining it similarly to [shouldNotBe], which I noticed didn't have
 * the same issue.
 *
 * @receiver the object to test.
 * @param any either an object to compare for equality, or a matcher.
 * @return `this`, for chaining.
 */
infix fun <T> T.shouldBe(any: Any?): T {
    @Suppress("UNCHECKED_CAST")
    when (any) {
        is Matcher<*> -> should(matcher = any as Matcher<T>)
        else -> this should be(expected = any)
    }
    return this
}
