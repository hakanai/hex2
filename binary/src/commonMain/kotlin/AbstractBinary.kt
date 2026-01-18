package garden.ephemeral.hex.binary

/**
 * Base class for new binary implementations.
 */
abstract class AbstractBinary : Binary {
    @Deprecated("Nobody should be using single-byte reads, or encouraging anyone else to do so")
    override fun read(position: Long): Byte {
        if (position < 0 || position >= length()) {
            throw IndexOutOfBoundsException("Position $position is out of bounds (0..${length() - 1})")
        }

        return readSpi(position)
    }

    /**
     * Called to read a single byte at the given position.
     * The position will have already been checked before calling this method.
     * 
     * @param position the position.
     * @return the byte at that position.
     */
    protected abstract fun readSpi(position: Long): Byte

    /**
     * Called to read multiple bytes at the given position.
     * The position and length will have already been checked before calling this method.
     * 
     * @param position the position.
     * @param buffer the buffer to read into.
     */
    protected abstract fun readSpi(position: Long, buffer: OutBuffer)

    private fun read(position: Long, buffer: OutBuffer) {
        if (position < 0 || position + buffer.remaining() > length()) {
            throw IndexOutOfBoundsException(
                "Range $position.${position + buffer.remaining() - 1} is out of bounds (0..${length() - 1})",
            )
        }

        readSpi(position, buffer)
    }

    override fun read(position: Long, buffer: ByteArray, offset: Int, length: Int) {
        read(position, OutBuffer(buffer, offset, length))
    }

    override fun slice(position: Long, length: Long): Binary {
        val slicePosition = position
        return object : AbstractBinary() {
            override fun readSpi(position: Long): Byte {
                return this@AbstractBinary.read(slicePosition + position)
            }

            override fun readSpi(position: Long, buffer: OutBuffer) {
                this@AbstractBinary.read(slicePosition + position, buffer)
            }

            override fun length(): Long {
                return length
            }
        }
    }

    override fun close() {
    }

    protected class OutBuffer(
        private val array: ByteArray,
        private var arrayOffset: Int,
        private val length: Int,
    ) {
        fun remaining() = length - arrayOffset

        fun hasRemaining(): Boolean = remaining() > 0

        /**
         * Convenience method to write a slice of a byte array.
         *
         * @param data the array containing the data to write.
         * @param dataIndex the index into `data` where the data starts. Defaults to 0.
         * @param dataLength the length of data in `data` to write.
         */
        fun write(data: ByteArray, dataIndex: Int = 0, dataLength: Int = data.size - dataIndex) {
            data.copyInto(
                destination = this.array,
                destinationOffset = arrayOffset,
                startIndex = dataIndex,
                endIndex = dataLength
            )
            arrayOffset += dataLength
        }

        /**
         * Convenience method to write a slice of an unsigned byte array.
         * Elements are automatically cast to byte.
         *
         * @param data the array containing the data to write.
         * @param dataIndex the index into `data` where the data starts. Defaults to 0.
         * @param dataLength the length of data in `data` to write.
         */
        @OptIn(ExperimentalUnsignedTypes::class)
        fun write(data: UByteArray, dataIndex: Int = 0, dataLength: Int = data.size - dataIndex) =
            write(data = data.asByteArray(), dataIndex = dataIndex, dataLength = dataLength)

        /**
         * Workaround for cases where we don't just have an array to copy in. Hands out the
         * array, offset, and length, and lets the caller write whatever they want.
         * I hate that this exists, but the alternative would have been single byte writes.
         */
        fun withDirectAccess(block: (array: ByteArray, arrayOffset: Int, arrayLength: Int) -> Unit) = block(array, arrayOffset, remaining())
    }
}
