package garden.ephemeral.hex.io.chunked

import garden.ephemeral.hex.binary.util.requireNonNegative

/**
 * Holds information about a single file extent.
 *
 * @property offset the file offset.
 * @property size the extent size.
 */
data class ChunkExtent(
    val offset: Long,
    val size: Long,
) {
    init {
        requireNonNegative(offset, "start")
        requireNonNegative(size, "size")
    }
}