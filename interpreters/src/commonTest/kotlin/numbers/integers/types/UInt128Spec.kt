package garden.ephemeral.hex.interpreters.numbers.integers.types

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FreeSpec
import io.kotest.core.spec.style.scopes.FreeSpecContainerScope
import io.kotest.matchers.comparables.shouldBeEqualComparingTo
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.checkAll

class UInt128Spec : FreeSpec({
    val zero = UInt128.ZERO
    val one = UInt128.ONE
    val max = UInt128.MAX_VALUE
    val high1 = UInt128(high = 1u, low = 0u)
    val lowMax = UInt128(high = 0u, low = ULong.MAX_VALUE)

    "Conversion to and from hex string" - {
        data class HexStringExample(
            val value: UInt128,
            val string: String,
            val hexFormat: HexFormat = HexFormat.Default,
        )

        val validHexStringExamples = mapOf(
            "digit correctness" to mapOf(
                "trivial examples" to mapOf(
                    "zero" to HexStringExample(value = zero, string = "00000000000000000000000000000000"),
                    "one" to HexStringExample(value = one, string = "00000000000000000000000000000001"),
                    "base" to HexStringExample(value = 0x10.toUInt128(), string = "00000000000000000000000000000010"),
                    "max" to HexStringExample(value = max, string = "ffffffffffffffffffffffffffffffff"),
                ),
                "limb boundaries" to mapOf(
                    "largest value in low" to HexStringExample(
                        value = UInt128(high = 0u, low = 0xFFFFFFFFFFFFFFFFu),
                        string = "0000000000000000ffffffffffffffff"
                    ),
                    "one over largest value in low" to HexStringExample(
                        value = UInt128(high = 1u, low = 0u),
                        string = "00000000000000010000000000000000"
                    ),
                    "largest value in high" to HexStringExample(
                        value = UInt128(high = 0xFFFFFFFFFFFFFFFFu, low = 0u),
                        string = "ffffffffffffffff0000000000000000"
                    ),
                ),
                "some powers of 2" to mapOf(
                    "2^63" to HexStringExample(
                        value = UInt128.ONE shl 63,
                        string = "00000000000000008000000000000000"
                    ),
                    "2^127" to HexStringExample(
                        value = UInt128.ONE shl 127,
                        string = "80000000000000000000000000000000"
                    ),
                ),
                "some values where low has zeroes" to mapOf(
                    "at the end" to HexStringExample(
                        value = UInt128(high = 0x00000000FFFFFFFFu, low = 0x12345678ABCDEF00u),
                        string = "00000000ffffffff12345678abcdef00"
                    ),
                    "at the start" to HexStringExample(
                        value = UInt128(high = 0x0000000100000000u, low = 0x0000000000000001u),
                        string = "00000001000000000000000000000001"
                    ),
                ),
                "individual byte formatting checks" to (0..255).associate { i ->
                    "for $i" to HexStringExample(
                        value = UInt128(high = 0u, low = i.toULong()),
                        string = "000000000000000000000000000000" + i.toUByte().toHexString(),
                    )
                }
            ),
            "format options" to mapOf(
                "when upperCase is true" to HexStringExample(
                    value = 0xABCDEFu.toUInt128(),
                    string = "00000000000000000000000000ABCDEF",
                    hexFormat = HexFormat {
                        upperCase = true
                    }
                ),
                "when removeLeadingZeros is true" to HexStringExample(
                    value = 0x12345678u.toUInt128(),
                    string = "12345678",
                    hexFormat = HexFormat {
                        number {
                            minLength = 5
                            removeLeadingZeros = true
                        }
                    }
                ),
                "when minLength is specified" to mapOf(
                    "and removeLeadingZeros is false (the default)" to HexStringExample(
                        value = 0x12345678u.toUInt128(),
                        string = "00000000000000000000000012345678",
                        hexFormat = HexFormat {
                            number {
                                minLength = 9
                            }
                        }
                    ),
                    "and removeLeadingZeros is true" to mapOf(
                        "when value is shorter" to HexStringExample(
                            value = 0x123456u.toUInt128(),
                            string = "000123456", hexFormat = HexFormat {
                                number {
                                    minLength = 9
                                    removeLeadingZeros = true
                                }
                            }
                        ),
                        "when value is longer" to HexStringExample(
                            value = 0x12345678abcdefu.toUInt128(),
                            string = "12345678abcdef",
                            hexFormat = HexFormat {
                                number {
                                    minLength = 9
                                    removeLeadingZeros = true
                                }
                            }
                        ),
                    ),
                ),
                "when prefix is specified" to HexStringExample(
                    value = UInt128(0x89abcdefu, 0x0123456789abcdefu),
                    string = "0x89abcdef0123456789abcdef",
                    hexFormat = HexFormat {
                        number {
                            prefix = "0x"
                            minLength = 8
                            removeLeadingZeros = true
                        }
                    },
                ),
                "when suffix is specified" to HexStringExample(
                    value = UInt128(high = 0x89abcdefu, low = 0x0123456789abcdefu),
                    string = "89abcdef0123456789abcdef_foo",
                    hexFormat = HexFormat {
                        number {
                            suffix = "_foo"
                            minLength = 8
                            removeLeadingZeros = true
                        }
                    },
                ),
                "when prefix and suffix are specified" to HexStringExample(
                    value = UInt128(high = 0x89abcdefu, low = 0x0123456789abcdefu),
                    string = "foo_89abcdef0123456789abcdef_bar",
                    hexFormat = HexFormat {
                        number {
                            prefix = "foo_"
                            suffix = "_bar"
                            minLength = 8
                            removeLeadingZeros = true
                        }
                    },
                ),
            ),
        )

        suspend fun FreeSpecContainerScope.expand(examples: Map<*, *>, doCheck: (example: HexStringExample) -> Unit) {
            examples.forEach { (name, content) ->
                if (content is Map<*, *>) {
                    "$name" - {
                        expand(content, doCheck)
                    }
                } else {
                    val example = content as HexStringExample
                    "$name" {
                        doCheck(example)
                    }
                }
            }
        }

        "toHexString" - {
            expand(validHexStringExamples) { (value, string, hexFormat) ->
                value.toHexString(hexFormat) shouldBe string
            }
        }

        "hexToUInt128" - {
            expand(validHexStringExamples) { (value, string, hexFormat) ->
                string.hexToUInt128(hexFormat) shouldBe value
            }

            "quirky but valid input cases" - {
                "digits with the wrong case" {
                    "89ABCDEF0123456789ABCDEF".hexToUInt128() shouldBe
                            UInt128(high = 0x89abcdefu, low = 0x0123456789abcdefu)
                }
                "extra leading zeroes" {
                    "0000000000000000000000000FFFFFFFF".hexToUInt128() shouldBe
                            UInt128(high = 0u, low = 0xFFFFFFFFu)
                }
                "prefix with the wrong case" {
                    val hexFormat = HexFormat {
                        number {
                            prefix = "0x"
                        }
                    }
                    "0X89abcdef0123456789abcdef".hexToUInt128(hexFormat) shouldBe
                            UInt128(high = 0x89abcdefu, low = 0x0123456789abcdefu)
                }
                "suffix with the wrong case" {
                    val hexFormat = HexFormat {
                        number {
                            suffix = "U"
                        }
                    }
                    "89abcdef0123456789abcdefu".hexToUInt128(hexFormat) shouldBe
                            UInt128(high = 0x89abcdefu, low = 0x0123456789abcdefu)
                }
            }

            "invalid input cases" - {
                "empty string" {
                    shouldThrow<IllegalArgumentException> { "".hexToUInt128() }
                }
                "non-hex digit" {
                    shouldThrow<IllegalArgumentException> { "gg".hexToUInt128() }
                }
                "prefix not required but present" {
                    shouldThrow<IllegalArgumentException> { "0xff".hexToUInt128() }
                }
                "prefix required but missing" {
                    val hexFormat = HexFormat {
                        number {
                            prefix = "0x"
                        }
                    }
                    shouldThrow<IllegalArgumentException> { "12345678".hexToUInt128(hexFormat) }
                }
                "suffix not required but present" {
                    shouldThrow<IllegalArgumentException> { "ffu".hexToUInt128() }
                }
                "suffix required but missing" {
                    val hexFormat = HexFormat {
                        number {
                            suffix = "u"
                        }
                    }
                    shouldThrow<IllegalArgumentException> { "12345678".hexToUInt128(hexFormat) }
                }
                "nothing between prefix and suffix" - {
                    val hexFormat = HexFormat {
                        number {
                            prefix = "0x"
                            suffix = "u"
                        }
                    }
                    shouldThrow<IllegalArgumentException> { "0xu".hexToUInt128(hexFormat) }
                }
                "too many hex digits" - {
                    shouldThrow<IllegalArgumentException> { "100000000000000000000000000000000".hexToUInt128() }
                }
            }
        }

        "properties" - {
            "round tripping to and from hex string" {
                checkAll(iterations = 20_000, Arb.uint128()) { value ->
                    val string = value.toHexString()
                    string.hexToUInt128() shouldBe value
                }
            }
        }
    }

    "Conversion to and from string" - {
        data class StringExample(
            val value: UInt128,
            val string: String,
            val radix: Int = 10,
        )

        val validStringExamples = mapOf(
            "digit correctness" to mapOf(
                "trivial examples" to mapOf(
                    "zero" to StringExample(value = zero, string = "0"),
                    "one" to StringExample(value = one, string = "1"),
                    "base" to StringExample(value = 10UL.toUInt128(), string = "10"),
                ),
                "limb boundaries" to mapOf(
                    "largest value in low" to StringExample(value = lowMax, string = "18446744073709551615"),
                    "one over largest value in low" to StringExample(value = high1, string = "18446744073709551616"),
                    "largest value in high" to StringExample(
                        value = UInt128(high = ULong.MAX_VALUE, low = 0U),
                        string = "340282366920938463444927863358058659840",
                    ),
                    "largest value" to StringExample(value = max, string = "340282366920938463463374607431768211455"),
                ),
                "larger examples" to mapOf(
                    "a known round number in base 10" to StringExample(
                        value = UInt128(high = 271050543UL, low = 2238994010196672512UL),
                        string = "5000000000000000000000000000",
                    ),
                    "a known round number in base 7" to StringExample(
                        value = UInt128(high = 299355720UL, low = 17378547336641652485UL),
                        string = "500000000000000000000000000000000",
                        radix = 7,
                    ),
                )
            ),
        )

        suspend fun FreeSpecContainerScope.expand(examples: Map<*, *>, doCheck: (example: StringExample) -> Unit) {
            examples.forEach { (name, content) ->
                if (content is Map<*, *>) {
                    "$name" - {
                        expand(content, doCheck)
                    }
                } else {
                    val example = content as StringExample
                    "$name" {
                        doCheck(example)
                    }
                }
            }
        }

        "toString" - {
            expand(validStringExamples) { (value, string, radix) ->
                value.toString(radix = radix) shouldBe string
            }
        }
        "String.toUInt128" - {
            expand(validStringExamples) { (value, string, radix) ->
                string.toUInt128(radix = radix) shouldBe value
            }
        }
        "String.toUInt128OrNull" - {
            "invalid cases" - {
                "not digits" {
                    "fish".toUInt128OrNull() shouldBe null
                }
                "negative value" - {
                    "-23".toUInt128OrNull() shouldBe null
                }
            }
        }

        "properties" - {
            "round tripping to and from string" {
                checkAll(iterations = 20_000, Arb.uint128(), Arb.int(2..36)) { value, radix ->
                    val string = value.toString(radix)
                    string.toUInt128(radix = radix) shouldBe value
                }
            }
        }
    }

    "Arithmetic" - {
        "addition" - {
            "explicit cases" - {
                "trivial cases" - {
                    "zero plus zero is zero" { (zero + zero) shouldBe zero }
                    "one plus zero is one" { (zero + one) shouldBe one }
                    "zero plus one is one" { (one + zero) shouldBe one }
                }
                "simple cases" - {
                    "one plus one is two" { (one + one) shouldBe 2.toUInt128() }
                }
                "single limb carry" - {
                    "to low zero" {
                        (lowMax + one) shouldBe high1
                    }
                    "to much further" {
                        (lowMax + lowMax) shouldBe UInt128(high = 1u, low = ULong.MAX_VALUE - 1u)
                    }
                }
                "carry into non-zero high limb" {
                    UInt128(high = 5u, low = ULong.MAX_VALUE) + one shouldBe UInt128(high = 6u, low = 0u)
                }
                "full wraparound" - {
                    "to zero" {
                        (max + one) shouldBe zero
                    }
                    "to much further" {
                        (max + max) shouldBe UInt128(high = ULong.MAX_VALUE, low = ULong.MAX_VALUE - 1u)
                    }
                }
            }

            "properties" - {
                "additive identity: 0 + a = a + 0 = a" {
                    checkAll(iterations = 20_000, Arb.uint128()) { a ->
                        (a + zero) shouldBe a
                        (zero + a) shouldBe a
                    }
                }
                "commutative: a + b = b + a" {
                    checkAll(iterations = 20_000, Arb.uint128(), Arb.uint128()) { a, b ->
                        (a + b) shouldBe (b + a)
                    }
                }
                "associative: (a + b) + c = a + (b + c)" {
                    checkAll(iterations = 20_000, Arb.uint128(), Arb.uint128(), Arb.uint128()) { a, b, c ->
                        ((a + b) + c) shouldBe (a + (b + c))
                    }
                }
            }
        }

        "subtraction" - {
            "explicit cases" - {
                "trivial cases" - {
                    "one minus one is zero" { (one - one) shouldBe zero }
                    "max minus max is zero" { (max - max) shouldBe zero }
                }
                "borrow from high limb" - {
                    "when high is one" {
                        (high1 - one) shouldBe lowMax
                    }
                    "some other value" {
                        (UInt128(high = 5U, low = 0U) - one) shouldBe UInt128(high = 4U, low = ULong.MAX_VALUE)
                    }
                }
                "full underflow" {
                    (zero - one) shouldBe max
                }
            }

            "properties" - {
                "additive identity: a - 0 = a" {
                    checkAll(iterations = 20_000, Arb.uint128()) { a ->
                        (a - zero) shouldBe a
                    }
                }
                "consistency with addition: when a + b = c, c - a = b" {
                    checkAll(iterations = 20_000, Arb.uint128(), Arb.uint128()) { a, b ->
                        val c = a + b
                        (c - a) shouldBe b
                    }
                }
            }
        }

        "multiplication" - {
            "explicit cases" - {
                "trivial cases" - {
                    "anything times 0 is 0" {
                        (max * zero) shouldBe zero
                    }
                    "anything time 1 is itself" {
                        listOf(max, high1, lowMax).forEach { x ->
                            (x * one) shouldBe x
                        }
                    }
                    "1 times anything is the thing" {
                        listOf(max, high1, lowMax).forEach { x ->
                            (one * x) shouldBe x
                        }
                    }
                }
                "low-limb overflow only" {
                    (lowMax * UInt128(high = 0U, low = 2U)) shouldBe UInt128(high = 1U, low = ULong.MAX_VALUE - 1U)
                }
                "cross-term only" {
                    (high1 * UInt128(high = 0U, low = 2U)) shouldBe UInt128(high = 2U, low = 0U)
                }
                "mixed limbs" {
                    (UInt128(high = 1U, low = 1U) * UInt128(high = 1U, low = 1U)) shouldBe UInt128(high = 2U, low = 1U)
                }
                "discarded high times high" - {
                    "for 1" {
                        (high1 * high1) shouldBe zero
                    }
                    "for other values" {
                        (UInt128(high = 2U, low = 0U) * UInt128(high = 3U, low = 0U)) shouldBe zero
                    }
                }
                "full wrap" {
                    (max * max) shouldBe one
                }
            }

            "properties" - {
                "multiplicative identity: (a)(1) = 1a = a" {
                    checkAll(iterations = 20_000, Arb.uint128()) { a ->
                        (a * one) shouldBe a
                        (one * a) shouldBe a
                    }
                }
                "distributive over addition: a(b + c) = ab + ac, (a + b)c = ac + bc" {
                    checkAll(iterations = 20_000, Arb.uint128(), Arb.uint128(), Arb.uint128()) { a, b, c ->
                        (a * (b + c)) shouldBe (a * b + a * c)
                        ((a + b) * c) shouldBe (a * c + b * c)
                    }
                }
            }
        }

        "division" - {
            "explicit cases" - {
                "identity and trivial cases" - {
                    "1 / 1 = 1" { (one / one) shouldBe one }
                    "1 % 1 = 0" { (one % one) shouldBe zero }
                    "0 / 1 = 0" { (zero / one) shouldBe zero }
                    "0 % 1 = 0" { (zero % one) shouldBe zero }
                }
                "power of 2 divisors" - {
                    listOf(0, 63, 64, 127).forEach { k ->
                        "2^k for k = $k" - {
                            val divisor = one shl k

                            "when dividend = divisor" {
                                divisor.divRem(divisor) shouldBe Pair(one, zero)
                            }
                            if (k != 0) {
                                "when dividend < divisor" {
                                    val dividend = divisor - one
                                    dividend.divRem(divisor) shouldBe Pair(zero, dividend)
                                }
                                "when dividend > divisor" {
                                    val dividend = divisor + one
                                    dividend.divRem(divisor) shouldBe Pair(one, one)
                                }
                            }
                            if (k != 127) {
                                "when dividend = divisor x n" {
                                    val dividend = divisor * 5UL.toUInt128()
                                    dividend.divRem(divisor) shouldBe Pair(5UL.toUInt128(), zero)
                                }
                                if (k != 0) {
                                    "when dividend = divisor x n - 1" {
                                        val dividend = divisor * 5UL.toUInt128() - one
                                        dividend.divRem(divisor) shouldBe Pair(4UL.toUInt128(), divisor - one)
                                    }
                                    "when dividend = divisor x n + 1" {
                                        val dividend = divisor * 5UL.toUInt128() + one
                                        dividend.divRem(divisor) shouldBe Pair(5UL.toUInt128(), one)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            "invalid cases" - {
                "0 / 0" { shouldThrow<ArithmeticException> { zero / zero } }
                "anything / 0" { shouldThrow<ArithmeticException> { one / zero } }
            }

            "properties" - {
                "multiplicative identity: a / 1 = a" {
                    checkAll(iterations = 20_000, Arb.uint128()) { a ->
                        val (q, r) = a.divRem(one)
                        q shouldBe a
                        r shouldBe zero
                    }
                }
                "consistency with multiplication: when a / b = q rem r, bq + r = a and r < b" {
                    checkAll(iterations = 20_000, Arb.uint128(), Arb.uint128().nonZero()) { a, b ->
                        val (q, r) = a.divRem(b)
                        (b * q + r) shouldBe a
                        r shouldBeLessThan b
                    }
                }
            }
        }

        "a few operations at once" {
            (UInt128(high = 1U, low = ULong.MAX_VALUE) * UInt128(high = 1U, low = ULong.MAX_VALUE)) shouldBe
                    UInt128(high = ULong.MAX_VALUE - 3U, low = 1U)
        }
    }

    "Bit arithmetic" - {
        "shifts" - {
            "explicit cases" - {
                "trivial case" {
                    (UInt128.ONE shl 0) shouldBe UInt128.ONE
                }
                "high bits are ignored" {
                    (UInt128.ONE shl 128) shouldBe UInt128.ONE
                }

                "shift bit left to next lowest bit of low" {
                    (UInt128.ONE shl 1) shouldBe UInt128(high = 0U, low = 2U)
                }
                "shift bit left to highest bit of low" {
                    (UInt128.ONE shl 63) shouldBe UInt128(high = 0U, low = 1UL shl 63)
                }
                "shift bit left to lowest bit of high" {
                    (UInt128.ONE shl 64) shouldBe high1
                }
                "shift bit left to next lowest bit of high" {
                    (UInt128.ONE shl 65) shouldBe UInt128(high = 2U, low = 0U)
                }

                "shift bit right from lowest bit of high to lowest bit of low" {
                    (high1 shr 64) shouldBe UInt128.ONE
                }
                "shift bit right from lowest bit of high to next lowest bit of low" {
                    (high1 shr 63) shouldBe UInt128(high = 0U, low = 2U)
                }
                "shift bit right from highest bit of high to next highest bit" {
                    (UInt128(high = 1UL shl 63, low = 0U) shr 1) shouldBe
                            UInt128(high = 1UL shl 62, low = 0U)
                }

                "shift left wipeout" {
                    // 128 is interpreted as 0 so we do it in two steps
                    ((max shl 68) shl 60) shouldBe zero
                }
                "shift right wipeout" {
                    // 128 is interpreted as 0 so we do it in two steps
                    ((max shr 78) shr 50) shouldBe zero
                }
            }

            "properties" - {
                "if a << b = c, then c >> b = a" {
                    checkAll(iterations = 20_000, Arb.uint128(), Arb.int(0..127)) { aRaw, k ->
                        val mask = (one shl (128 - k)) - one
                        val a = aRaw and mask
                        val c = a shl k
                        (c shr k) shouldBe a
                    }
                }
            }
        }

        "boolean operations" - {
            "properties" - {
                "a and 0 = 0 and a = 0" {
                    checkAll(iterations = 20_000, Arb.uint128()) { a ->
                        (a and zero) shouldBe zero
                        (zero and a) shouldBe zero
                    }
                }
                "a and a = a" {
                    checkAll(iterations = 20_000, Arb.uint128()) { a ->
                        (a and a) shouldBe a
                    }
                }

                "a or 0 = 0 or a = a" {
                    checkAll(iterations = 20_000, Arb.uint128()) { a ->
                        (a or zero) shouldBe a
                        (zero or a) shouldBe a
                    }
                }
                "a or a = a" {
                    checkAll(iterations = 20_000, Arb.uint128()) { a ->
                        (a or a) shouldBe a
                    }
                }

                "a xor 0 = 0 xor a = a" {
                    checkAll(iterations = 20_000, Arb.uint128()) { a ->
                        (a xor zero) shouldBe a
                        (zero xor a) shouldBe a
                    }
                }
                "a xor a = 0" {
                    checkAll(iterations = 20_000, Arb.uint128()) { a ->
                        (a xor a) shouldBe zero
                    }
                }

                "a and b or a and c = a and (b or c)" {
                    checkAll(iterations = 20_000, Arb.uint128(), Arb.uint128(), Arb.uint128()) { a, b, c ->
                        ((a and b) or (a and c)) shouldBe (a and (b or c))
                    }
                }
            }

            "or with all bits gives all bits" {
                (max or zero) shouldBe max
            }

            "xor with self gives zero" {
                (max xor max) shouldBe zero
            }
        }
    }

    "Comparison" - {
        "simple cases" - {
            "zero is less than one" {
                zero shouldBeLessThan one
            }
            "one is less than high1" {
                one shouldBeLessThan high1
            }
            "high1 is greater than lowMax" {
                high1 shouldBeGreaterThan lowMax
            }
            "max is equal to itself" {
                max shouldBeEqualComparingTo max
            }
        }
    }
})