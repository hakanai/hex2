package garden.ephemeral.hex.interpreters.numbers.integers

import garden.ephemeral.hex.interpreters.FixedLengthInterpreter
import garden.ephemeral.hex.interpreters.util.BigEndian
import garden.ephemeral.hex.interpreters.util.LittleEndian

/**
 * Convenience class holding a bunch of instances to unsigned integer interpreters.
 */
object UnsignedInterpreters {
    /**
     * Interpreter for unsigned 8-bit integers.
     */
    val UINT8: FixedLengthInterpreter<UByteValue> =
        FixedLengthInterpreter<UByteValue>(identifier = "uint1", valueLength = 1) { binary, position ->
            UByteValue(binary.read(position).toUByte())
        }

    /**
     * Interpreter for unsigned 16-bit integers (big endian).
     */
    val UINT16_BE: FixedLengthInterpreter<UShortValue> =
        FixedLengthInterpreter<UShortValue>(identifier = "uint2be", valueLength = 2) { binary, position ->
            UShortValue(BigEndian.getUShort(binary, position))
        }

    /**
     * Interpreter for unsigned 16-bit integers (little endian).
     */
    val UINT16_LE: FixedLengthInterpreter<UShortValue> =
        FixedLengthInterpreter<UShortValue>(identifier = "uint2le", valueLength = 2) { binary, position ->
            UShortValue(LittleEndian.getUShort(binary, position))
        }

    /**
     * Interpreter for unsigned 32-bit integers (big endian).
     */
    val UINT32_BE: FixedLengthInterpreter<UIntValue> =
        FixedLengthInterpreter<UIntValue>(identifier = "uint4be", valueLength = 4) { binary, position ->
            UIntValue(BigEndian.getUInt(binary, position))
        }

    /**
     * Interpreter for unsigned 32-bit integers (little endian).
     */
    val UINT32_LE: FixedLengthInterpreter<UIntValue> =
        FixedLengthInterpreter<UIntValue>(identifier = "uint4le", valueLength = 4) { binary, position ->
            UIntValue(LittleEndian.getUInt(binary, position))
        }

    /**
     * Interpreter for unsigned 64-bit integers (big endian).
     */
    val UINT64_BE: FixedLengthInterpreter<ULongValue> =
        FixedLengthInterpreter<ULongValue>(identifier = "uint8be", valueLength = 8) { binary, position ->
            ULongValue(BigEndian.getULong(binary, position))
        }

    /**
     * Interpreter for unsigned 64-bit integers (little endian).
     */
    val UINT64_LE: FixedLengthInterpreter<ULongValue> =
        FixedLengthInterpreter<ULongValue>(identifier = "uint8le", valueLength = 8) { binary, position ->
            ULongValue(LittleEndian.getULong(binary, position))
        }
}
