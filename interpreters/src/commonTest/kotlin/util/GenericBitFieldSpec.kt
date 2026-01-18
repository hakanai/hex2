package garden.ephemeral.hex.interpreters.util

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class GenericBitFieldSpec : FreeSpec({
    "for UShort" - {
        "shifting" {
            // Three reads of 5 bits at a time, just to make sure it shifts correctly.
            val field1 = UnsignedOperations.OfUShort.lowest(numBits = 5)
            val field2 = field1.next(numBits = 5)
            val field3 = field2.next(numBits = 5)
            field1.evaluate(0xFFFFU) shouldBe 0x1FU
            field2.evaluate(0xFFFFU) shouldBe 0x1FU
            field3.evaluate(0xFFFFU) shouldBe 0x1FU
        }
    }

    "for UInt" - {
        "shifting" {
            // Three reads of 5 bits at a time, just to make sure it shifts correctly.
            val last5Bits = UnsignedOperations.OfUInt.lowest(numBits = 5)
            last5Bits.evaluate(value = 0xFFFFU) shouldBe 0x1FU
            last5Bits.next(numBits = 5).evaluate(0xFFFFU) shouldBe 0x1FU
            last5Bits.next(numBits = 5).next(numBits = 5).evaluate(0xFFFFU) shouldBe 0x1FU
        }
    }

    "for ULong" - {
        "shifting" {
            // Three reads of 5 bits at a time, just to make sure it shifts correctly.

            val last5Bits = UnsignedOperations.OfULong.lowest(numBits = 5)
            last5Bits.evaluate(0xFFFFFFFFUL) shouldBe 0x1FUL
            var next5Bits = last5Bits
            for (i in 0..4) {
                next5Bits = next5Bits.next(numBits = 5)
                next5Bits.evaluate(0xFFFFFFFFUL) shouldBe 0x1FUL
            }
            next5Bits = next5Bits.next(numBits = 5)
            next5Bits.evaluate(0xFFFFFFFFUL) shouldBe 0x3UL
        }

        "larger than int" {
            val last48Bits = UnsignedOperations.OfULong.lowest(numBits = 48)
            last48Bits.evaluate(0xFFFF_FFFF_FFFF_FFFFUL) shouldBe 0xFFFFFFFFFFFFUL
        }
    }
})
