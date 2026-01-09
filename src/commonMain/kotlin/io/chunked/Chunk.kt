package garden.ephemeral.hex.io.chunked

import garden.ephemeral.hex.io.Extent
import garden.ephemeral.hex.util.ImmutableByteArray

/**
 * Holds information about a single chunk of data from the file.
 *
 * @property extent the extent of the chunk within the file.
 */
sealed class Chunk(val extent: Extent) {
    /**
     * A placeholder for the case where the data is not available for some reason.
     */
    class Placeholder(extent: Extent) : Chunk(extent)

    /**
     * A chunk we successfully loaded.
     *
     * @property data the data for the chunk.
     */
    class Loaded(extent: Extent, val data: ImmutableByteArray) : Chunk(extent)
}
