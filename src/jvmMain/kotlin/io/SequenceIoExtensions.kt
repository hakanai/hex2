package garden.ephemeral.hex.io

import java.io.Reader
import java.nio.CharBuffer

/**
 * Joins the provided sequence, returning the result as a [Reader] which returns the same text.
 *
 * Equivalent to [Sequence.joinToString] with an empty separator, but much more memory-efficient.
 *
 * @receiver the sequence containing the string fragments.
 * @return the reader.
 */
fun Sequence<String>.joinAsReader(): Reader {
    val fragmentIterator = iterator()
    return object : Reader() {
        private var currentFragment: String = ""

        override fun read(buffer: CharArray, bufferOffset: Int, bufferLength: Int): Int {
            // Docs say that in this situation no read is performed.
            if (bufferLength == 0) return 0

            val charBuffer = CharBuffer.wrap(buffer, bufferOffset, bufferLength)
            while (charBuffer.hasRemaining()) {
                while (currentFragment.isEmpty()) {
                    if (fragmentIterator.hasNext()) {
                        currentFragment = fragmentIterator.next()
                    } else {
                        break
                    }
                }

                val lengthToCopy = currentFragment.length.coerceAtMost(charBuffer.remaining())
                charBuffer.put(currentFragment, 0, lengthToCopy)
                currentFragment = currentFragment.substring(lengthToCopy)
            }
            val charsRead = charBuffer.position()
            return if (charsRead == 0) -1 else charsRead
        }

        override fun close() {
            // nothing to close
        }
    }
}
