package garden.ephemeral.hex.io

import java.io.IOException
import java.io.InputStream
import java.io.Reader
import java.nio.charset.Charset
import java.nio.charset.CharsetEncoder
import java.nio.charset.CodingErrorAction

/**
 * Wraps a [Reader], exposing it as an [InputStream], which encodes the underlying chars to bytes.
 *
 * @param streamEncoder the delegate stream encoder.
 */
open class ReaderInputStream private constructor(private val streamEncoder: StreamEncoder) : InputStream() {
    constructor(
        reader: Reader,
        charset: Charset,
        encoder: CharsetEncoder = charset.newEncoder()
            .onMalformedInput(CodingErrorAction.REPLACE)
            .onUnmappableCharacter(CodingErrorAction.REPLACE)
    ) : this(streamEncoder = StreamEncoder(reader = reader, charset = charset, encoder = encoder))

    @Throws(IOException::class)
    override fun read(array: ByteArray, arrayOffset: Int, arrayLength: Int): Int {
        return streamEncoder.read(array, arrayOffset, arrayLength)
    }

    @Deprecated("You should avoid single-byte reads. Wrap the stream in a buffered one.")
    @Throws(IOException::class)
    override fun read(): Int {
        return streamEncoder.read()
    }

    @Throws(IOException::class)
    override fun available(): Int {
        return streamEncoder.available()
    }

    @Throws(IOException::class)
    override fun close() {
        streamEncoder.close()
    }
}
