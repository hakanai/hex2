package garden.ephemeral.hex.interpreters.numbers.integers

import garden.ephemeral.hex.interpreters.FixedLengthInterpreter
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt8.Companion.wrap
import garden.ephemeral.hex.interpreters.util.BigEndian
import garden.ephemeral.hex.interpreters.util.LittleEndian

/**
 * Convenience class holding a bunch of instances to unsigned integer interpreters.
 */
object UnsignedInterpreters {
    /**
     * Interpreter for unsigned 8-bit integers.
     */
    val UINT8: FixedLengthInterpreter<UInt8Value> =
        FixedLengthInterpreter<UInt8Value>(identifier = "uint1", valueLength = 1) { binary, position ->
            UInt8Value(binary.read(position).toUByte().wrap())
        }

    /**
     * Interpreter for unsigned 16-bit integers (big endian).
     */
    val UINT16_BE: FixedLengthInterpreter<UInt16Value> =
        FixedLengthInterpreter<UInt16Value>(identifier = "uint2be", valueLength = 2) { binary, position ->
            UInt16Value(BigEndian.getUInt16(binary, position))
        }

    /**
     * Interpreter for unsigned 16-bit integers (little endian).
     */
    val UINT16_LE: FixedLengthInterpreter<UInt16Value> =
        FixedLengthInterpreter<UInt16Value>(identifier = "uint2le", valueLength = 2) { binary, position ->
            UInt16Value(LittleEndian.getUInt16(binary, position))
        }

    /**
     * Interpreter for unsigned 32-bit integers (big endian).
     */
    val UINT32_BE: FixedLengthInterpreter<UInt32Value> =
        FixedLengthInterpreter<UInt32Value>(identifier = "uint4be", valueLength = 4) { binary, position ->
            UInt32Value(BigEndian.getUInt32(binary, position))
        }

    /**
     * Interpreter for unsigned 32-bit integers (little endian).
     */
    val UINT32_LE: FixedLengthInterpreter<UInt32Value> =
        FixedLengthInterpreter<UInt32Value>(identifier = "uint4le", valueLength = 4) { binary, position ->
            UInt32Value(LittleEndian.getUInt32(binary, position))
        }

    /**
     * Interpreter for unsigned 64-bit integers (big endian).
     */
    val UINT64_BE: FixedLengthInterpreter<UInt64Value> =
        FixedLengthInterpreter<UInt64Value>(identifier = "uint8be", valueLength = 8) { binary, position ->
            UInt64Value(BigEndian.getUInt64(binary, position))
        }

    /**
     * Interpreter for unsigned 64-bit integers (little endian).
     */
    val UINT64_LE: FixedLengthInterpreter<UInt64Value> =
        FixedLengthInterpreter<UInt64Value>(identifier = "uint8le", valueLength = 8) { binary, position ->
            UInt64Value(LittleEndian.getUInt64(binary, position))
        }
}
