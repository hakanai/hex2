package garden.ephemeral.hex.io

import garden.ephemeral.hex.binary.io.IOException
import java.io.InputStream

/**
 * Base class for custom input streams adding some close checking.
 */
abstract class AbstractInputStream : InputStream() {
    private var closed = false

    /**
     * Tests whether the stream has already been closed.
     *
     * @return `true` if the stream has been closed, `false` if it is still open.
     */
    protected fun isClosed(): Boolean {
        return closed
    }

    @Throws(IOException::class)
    fun checkOpen() {
        if (isClosed()) {
            throw IOException("Stream has already been closed")
        }
    }

    override fun close() {
        try {
            super.close()
        } finally {
            closed = true
        }
    }
}