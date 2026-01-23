package garden.ephemeral.hex.interpreters.numbers.floats.types

import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt16.Companion.wrap
import garden.ephemeral.hex.testing.annotation.Subject
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import kotlin.math.pow

@Subject(Float16::class)
class Float16Spec : FreeSpec({
    fun check(bits: UShort, expectedResult: Float) {
        Float16.fromBits(bits = bits.wrap()).toFloat() shouldBe expectedResult
    }

    "+1" {
        check(0x3c00U, 1.0f)
    }

    "-1" {
        check(0xbc00U, -1.0f)
    }

    "+1 + epsilon" {
        check(0x3c01U, 1.0f + 2.0f.pow(-10))
    }

    "+1 - epsilon" {
        check(0x3bffU, 1.0f - 2.0f.pow(-11))
    }

    "+2" {
        check(0x4000U, 2.0f)
    }

    "-2" {
        check(0xc000U, -2.0f)
    }

    "maximum half precision" {
        check(0x7bffU, 65504.0f)
    }

    "maximum positive normal" {
        // TODO: Failing:
        //          Expected :6.097555E-5f
        //          Actual   :0.0f
        check(0x0400U, 2.0f.pow(-14))
    }

    "maximum positive subnormal" {
        // TODO: Failing:
        //          Expected :5.9604645E-8f
        //          Actual   :0.0f
        check(0x03ffU, 2.0f.pow(-14) - 2.0f.pow(-24))
    }

    "minimum positive subnormal" {
        check(0x0001U, 2.0f.pow(-24))
    }

    "+0" {
        check(0x0000U, 0.0f)
    }

    "-0" {
        check(0x8000U, -0.0f)
    }

    "+infinity" {
        check(0x7c00U, Float.POSITIVE_INFINITY)
    }

    "-infinity" {
        check(0xfc00U, Float.NEGATIVE_INFINITY)
    }

    "1/3" {
        // one third, infinite expansion of 1.010101... x 2^(-2)
        check(0x3555U, Float.fromBits(0x3eaaa000))
    }

    "-1/3" {
        // one third, infinite expansion of 1.010101... x 2^(-2)
        check(0xb555U, Float.fromBits(0xbeaaa000U.toInt()))
    }
})
