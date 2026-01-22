package garden.ephemeral.hex.interpreters.numbers.integers

import garden.ephemeral.hex.interpreters.FixedLengthInterpreter
import garden.ephemeral.hex.interpreters.util.BigEndian
import garden.ephemeral.hex.interpreters.util.LittleEndian

/**
 * Convenience class holding a bunch of instances to integer interpreters.
 */
object SignedInterpreters {
    /**
     * Interpreter for signed 8-bit integers.
     */
    val SINT8: FixedLengthInterpreter<SInt8Value> =
        FixedLengthInterpreter<SInt8Value>(identifier = "sint1", valueLength = 1) { binary, position ->
            SInt8Value(binary.read(position))
        }

    /**
     * Interpreter for signed 16-bit integers (big endian).
     */
    val SINT16_BE: FixedLengthInterpreter<SInt16Value> =
        FixedLengthInterpreter<SInt16Value>(identifier = "sint2be", valueLength = 2) { binary, position ->
            SInt16Value(BigEndian.getSInt16(binary, position))
        }

    /**
     * Interpreter for signed 16-bit integers (little endian).
     */
    val SINT16_LE: FixedLengthInterpreter<SInt16Value> =
        FixedLengthInterpreter<SInt16Value>(identifier = "sint2le", valueLength = 2) { binary, position ->
            SInt16Value(LittleEndian.getSInt16(binary, position))
        }

    /**
     * Interpreter for signed 32-bit integers (big endian).
     */
    val SINT32_BE: FixedLengthInterpreter<SInt32Value> =
        FixedLengthInterpreter<SInt32Value>(identifier = "sint4be", valueLength = 4) { binary, position ->
            SInt32Value(BigEndian.getSInt32(binary, position))
        }

    /**
     * Interpreter for signed 32-bit integers (little endian).
     */
    val SINT32_LE: FixedLengthInterpreter<SInt32Value> =
        FixedLengthInterpreter<SInt32Value>(identifier = "sint4le", valueLength = 4) { binary, position ->
            SInt32Value(LittleEndian.getSInt32(binary, position))
        }

    /**
     * Interpreter for signed 64-bit integers (big endian).
     */
    val SINT64_BE: FixedLengthInterpreter<SInt64Value> =
        FixedLengthInterpreter<SInt64Value>(identifier = "sint8be", valueLength = 8) { binary, position ->
            SInt64Value(BigEndian.getSInt64(binary, position))
        }

    /**
     * Interpreter for signed 64-bit integers (little endian).
     */
    val SINT64_LE: FixedLengthInterpreter<SInt64Value> =
        FixedLengthInterpreter<SInt64Value>(identifier = "sint8le", valueLength = 8) { binary, position ->
            SInt64Value(LittleEndian.getSInt64(binary, position))
        }
}
