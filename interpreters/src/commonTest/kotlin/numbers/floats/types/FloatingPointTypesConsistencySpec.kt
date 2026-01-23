package garden.ephemeral.hex.interpreters.numbers.floats.types

import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt32.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt64.Companion.wrap
import garden.ephemeral.hex.testing.annotation.Subject
import garden.ephemeral.hex.testing.shouldBePrecisely
import garden.ephemeral.hex.testing.standardCheckAll
import io.kotest.core.spec.style.FreeSpec
import io.kotest.property.Arb
import io.kotest.property.arbitrary.double
import io.kotest.property.arbitrary.float

@Subject(Float32::class)
@Subject(Float64::class)
class FloatingPointTypesConsistencySpec : FreeSpec({
    "consistency with Kotlin conversions" - {
        "from Float to Double" - {
            standardCheckAll(Arb.float()) { jdkFloat: Float ->
                val ourFloat32: Float32 = Float32.fromBits(jdkFloat.toRawBits().toUInt().wrap())
                ourFloat32.toDouble() shouldBePrecisely jdkFloat.toDouble()
            }
        }

        "from Double to Float" - {
            standardCheckAll(Arb.double()) { jdkDouble: Double ->
                val ourFloat64: Float64 = Float64.fromBits(jdkDouble.toRawBits().toULong().wrap())
                ourFloat64.toFloat() shouldBePrecisely jdkDouble.toFloat()
            }
        }
    }
})
