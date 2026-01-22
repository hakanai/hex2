package garden.ephemeral.hex.interpreters.numbers.floats.types

import garden.ephemeral.hex.interpreters.numbers.floats.FloatingPoint
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt128
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt32
import garden.ephemeral.hex.interpreters.numbers.integers.types.uint128
import garden.ephemeral.hex.interpreters.util.UnsignedInt
import io.kotest.core.spec.style.FreeSpec
import io.kotest.core.spec.style.scopes.FreeSpecContainerScope
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.checkAll
import kotlin.math.max
import kotlin.math.min

class FloatingPointTypesSpec : FreeSpec({

    val allFormats = listOf(Float16, Float32, Float64, Float128)

    fun epsilon(
        sourceFormat: BinaryFloatingPointCompanion<*, *>,
        targetFormat: BinaryFloatingPointCompanion<*, *>,
    ): AbstractBinaryFloat<*, *> = if (sourceFormat.EPSILON > targetFormat.EPSILON) {
        sourceFormat.EPSILON
    } else {
        targetFormat.EPSILON
    }

    "type" - {
        allFormats.forEach { format ->
            "for $format" - {
                mapOf(
                    Pair(format.POSITIVE_ZERO, FloatingPoint.Kind.Zero),
                    Pair(format.NEGATIVE_ZERO, FloatingPoint.Kind.Zero),
                    Pair(format.POSITIVE_INFINITY, FloatingPoint.Kind.Infinity),
                    Pair(format.NEGATIVE_INFINITY, FloatingPoint.Kind.Infinity),
                    Pair(format.CANONICAL_NAN, FloatingPoint.Kind.NaN),
                    Pair(format.MIN_NORMAL, FloatingPoint.Kind.Normal),
                    Pair(format.MIN_VALUE, FloatingPoint.Kind.Subnormal),
                ).forEach { (value, expectedType) ->
                    "$value should be $expectedType" {
                        value.kind shouldBe expectedType
                    }
                }
            }
        }
    }


    fun <SB : UnsignedInt<SB>, TB : UnsignedInt<TB>> roundMantissa(
        mantissaIn: SB,
        shift: Int,
        sourceFormat: BinaryFloatingPointCompanion<*, SB>,
        targetFormat: BinaryFloatingPointCompanion<*, TB>,
    ): TB {
        if (shift <= 0) {
            return targetFormat.bitsType.fromValue(mantissaIn)
        }
        val mask = (sourceFormat.bitsType.ONE shl shift) - sourceFormat.bitsType.ONE
        val highBit = sourceFormat.bitsType.ONE shl (shift - 1)
        val lowBits = mask xor highBit
        var mantissa = mantissaIn shr shift
        val discarded = mantissaIn and mask
        if ((discarded and highBit) != sourceFormat.bitsType.ZERO) {
            if ((discarded and lowBits) != sourceFormat.bitsType.ZERO ||
                (mantissa and sourceFormat.bitsType.ONE) != sourceFormat.bitsType.ZERO) {
                mantissa += sourceFormat.bitsType.ONE
            }
        }
        return targetFormat.bitsType.fromValue(mantissa)
    }

    "convertTo" - {
        "explicit cases" - {
            "subnormal float32 to float16" {
                println("*** start the test we care about")
                val normalAsFloat32 = Float32.newValue(sign = 0, exponent = Float16.exponent.underMin, mantissa = UInt32.ZERO)
                val converted = normalAsFloat32.convertTo(targetType = Float16)
                converted.kind shouldBe FloatingPoint.Kind.Subnormal
                converted.sign shouldBe 0
                converted.exponent shouldBe Float16.exponent.underMin
                converted.mantissa shouldBe 0x200U
            }
        }

        allFormats.forEach { sourceFormat ->
            (allFormats - sourceFormat).forEach { targetFormat ->
                "converting between $sourceFormat and $targetFormat" - {

                    // I want to inline this function, but currently the generics it declares are making the code compile.
                    suspend fun <F : AbstractBinaryFloat<F, B>, B : UnsignedInt<B>, RF : AbstractBinaryFloat<RF, RB>, RB : UnsignedInt<RB>> FreeSpecContainerScope.conversionSpecs(
                        sourceFormat: BinaryFloatingPointCompanion<F, B>,
                        targetFormat: BinaryFloatingPointCompanion<RF, RB>,
                    ) {
                        // --- 1. Special values ---
                        mapOf(
                            "+0" to Pair(sourceFormat.POSITIVE_ZERO, targetFormat.POSITIVE_ZERO),
                            "-0" to Pair(sourceFormat.NEGATIVE_ZERO, targetFormat.NEGATIVE_ZERO),
                            "+Inf" to Pair(sourceFormat.POSITIVE_INFINITY, targetFormat.POSITIVE_INFINITY),
                            "-Inf" to Pair(sourceFormat.NEGATIVE_INFINITY, targetFormat.NEGATIVE_INFINITY),
                            "NaN" to Pair(sourceFormat.CANONICAL_NAN, targetFormat.CANONICAL_NAN),
                        ).forEach { (name, pair) ->
                            // Sucks how we can't put this pattern match directly in the params above :(
                            val (source, expectedResult) = pair

                            "$name ($source)" {
                                val converted = source.convertTo(targetFormat)
                                if (source.kind == FloatingPoint.Kind.NaN) {
                                    converted.kind shouldBe FloatingPoint.Kind.NaN
                                } else {
                                    converted shouldBe expectedResult
                                }
                            }
                        }

                        // --- 2. Normal values within exponent range ---
                        val normalExponents = listOf(
                            sourceFormat.exponent.min,
                            sourceFormat.exponent.min + 1,
                            -1,
                            0,
                            1,
                            sourceFormat.exponent.max - 1,
                            sourceFormat.exponent.max,
                        )
                        val normalMantissas = listOf(
                            sourceFormat.bitsType.ZERO,
                            sourceFormat.bitsType.ONE,
                            (sourceFormat.mantissa.max shr 2) + (sourceFormat.mantissa.max shr 3),
                            sourceFormat.mantissa.max shr 1,
                            sourceFormat.mantissa.max - sourceFormat.bitsType.ONE, sourceFormat.mantissa.max,
                        )

                        for (e in normalExponents) {
                            for (m in normalMantissas) {
                                val value = sourceFormat.newValue(sign = 0, exponent = e, mantissa = m)
                                "for input $value" {
                                    val converted = value.convertTo(targetFormat)

                                    // --- 3. Check exponent fits ---
                                    when {
                                        e > targetFormat.exponent.max -> converted shouldBe targetFormat.POSITIVE_INFINITY
                                        e < targetFormat.exponent.min -> {
                                            if (targetFormat.mantissa.bits < sourceFormat.mantissa.bits) {
                                                // Check subnormal / zero logic
                                                converted.kind shouldBe FloatingPoint.Kind.Zero
                                            }
                                        }

                                        else -> {
                                            // --- 4. Normal rounding ---
                                            val shift = sourceFormat.mantissa.bits - targetFormat.mantissa.bits
                                            val expectedMantissa = roundMantissa(m, shift, sourceFormat, targetFormat)
                                            converted.mantissa shouldBe expectedMantissa
                                        }
                                    }
                                }
                            }
                        }

                        // --- 5. Randomized property-based checks ---
                        "conversion preserves value property" {
                            val exponentMin = max(sourceFormat.exponent.min, targetFormat.exponent.min)
                            val exponentMax = min(sourceFormat.exponent.max, targetFormat.exponent.max)

                            // Generate random normal or subnormal values
                            checkAll(
                                iterations = 20_000,
                                Arb.int(0..1),
                                Arb.int(exponentMin..exponentMax)
                            ) { randomSign, randomExponent ->

                                // There's a bit of a dance here because there's no notion of generic arbitrary value generators.
                                // So we have to explicitly cast whatever's in the source format to UInt128 to provide the range,
                                // and then, once we get the value, we cast it back.
                                val randomMantissa = sourceFormat.bitsType.fromValue(
                                    Arb.uint128(UInt128.ZERO..UInt128.fromValue(sourceFormat.mantissa.max))
                                        .bind()
                                )

                                val original = sourceFormat.newValue(
                                    sign = randomSign,
                                    exponent = randomExponent,
                                    mantissa = randomMantissa
                                )
                                val converted = original.convertTo(targetFormat)

                                val roundTrip = converted.convertTo(sourceFormat)

                                // Property: a round trip should preserve type and magnitude within rounding
                                roundTrip shouldBe (original plusOrMinus epsilon(sourceFormat, targetFormat))
                            }
                        }
                    }

                    conversionSpecs(sourceFormat, targetFormat)

                }
            }
        }
    }

    "toString" - {
        "what to test?" {
            TODO()
        }
    }

    "compareTo" - {
        "sorts NaN last" {
            TODO("verify it")
        }
    }
})
