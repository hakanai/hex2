package garden.ephemeral.hex.binary

/**
 * Generic interface to things which contain binary data.
 */
interface Binary : AutoCloseable {
    /**
     * Gets the length of the binary, in bytes.
     * 
     * @return the length of the binary, in bytes.
     */
    fun length(): Long

    /**
     * Reads a single byte from a given position.
     * 
     * @param position the position to read.
     * @return the single byte.
     * @throws IndexOutOfBoundsException if the position is out of bounds.
     */
    @Deprecated("Nobody should be using single-byte reads, or encouraging anyone else to do so")
    fun read(position: Long): Byte

    /**
     * Reads bytes from a given position into the buffer provided, filling the entire buffer.
     * 
     * @param position tne position to begin reading from.
     * @param buffer the buffer to read into.
     * @param offset the offset in the buffer to begin reading into.
     * @param length the number of bytes to read.
     */
    fun read(position: Long, buffer: ByteArray, offset: Int = 0, length: Int = buffer.size - offset)

    /**
     * Gets a view of one slice of the binary.
     * 
     * @param position the position to start at.
     * @param length the length to return.
     * @return the slice of the binary.
     */
    fun slice(position: Long, length: Long): Binary

    /**
     * Closes the binary.  Other methods SHOULD NOT be used after closing.
     */
    override fun close()
}
