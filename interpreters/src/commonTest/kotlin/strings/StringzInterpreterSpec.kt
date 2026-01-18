package garden.ephemeral.hex.interpreters.strings

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.binary.binaryWrapping
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import java.nio.charset.StandardCharsets

class StringzInterpreterSpec : FreeSpec({
    "interpreting UTF-8 to end of string" {
        val binary: Binary = binaryWrapping("This is a test".toByteArray(charset("UTF-8")))
        StringzInterpreter(StandardCharsets.UTF_8).interpret(binary, 0, 4).asString shouldBe "This"
    }

    "interpreting UTF-8 to null terminator" {
        val binary: Binary = binaryWrapping("Th\u0000is is a test".toByteArray(charset("UTF-8")))
        StringzInterpreter(StandardCharsets.UTF_8).interpret(binary, 0, 4).asString shouldBe "Th"
    }
})
