package garden.ephemeral.hex.io.chunked

import garden.ephemeral.hex.binary.util.ImmutableByteArray

/**
 * Holds information about a single chunk of data from the file.
 */
sealed interface Chunk {
    /**
     * A placeholder for the case where the data is not available for some reason.
     */
    data object Placeholder : Chunk

    /**
     * A chunk we successfully loaded.
     *
     * @property data the data for the chunk.
     */
    class Loaded(val data: ImmutableByteArray) : Chunk
}
