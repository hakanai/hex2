package garden.ephemeral.hex.interpreters.strings

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.binary.binaryWrapping
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class BinaryStringInterpreterSpec : FreeSpec({
    "interpreting" {
        val binary: Binary = binaryWrapping("This is a test".toByteArray(charset("UTF-8")))
        BinaryStringInterpreter().interpret(binary, 0, 4).asString shouldBe "This"
    }

    "interpreting across a null terminator" {
        val binary: Binary = binaryWrapping("Th\u0000is is a test".toByteArray(charset("UTF-8")))
        BinaryStringInterpreter().interpret(binary, 0, 4).asString shouldBe "Th\u0000i"
    }
})
