package garden.ephemeral.hex.binary

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.scopes.FreeSpecRootScope
import io.kotest.matchers.shouldBe

fun FreeSpecRootScope.sharedSpecs(createBinary: (sampleData: ByteArray) -> Binary) {
    "meets the shared specs for a Binary" - {
        val sampleData = byteArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9)

        "reading" - {
            "reading multiple bytes" - {
                "at the start" {
                    createBinary(sampleData).use { binary ->
                        val tmp = ByteArray(4)
                        binary.read(0, tmp)
                        tmp shouldBe byteArrayOf(0, 1, 2, 3)
                    }
                }
                "before the start" {
                    createBinary(sampleData).use { binary ->
                        val tmp = ByteArray(4)
                        shouldThrow<IndexOutOfBoundsException> { binary.read(-1, tmp) }
                    }
                }
                "at the end" {
                    createBinary(sampleData).use { binary ->
                        val tmp = ByteArray(4)
                        binary.read(binary.length() - 4, tmp)
                        tmp shouldBe byteArrayOf(6, 7, 8, 9)
                    }
                }
                "after the end" {
                    createBinary(sampleData).use { binary ->
                        val tmp = ByteArray(4)
                        shouldThrow<IndexOutOfBoundsException> { binary.read(binary.length() - 3, tmp) }
                    }
                }
                "at arbitrary offsets" {
                    createBinary(sampleData).use { binary ->
                        val tmp = ByteArray(4)
                        binary.read(1, tmp)
                        tmp shouldBe byteArrayOf(1, 2, 3, 4)
                        binary.read(5, tmp)
                        tmp shouldBe byteArrayOf(5, 6, 7, 8)
                    }
                }
            }

            "reading single bytes" - {
                "at the start" {
                    createBinary(sampleData).use { binary ->
                        binary.read(0) shouldBe 0
                    }
                }
                "before the start" {
                    createBinary(sampleData).use { binary ->
                        shouldThrow<IndexOutOfBoundsException> { binary.read(-1) }
                    }
                }
                "at the end" {
                    createBinary(sampleData).use { binary ->
                        binary.read(binary.length() - 1)
                    }
                }
                "after the end" {
                    createBinary(sampleData).use { binary ->
                        shouldThrow<IndexOutOfBoundsException> {
                            binary.read(binary.length())
                        }
                    }
                }
                "at an arbitrary offset" {
                    createBinary(sampleData).use { binary ->
                        binary.read(4) shouldBe 4.toByte()
                    }
                }
            }
        }
    }
}
