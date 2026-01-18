package garden.ephemeral.hex.binary

/**
 * Convenience method to read from a [Binary] into a new buffer.
 *
 * @receiver the binary.
 * @param position the position to read from.
 * @param length the number of bytes to read.
 * @return a new byte array containing those bytes.
 */
fun Binary.readToNewBuffer(position: Long, length: Int): ByteArray =
    ByteArray(size = length).also { read(position = position, buffer = it) }

/**
 * Finds a sequence of bytes in a binary.
 *
 * Warning: this is likely to be very slow if the binary is large.
 *
 * @receiver the binary.
 * @param sequence the sequence of bytes to search for.
 * @return the position at which it was found, or `-1` if it was not found.
 */
fun Binary.positionOf(sequence: ByteArray): Long {
    var position: Long = 0
    val endSearchPosition = length() - sequence.size
    while (position < endSearchPosition) {
        var match = true
        for (i in sequence.indices) {
            if (sequence[i] != read(position + i)) {
                // This works, but it is naive because it fails to take into account that part of the sequence
                // we just read may have been the start of the sequence.  Thus we will read some bytes more
                // than once, whereas really we need only read each byte once at most.

                match = false
                break
            }
        }

        if (match) {
            return position
        }

        position++
    }

    return -1
}
