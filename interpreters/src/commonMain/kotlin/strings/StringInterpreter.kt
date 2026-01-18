package garden.ephemeral.hex.interpreters.strings

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.binary.readToNewBuffer
import garden.ephemeral.hex.interpreters.AbstractInterpreter
import java.nio.charset.Charset


/**
 * Interpreter for string values.
 */
// TODO: A problem: Charset is JVM-only!
class StringInterpreter(val charset: Charset) :
    AbstractInterpreter<StringValue>("string(${charset.name()})", StringValue::class) {

    override fun interpret(binary: Binary, position: Long, length: Long): StringValue {
        require(length <= Int.MAX_VALUE) { "Strings cannot be longer than Integer.MAX_VALUE: $length" }

        val buffer = binary.readToNewBuffer(position, length.toInt())

        val string = buffer.toString(charset = charset)
        return SimpleStringValue(string, length)
    }

    override fun equals(other: Any?): Boolean {
        return other === this || (other is StringInterpreter && charset == other.charset)
    }

    override fun hashCode(): Int = 234611 xor charset.hashCode()
}
