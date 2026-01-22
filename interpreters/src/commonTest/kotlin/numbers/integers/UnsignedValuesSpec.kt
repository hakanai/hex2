package garden.ephemeral.hex.interpreters.numbers.integers

import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt64.Companion.wrap
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class UnsignedValuesSpec : FreeSpec({
    "toString when value is just over Long.MAX_VALUE" {
        UInt64Value(0x8000_0000_0000_0000UL.wrap()).toString() shouldBe "9223372036854775808"
    }
})