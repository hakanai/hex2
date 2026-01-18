package garden.ephemeral.hex.interpreters.numbers.integers

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class UnsignedValuesSpec : FreeSpec({
    "toString when value is just over Long.MAX_VALUE" {
        ULongValue(0x8000_0000_0000_0000UL).toString() shouldBe "9223372036854775808"
    }
})