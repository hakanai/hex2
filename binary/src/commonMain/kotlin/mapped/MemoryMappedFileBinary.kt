package garden.ephemeral.hex.binary.mapped

import garden.ephemeral.hex.binary.AbstractBinary

/**
 * Binary which maps a file into memory.
 */
internal class MemoryMappedFileBinary(private val mappedFile: CloseableMappedFile) : AbstractBinary() {

    override fun length(): Long = mappedFile.byteSize()

    override fun readSpi(position: Long): Byte {
        // Inefficient reads, but who reads one byte at a time anyway?
        // TODO: Consider removing one-byte reading from the API.
        val array = mappedFile.slice(position..position).copyToImmutableByteArray()
        return array[0]
    }

    override fun readSpi(position: Long, buffer: OutBuffer) {
        buffer.withDirectAccess { array, arrayOffset, arrayLength ->
            mappedFile.slice(position, arrayLength.toLong()).copyToByteArray(array, arrayOffset)
        }
    }

    override fun close() = mappedFile.close()
}
