package garden.ephemeral.hex.binary

import io.kotest.core.spec.style.FreeSpec
import org.junit.jupiter.api.assertThrows

class EmptyBinarySpec : FreeSpec({
    "reading one byte" {
        EmptyBinary().use { binary ->
            assertThrows<IndexOutOfBoundsException> { binary.read(0) }
        }
    }

    "reading multiple bytes" {
        EmptyBinary().use { binary ->
            val buffer = ByteArray(1)
            assertThrows<IndexOutOfBoundsException> { binary.read(0, buffer) }
        }
    }
})
