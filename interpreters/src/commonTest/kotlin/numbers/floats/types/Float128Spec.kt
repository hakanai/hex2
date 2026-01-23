package garden.ephemeral.hex.interpreters.numbers.floats.types

import garden.ephemeral.hex.interpreters.numbers.integers.types.toUInt128
import garden.ephemeral.hex.testing.MIN_NORMAL
import garden.ephemeral.hex.testing.annotation.Subject
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

@Subject(Float128::class)
class Float128Spec : FreeSpec({
    fun stringToFloat128(value: String): Float128 {
        val cleanValue = value.replace(" ", "")
        require(cleanValue.length == 32) { "Expected 32 hex digits, got $cleanValue" }
        return Float128.fromBits(bits = cleanValue.toUInt128(radix = 16))
    }

    fun check(value: String, expectedDownCast: Double, expectedString: String?) {
        val float128 = stringToFloat128(value)

        // Can't use equality for comparison against NaN
        if (expectedDownCast.isNaN()) {
            float128.toDouble().isNaN() shouldBe true
        } else {
            float128.toDouble() shouldBe expectedDownCast
        }

        // TODO: Implement toString too, right now we only have the base 16 version
        // float128.toString() shouldBe expectedString
    }

    "1" {
        check(
            value = "3fff 0000 0000 0000 0000 0000 0000 0000",
            expectedDownCast = 1.0,
            expectedString = "1.0"
        )
    }

    "-1" {
        check(
            value = "bfff 0000 0000 0000 0000 0000 0000 0000",
            expectedDownCast = -1.0,
            expectedString = "-1.0"
        )
    }

    "2" {
        check(
            value = "4000 0000 0000 0000 0000 0000 0000 0000",
            expectedDownCast = 2.0,
            expectedString = "2.0"
        )
    }

    "-2" {
        check(
            value = "c000 0000 0000 0000 0000 0000 0000 0000",
            expectedDownCast = -2.0,
            expectedString = "-2.0"
        )
    }

    "rounding test" {
        check(
            // 5.12341234123412341234 = 0x4001 47E5 FCE0 617E 9ACB 05C9 DD05 E185
            //     0x400147E5FCE0617E9800000000000000
            value = "4001 47E5 FCE0 617E 9800 0000 0000 0000",
            // 5.123412341234124
            expectedDownCast = Double.fromBits(0x40147E5FCE0617EA),
            expectedString = "TODO 5.1234123412341234",
        )
    }

    "canonical NaN" {
        check(
            value = "7fff 8000 0000 0000 0000 0000 0000 0000",
            expectedDownCast = Double.NaN,
            expectedString = "NaN",
        )
    }

    "some other NaN" {
        check(
            value = "ffff 0000 0000 0000 0000 0000 0000 0001",
            expectedDownCast = Double.NaN,
            expectedString = "NaN",
        )
    }

    "+infinity" {
        check(
            value = "7fff 0000 0000 0000 0000 0000 0000 0000",
            expectedDownCast = Double.POSITIVE_INFINITY,
            expectedString = "\u221e"
        )
    }

    "-infinity" {
        check(
            value = "ffff 0000 0000 0000 0000 0000 0000 0000",
            expectedDownCast = Double.NEGATIVE_INFINITY,
            expectedString = "-\u221e"
        )
    }

    "max positive value" {
        check(
            value = "7ffe ffff ffff ffff ffff ffff ffff ffff",
            expectedDownCast = Double.POSITIVE_INFINITY,
            expectedString = "1.189731495357231765085759326628007E+4932"
        )
    }

    "max negative value" {
        check(
            value = "fffe ffff ffff ffff ffff ffff ffff ffff",
            expectedDownCast = Double.NEGATIVE_INFINITY,
            expectedString = "-1.189731495357231765085759326628007E+4932"
        )
    }

    "max double value" {
        // Max double is 7fef ffff ffff ffff
        // exponent = 0x7fe = 2046. Bias is 1023 so that is E+1023.
        // mantissa = 0xfffffffffffff
        // under 128-bit, exponent becomes 1023 + 16383 = 17406 = 0x43FE
        check(
            value = "43fe ffff ffff ffff f000 0000 0000 0000",
            expectedDownCast = Double.MAX_VALUE,
            expectedString = "1.797693134862315708145274237317044E+308"
        )
    }

    "max double value plus more than 0.5 ulp" {
        check(
            value = "43fe ffff ffff ffff f800 0000 0000 0000",
            expectedDownCast = Double.POSITIVE_INFINITY,
            expectedString = "TODO 1.189731495357231765085759326628007E+4932"
        )
    }

    "max double value plus less than 0.5 ulp" {
        check(
            value = "43fe ffff ffff ffff f080 0000 0000 0000",
            expectedDownCast = Double.MAX_VALUE,
            expectedString = "TODO 1.189731495357231765085759326628007E+4932"
        )
    }

    "over max double value" {
        // TODO: Decide whether to keep this test, now redundant with "max double value plus more than 0.5 ulp" above,
        //       but it has a verified correct expectedString value.
        check(
            value = "43ff 1000 0000 0000 0000 0000 0000 0000",
            expectedDownCast = Double.POSITIVE_INFINITY,
            expectedString = "1.910048955791210651962386765213339E+308"
        )
    }

    "max negative double value" {
        check(
            value = "c3fe ffff ffff ffff f000 0000 0000 0000",
            expectedDownCast = -Double.MAX_VALUE,
            expectedString = "-1.797693134862315708145274237317044E+308"
        )
    }

    "max negative double value minus more than 0.5 ulp" {
        check(
            value = "c3fe ffff ffff ffff f800 0000 0000 0000",
            expectedDownCast = Double.NEGATIVE_INFINITY,
            expectedString = "TODO -1.189731495357231765085759326628007E+4932"
        )
    }

    "max negative double value minus less than 0.5 ulp" {
        check(
            value = "c3fe ffff ffff ffff f080 0000 0000 0000",
            expectedDownCast = -Double.MAX_VALUE,
            expectedString = "TODO -1.189731495357231765085759326628007E+4932"
        )
    }

    "min double normal value" {
        // Min normalized double is 0x1.0p-1022 (2.2250738585072014E-308, 0x 0010 0000 0000 0000)
        // exponent = -1,022, so under 128-bit it becomes:
        // -1,022 + 16,383 = 15,361 = 0x3C01
        check(
            value = "3c01 0000 0000 0000 0000 0000 0000 0000",
            expectedDownCast = Double.MIN_NORMAL,
            expectedString = "2.225073858507201383090232717332404E-308"
        )
    }

    "min double value" {
        // Min double is 0x0.0000000000001p-1022 (4.9e-324, 0x 0000 0000 0000 0001)
        // Rewriting as 1.0P-1074
        // exponent = -1,074, so under 128-bit it becomes:
        // -1,074 + 16,383 = 15,309 = 0x3BCD
        check(
            value = "3bcd 0000 0000 0000 0000 0000 0000 0000",
            expectedDownCast = Double.MIN_VALUE,
            expectedString = "4.940656458412465441765687928682214E-324"
        )
    }

    "under min double value but just bit enough to still round up" {
        // I know this really looks like it should round down, but apparently
        // it is supposed to round up for this case, and you can verify that
        // native Double->Float conversion does the same thing.
        check(
            value = "3bcc 0000 0000 0000 0000 0000 0000 0001",
            expectedDownCast = Double.MIN_VALUE,
            expectedString = "2.470328229206232720882843964341107E-324"
        )
    }

    "under min double value by enough to underflow" {
        check(
            value = "3bcc 0000 0000 0000 0000 0000 0000 0000",
            expectedDownCast = 0.0,
            expectedString = "2.470328229206232720882843964341107E-324"
        )
    }

    "min normal value" {
        check(
            value = "0001 0000 0000 0000 0000 0000 0000 0000",
            expectedDownCast = 0.0,
            expectedString = "TODO ",
        )
    }

    "min subnormal value" {
        check(
            value = "0000 0000 0000 0000 0000 0000 0000 0001",
            expectedDownCast = 0.0,
            expectedString = "TODO ",
        )
    }

    "+0" {
        check(
            value = "0000 0000 0000 0000 0000 0000 0000 0000",
            expectedDownCast = 0.0,
            expectedString = "0.0"
        )
    }

    "-0" {
        check(
            value = "8000 0000 0000 0000 0000 0000 0000 0000",
            expectedDownCast = -0.0,
            expectedString = "-0.0"
        )
    }

    "1/3" {
        check(
            value = "3ffd 5555 5555 5555 5555 5555 5555 5555",
            expectedDownCast = 0.3333333333333333,
            expectedString = "0.3333333333333333333333333333333333"
        )
    }

    "-1/3" {
        check(
            value = "bffd 5555 5555 5555 5555 5555 5555 5555",
            expectedDownCast = -0.3333333333333333,
            expectedString = "-0.3333333333333333333333333333333333"
        )
    }

})
