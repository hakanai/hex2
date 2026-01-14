package garden.ephemeral.hex.binary

import java.nio.ByteBuffer

object JvmBinaryFactory {
    /**
     * Wraps a byte buffer, returning it as a binary.
     *
     * @param buffer the byte buffer.
     * @return the binary.
     */
    fun wrap(buffer: ByteBuffer): Binary {
        return ByteBufferBinary(buffer)
    }

}