package garden.ephemeral.hex.interpreters.numbers.floats.types

import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt16.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt32.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt64.Companion.wrap
import garden.ephemeral.hex.testing.annotation.Subject
import garden.ephemeral.hex.testing.jdkFloat16
import garden.ephemeral.hex.testing.shouldBePrecisely
import garden.ephemeral.hex.testing.standardCheckAll
import garden.ephemeral.hex.testing.toJdkFloat16
import garden.ephemeral.hex.testing.toRawBits
import io.kotest.core.spec.style.FreeSpec
import io.kotest.property.Arb
import io.kotest.property.PropertyContext
import io.kotest.property.arbitrary.double
import io.kotest.property.arbitrary.float
import jdk.incubator.vector.Float16 as JdkFloat16

@Subject(Float16::class)
@Subject(Float32::class)
@Subject(Float64::class)
class JvmFloatingPointTypesConsistencySpec : FreeSpec({
    "consistency with JDK conversions" - {
        "from Float16" - {
            suspend fun checkConsistency(property: PropertyContext.(ourFloat16: Float16, jdkFloat16: JdkFloat16) -> Unit) {
                standardCheckAll(Arb.jdkFloat16()) { jdkFloat16: JdkFloat16 ->
                    val ourFloat16: Float16 = Float16.fromBits(jdkFloat16.toRawBits().toUShort().wrap())
                    property(ourFloat16, jdkFloat16)
                }
            }

            "to Float" {
                checkConsistency { ourFloat16: Float16, jdkFloat16: JdkFloat16 ->
                    ourFloat16.toFloat() shouldBePrecisely jdkFloat16.toFloat()
                }
            }
            "to Double" {
                checkConsistency { ourFloat16: Float16, jdkFloat16: JdkFloat16 ->
                    ourFloat16.toDouble() shouldBePrecisely  jdkFloat16.toDouble()
                }
            }
        }

        "from Float" - {
            suspend fun checkConsistency(property: PropertyContext.(ourFloat32: Float32, jdkFloat: Float) -> Unit) {
                standardCheckAll(Arb.float()) { jdkFloat: Float ->
                    val ourFloat32: Float32 = Float32.fromBits(jdkFloat.toRawBits().toUInt().wrap())
                    property(ourFloat32, jdkFloat)
                }
            }

            "to Float16" {
                checkConsistency { ourFloat32: Float32, jdkFloat: Float ->
                    ourFloat32.toJdkFloat16() shouldBePrecisely jdkFloat.toJdkFloat16()
                }
            }
            "to Double" {
                checkConsistency { ourFloat32: Float32, jdkFloat: Float ->
                    ourFloat32.toDouble() shouldBePrecisely jdkFloat.toDouble()
                }
            }
        }

        "from Double" - {
            suspend fun checkConsistency(property: PropertyContext.(ourFloat64: Float64, jdkDouble: Double) -> Unit) {
                standardCheckAll(Arb.double()) { jdkDouble: Double ->
                    val ourFloat64: Float64 = Float64.fromBits(jdkDouble.toRawBits().toULong().wrap())
                    property(ourFloat64, jdkDouble)
                }
            }

            "to Float16" {
                checkConsistency { ourFloat64: Float64, jdkDouble: Double ->
                    ourFloat64.toJdkFloat16() shouldBePrecisely jdkDouble.toJdkFloat16()
                }
            }
            "to Float" {
                checkConsistency { ourFloat32: Float64, jdkDouble: Double ->
                    ourFloat32.toFloat() shouldBePrecisely jdkDouble.toFloat()
                }
            }
        }
    }
})
