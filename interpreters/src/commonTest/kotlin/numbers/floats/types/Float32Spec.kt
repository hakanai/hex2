package garden.ephemeral.hex.interpreters.numbers.floats.types

import garden.ephemeral.hex.interpreters.numbers.floats.FloatingPoint
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt32
import garden.ephemeral.hex.testing.annotation.Subject
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

@Subject(Float32::class)
class Float32Spec : FreeSpec({
    "convertTo (explicit cases)" - {
        "subnormal float32 to float16" {
            val normalAsFloat32 = Float32.newValue(sign = 0, exponent = Float16.exponent.underMin, mantissa = UInt32.ZERO)
            val converted = normalAsFloat32.convertTo(targetType = Float16)
            converted.kind shouldBe FloatingPoint.Kind.Subnormal
            converted.sign shouldBe 0
            converted.exponent shouldBe Float16.exponent.underMin
            converted.mantissa shouldBe 0x200U
        }
    }
})
