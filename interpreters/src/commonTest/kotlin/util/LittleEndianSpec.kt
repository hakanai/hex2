package garden.ephemeral.hex.interpreters.util

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.binary.binaryOf
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

@OptIn(ExperimentalUnsignedTypes::class)
class LittleEndianSpec : FreeSpec({
    val sampleData: Binary = binaryOf(0x01U, 0x02U, 0xC1U, 0xC2U)

    "getShort" - {
        "low values" {
            LittleEndian.getSInt16(sampleData, 0) shouldBe 0x0201.toShort()
        }
        "high values" {
            LittleEndian.getSInt16(sampleData, 2) shouldBe 0xC2C1.toShort()
        }
    }

    "getUShort" - {
        "low values" {
            LittleEndian.getUInt16(sampleData, 0) shouldBe 0x0201U.toUShort()
        }
        "high values" {
            LittleEndian.getUInt16(sampleData, 2) shouldBe 0xC2C1U.toUShort()
        }
    }
})