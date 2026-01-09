package garden.ephemeral.hex.io

import java.io.InputStream
import java.io.Reader
import java.nio.charset.Charset

/**
 * Missing I/O API.
 *
 * Given a reader, return an input stream backed by that reader.
 * The inverse mapping of [InputStream.reader].
 *
 * @receiver the reader.
 * @param charset the character set to use for the conversion of chars to bytes.
 * @return the input stream.
 */
fun Reader.inputStream(charset: Charset = Charsets.UTF_8): InputStream =
    ReaderInputStream(reader = this, charset = charset)
