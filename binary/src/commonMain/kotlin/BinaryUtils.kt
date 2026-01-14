package garden.ephemeral.hex.binary

/**
 * Binary utility methods.
 */
object BinaryUtils {
    /**
     * Finds a sequence of bytes in a binary.
     *
     * Warning: this is likely to be very slow if the binary is large.
     * 
     * @param binary the binary.
     * @param sequence the sequence of bytes to search for.
     * @return the position at which it was found, or `-1` if it was not found.
     */
    fun positionOf(binary: Binary, sequence: ByteArray): Long {
        var position: Long = 0
        val endSearchPosition = binary.length() - sequence.size
        while (position < endSearchPosition) {
            var match = true
            for (i in sequence.indices) {
                if (sequence[i] != binary.read(position + i)) {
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
}
