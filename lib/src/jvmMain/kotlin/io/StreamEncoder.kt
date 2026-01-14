package garden.ephemeral.hex.io

import garden.ephemeral.hex.binary.io.IOException
import garden.ephemeral.hex.binary.util.requireIndicesInRange
import java.io.InputStream
import java.io.Reader
import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.nio.charset.Charset
import java.nio.charset.CharsetEncoder
import kotlin.concurrent.Volatile

internal class StreamEncoder(
    private val reader: Reader,
    private val charset: Charset,
    private val encoder: CharsetEncoder = charset.newEncoder(),
) : InputStream() {

    // flip to ensure the buffer is initially empty
    private val charBuffer = CharBuffer.allocate(DEFAULT_CHAR_BUFFER_SIZE).flip()
    private val byteBuffer = ByteBuffer.allocate(DEFAULT_BYTE_BUFFER_SIZE).flip()

    @Volatile
    private var closed = false

    @Throws(IOException::class)
    override fun read(): Int {
        // Inefficient implementation where it reads into a one-element buffer,
        // but nobody should be using single-byte reads anyway.
        val buffer = ByteArray(1)
        return when (val bytesRead = read(buffer, 0, 1)) {
            -1 -> -1
            1 -> buffer[0].toInt().and(0xFF)
            else -> throw AssertionError("Impossible: read into one-element array returned $bytesRead!")
        }
    }

    @Throws(IOException::class)
    override fun read(array: ByteArray, arrayOffset: Int, arrayLength: Int): Int {
        requireIndicesInRange(arrayOffset, arrayLength, array)

        if (arrayLength == 0) {
            return 0
        }

        requireOpen()

        val callerBuffer = ByteBuffer.wrap(array).slice(arrayOffset, arrayLength)

        var endOfInput = false
        if (!byteBuffer.hasRemaining()) {
            byteBuffer.clear()
            while (true) {
                var coderResult = encoder.encode(charBuffer, byteBuffer, endOfInput)

                // Important step that isn't present in StreamDecoder. Sometimes an encoding will have partial
                // bytes stored in an internal buffer, and flushing them out explicitly is the only way to get
                // those bytes into the result.
                if (endOfInput) {
                    coderResult = encoder.flush(byteBuffer)
                }

                if (coderResult.isUnderflow) {
                    if (endOfInput) {
                        break
                    }
                    if (!byteBuffer.hasRemaining()) {
                        break
                    }
                    // Block at most once
                    if ((byteBuffer.position() > 0) && !readerReady()) {
                        break
                    }

                    if (fillCharBuffer() < 0) {
                        endOfInput = true
                        if (byteBuffer.position() == 0 && !charBuffer.hasRemaining()) {
                            break
                        }
                    }
                    continue
                }
                if (coderResult.isOverflow) {
                    check(byteBuffer.position() > 0)
                    break
                }
                coderResult.throwException()
            }

            byteBuffer.flip()
        }

        if (endOfInput) {
            encoder.reset()
        }

        // Not sure if there is a clean way to do this. We want to copy `byteBuffer` to `callerBuffer`
        // while updating the position of both. `put` does it for us on one side, but not the other.
        // I wanted to simply use `put(ByteBuffer)`, but that throws an overflow if it's too large.
        val readBytes = byteBuffer.remaining().coerceAtMost(callerBuffer.remaining())
        callerBuffer.put(byteBuffer.slice(byteBuffer.position(), readBytes))
        byteBuffer.position(byteBuffer.position() + readBytes)

        val position = callerBuffer.position()
        return if (position == 0) -1 else position
    }

    private val isOpen: Boolean get() = !closed

    @Throws(IOException::class)
    private fun requireOpen() {
        if (!isOpen) {
            throw IOException("Stream closed")
        }
    }

    @Throws(IOException::class)
    fun fillZeroToPosition() {
        charBuffer.array().fill(
            element = Char(0),
            fromIndex = charBuffer.arrayOffset(),
            toIndex = charBuffer.arrayOffset() + charBuffer.position(),
        )
    }

    @Throws(IOException::class)
    private fun fillCharBuffer(): Int {
        charBuffer.compact()
        try {
            // Read from the input stream, and then update the buffer
            val limit = charBuffer.limit()
            val position = charBuffer.position()
            check(position <= limit)
            val remaining = limit - position
            val n = reader.read(charBuffer.array(), charBuffer.arrayOffset() + position, remaining)
            if (n < 0) return n
            if (n == 0) throw IOException("Underlying input stream returned zero bytes")
            check(n <= remaining) { "n = $n, rem = $remaining" }
            charBuffer.position(position + n)
        } finally {
            // Flip even when an IOException is thrown,
            // otherwise the stream will stutter
            charBuffer.flip()
        }

        val remaining = charBuffer.remaining()
        check(remaining != 0) { "remaining was 0!" }
        return remaining
    }

    private fun readerReady(): Boolean {
        return try {
            reader.ready()
        } catch (_: IOException) {
            false
        }
    }

    @Throws(IOException::class)
    override fun available(): Int {
        requireOpen()
        // We want to know bytes available, but all we know is chars, so I don't think we have much
        // choice other than to return 0.
        return 0
    }

    @Throws(IOException::class)
    override fun close() {
        if (closed) {
            return
        }
        try {
            implClose()
        } finally {
            closed = true
        }
    }

    @Throws(IOException::class)
    fun implClose() {
        reader.close()
    }

    companion object {
        private const val MIN_BYTE_BUFFER_SIZE: Int = 32
        private const val MIN_CHAR_BUFFER_SIZE: Int = 32
        private const val DEFAULT_BYTE_BUFFER_SIZE: Int = 8192
        private const val DEFAULT_CHAR_BUFFER_SIZE: Int = 8192
    }
}
