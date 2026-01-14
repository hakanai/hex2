package garden.ephemeral.hex.binary

import io.kotest.core.spec.style.FreeSpec
import java.nio.ByteBuffer

class ByteBufferBinarySpec : FreeSpec({
    sharedSpecs { sampleData ->
        val buffer = ByteBuffer.wrap(sampleData)
        JvmBinaryFactory.wrap(buffer)
    }
})
