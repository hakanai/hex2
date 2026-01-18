package garden.ephemeral.hex.interpreters.util

import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt128
import garden.ephemeral.hex.interpreters.numbers.integers.types.toUInt128
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class GenericBitFieldSpec : FreeSpec({
    "for UShort" - {
        "shifting" {
            // Three reads of 5 bits at a time, just to make sure it shifts correctly.
            val field1 = UnsignedOperations.OnUShort.lowest(numBits = 5)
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
            val last5Bits = UnsignedOperations.OnUInt.lowest(numBits = 5)
            last5Bits.evaluate(value = 0xFFFFU) shouldBe 0x1FU
            last5Bits.next(numBits = 5).evaluate(0xFFFFU) shouldBe 0x1FU
            last5Bits.next(numBits = 5).next(numBits = 5).evaluate(0xFFFFU) shouldBe 0x1FU
        }
    }

    "for ULong" - {
        "shifting" {
            // Three reads of 5 bits at a time, just to make sure it shifts correctly.

            val last5Bits = UnsignedOperations.OnULong.lowest(numBits = 5)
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
            val last48Bits = UnsignedOperations.OnULong.lowest(numBits = 48)
            last48Bits.evaluate(0xFFFF_FFFF_FFFF_FFFFUL) shouldBe 0xFFFFFFFFFFFFUL
        }
    }

    "for UInt128" - {
        "shifting into the high part" - {
            val lowest112 = UnsignedOperations.OnUInt128.lowest(numBits = 112)
            val next15 = lowest112.next(numBits = 15)
            "state matches what we expect" {
                next15.shift shouldBe 112
                next15.numBits shouldBe 15
                next15.mask shouldBe 0x7fffUL.toUInt128()
                next15.maskInPlace shouldBe UInt128(high = 0x7fff000000000000UL, low = 0UL)
            }
            "evaluate" - {
                "when all bits are outside the mask, gives 0" {
                    next15.evaluate(UInt128(high = 0x8000ffffffffffffUL, low = 0xffffffffffffffffUL)) shouldBe UInt128.ZERO
                }
                "for lowest bit set in mask" {
                    next15.evaluate(UInt128(high = 0x0001000000000000UL, low = 0UL)) shouldBe 0x0001UL.toUInt128()
                }
                "for highest bit set in mask" {
                    next15.evaluate(UInt128(high = 0x4000000000000000UL, low = 0UL)) shouldBe 0x4000UL.toUInt128()
                }
                "for all bits set in mask, returns the mask" {
                    next15.evaluate(UInt128(high = 0x7fff000000000000UL, low = 0UL)) shouldBe 0x7fffUL.toUInt128()
                }
            }
            "pack" - {
                "for lowest bit set" {
                    next15.pack(0x0001UL.toUInt128()) shouldBe UInt128(high = 0x0001000000000000UL, low = 0UL)
                }
                "for highest bit set" {
                    next15.pack(0x4000UL.toUInt128()) shouldBe UInt128(high = 0x4000000000000000UL, low = 0UL)
                }
                "for all bits set" {
                    next15.pack(0x7fffUL.toUInt128()) shouldBe UInt128(high = 0x7fff000000000000UL, low = 0UL)
                }
                "for out of range value" {
                    shouldThrow<IllegalArgumentException> { next15.pack(0x8000UL.toUInt128()) }
                }
            }
        }
    }
})
