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
    val SINT8: FixedLengthInterpreter<SByteValue> =
        FixedLengthInterpreter<SByteValue>(identifier = "sint1", valueLength = 1) { binary, position ->
            SByteValue(binary.read(position))
        }

    /**
     * Interpreter for signed 16-bit integers (big endian).
     */
    val SINT16_BE: FixedLengthInterpreter<SShortValue> =
        FixedLengthInterpreter<SShortValue>(identifier = "sint2be", valueLength = 2) { binary, position ->
            SShortValue(BigEndian.getShort(binary, position))
        }

    /**
     * Interpreter for signed 16-bit integers (little endian).
     */
    val SINT16_LE: FixedLengthInterpreter<SShortValue> =
        FixedLengthInterpreter<SShortValue>(identifier = "sint2le", valueLength = 2) { binary, position ->
            SShortValue(LittleEndian.getShort(binary, position))
        }

    /**
     * Interpreter for signed 32-bit integers (big endian).
     */
    val SINT32_BE: FixedLengthInterpreter<SIntValue> =
        FixedLengthInterpreter<SIntValue>(identifier = "sint4be", valueLength = 4) { binary, position ->
            SIntValue(BigEndian.getInt(binary, position))
        }

    /**
     * Interpreter for signed 32-bit integers (little endian).
     */
    val SINT32_LE: FixedLengthInterpreter<SIntValue> =
        FixedLengthInterpreter<SIntValue>(identifier = "sint4le", valueLength = 4) { binary, position ->
            SIntValue(LittleEndian.getInt(binary, position))
        }

    /**
     * Interpreter for signed 64-bit integers (big endian).
     */
    val SINT64_BE: FixedLengthInterpreter<SLongValue> =
        FixedLengthInterpreter<SLongValue>(identifier = "sint8be", valueLength = 8) { binary, position ->
            SLongValue(BigEndian.getLong(binary, position))
        }

    /**
     * Interpreter for signed 64-bit integers (little endian).
     */
    val SINT64_LE: FixedLengthInterpreter<SLongValue> =
        FixedLengthInterpreter<SLongValue>(identifier = "sint8le", valueLength = 8) { binary, position ->
            SLongValue(LittleEndian.getLong(binary, position))
        }
}
