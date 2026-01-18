package garden.ephemeral.hex.interpreters.strings

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.binary.readToNewBuffer
import garden.ephemeral.hex.interpreters.AbstractInterpreter
import java.nio.charset.Charset

/**
 * Interpreter for null-terminated string values.
 */
class StringzInterpreter(val charset: Charset) :
    AbstractInterpreter<StringValue>("stringz(${charset.name()})", StringValue::class) {

    override fun interpret(binary: Binary, position: Long, length: Long): StringValue {
        require(length <= Int.MAX_VALUE) { "Strings cannot be longer than Integer.MAX_VALUE: $length" }

        val buffer = binary.readToNewBuffer(position, length.toInt())

        //TODO: Open question about whether stringz should support 2-byte charsets.
        var endIndex = 0
        while (endIndex < buffer.size && buffer[endIndex] != 0.toByte()) {
            endIndex++
        }

        val string = buffer.copyOf(newSize = endIndex).toString(charset = charset)

        return SimpleStringValue(string, length)
    }

    override fun equals(other: Any?): Boolean {
        return other === this || (other is StringzInterpreter && charset == other.charset)
    }

    override fun hashCode(): Int = 234613 xor charset.hashCode()
}
