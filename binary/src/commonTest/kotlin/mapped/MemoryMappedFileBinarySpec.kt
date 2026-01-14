package garden.ephemeral.hex.binary.mapped

import garden.ephemeral.hex.binary.BinaryFactory
import garden.ephemeral.hex.binary.io.Path
import garden.ephemeral.hex.binary.io.createTempFile
import garden.ephemeral.hex.binary.io.deleteFile
import garden.ephemeral.hex.binary.io.writeDataToFile
import garden.ephemeral.hex.binary.sharedSpecs
import io.kotest.assertions.fail
import io.kotest.core.spec.style.FreeSpec

class MemoryMappedFileBinarySpec : FreeSpec({
    /**
     * Like the kotest utility of the same name, except we return our own [Path] type.
     */
    fun tempfile(): Path = createTempFile("FileChannelBinaryTest", ".dat").also { tempFile ->
        afterSpec {
            runCatching {
                deleteFile(tempFile)
            }.onFailure {
                fail("Temp file '$tempFile' could not be deleted")
            }
        }
    }

    sharedSpecs { sampleData ->
        val tempFile = createTempFile("FileChannelBinaryTest", ".dat")
        afterSpec {
            runCatching {
                deleteFile(tempFile)
            }.onFailure {
                fail("Temp file '$tempFile' could not be deleted")
            }
        }
        writeDataToFile(tempFile, sampleData)
        BinaryFactory.openFileAsBinary(tempFile)
    }
})
