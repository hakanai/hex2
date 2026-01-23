package garden.ephemeral.hex.interpreters.numbers.floats.types

import garden.ephemeral.hex.interpreters.numbers.floats.FloatingPoint
import garden.ephemeral.hex.testing.annotation.Subject
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

@Subject(AbstractBinaryFloat::class)
class AbstractBinaryFloatSpec : FreeSpec({

    val allTypes = listOf(Float16, Float32, Float64, Float128)

    "${AbstractBinaryFloat::kind}" - {
        allTypes.forEach { type ->
            "for $type" - {
                mapOf(
                    Pair(type.POSITIVE_ZERO, FloatingPoint.Kind.Zero),
                    Pair(type.NEGATIVE_ZERO, FloatingPoint.Kind.Zero),
                    Pair(type.POSITIVE_INFINITY, FloatingPoint.Kind.Infinity),
                    Pair(type.NEGATIVE_INFINITY, FloatingPoint.Kind.Infinity),
                    Pair(type.CANONICAL_NAN, FloatingPoint.Kind.NaN),
                    Pair(type.MIN_NORMAL, FloatingPoint.Kind.Normal),
                    Pair(type.MIN_VALUE, FloatingPoint.Kind.Subnormal),
                ).forEach { (value, expectedKind) ->
                    "$value should be $expectedKind" {
                        value.kind shouldBe expectedKind
                    }
                }
            }
        }
    }

    "${AbstractBinaryFloat::toString}" - {
        "what to test?" {
            TODO()
        }
    }

    "${AbstractBinaryFloat::compareTo}" - {
        "sorts NaN last" {
            TODO("verify it")
        }
    }
})
