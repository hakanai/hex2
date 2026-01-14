package garden.ephemeral.hex.binary

import io.kotest.core.spec.style.FreeSpec

class ByteArrayBinarySpec : FreeSpec({
    sharedSpecs { sampleData ->
        ByteArrayBinary(sampleData.copyOf())
    }
})
