package garden.ephemeral.hex.interpreters.numbers.floats

import garden.ephemeral.hex.interpreters.FixedLengthInterpreter
import garden.ephemeral.hex.interpreters.numbers.floats.types.Float128
import garden.ephemeral.hex.interpreters.numbers.floats.types.Float16
import garden.ephemeral.hex.interpreters.numbers.floats.types.Float32
import garden.ephemeral.hex.interpreters.numbers.floats.types.Float64
import garden.ephemeral.hex.interpreters.util.BigEndian
import garden.ephemeral.hex.interpreters.util.LittleEndian

/**
 * Convenience class holding a bunch of instances to primitive interpreters.
 */
object FloatingPointInterpreters {
    /**
     * IEEE 754 half-precision (16-bit) floating point numbers (big endian).
     */
    val FLOAT16_BE: FixedLengthInterpreter<Float16Value> =
        FixedLengthInterpreter<Float16Value>(identifier = "float2be", valueLength = 2) { binary, position ->
            Float16Value(Float16.fromBits(bits = BigEndian.getUInt16(binary, position)))
        }

    /**
     * IEEE 754 half-precision (16-bit) floating point numbers (little endian).
     */
    val FLOAT16_LE: FixedLengthInterpreter<Float16Value> =
        FixedLengthInterpreter<Float16Value>(identifier = "float2le", valueLength = 2) { binary, position ->
            Float16Value(Float16.fromBits(bits = LittleEndian.getUInt16(binary, position)))
        }

    /**
     * IEEE 754 single-precision (32-bit) floating point numbers (big endian).
     */
    val FLOAT32_BE: FixedLengthInterpreter<Float32Value> =
        FixedLengthInterpreter<Float32Value>(identifier = "float4be", valueLength = 4) { binary, position ->
            Float32Value(Float32.fromBits(bits = BigEndian.getUInt32(binary, position)))
        }

    /**
     * IEEE 754 single-precision (32-bit) floating point numbers (little endian).
     */
    val FLOAT32_LE: FixedLengthInterpreter<Float32Value> =
        FixedLengthInterpreter<Float32Value>(identifier = "float4le", valueLength = 4) { binary, position ->
            Float32Value(Float32.fromBits(bits = LittleEndian.getUInt32(binary, position)))
        }

    /**
     * IEEE 754 double-precision (64-bit) floating point numbers (big endian).
     */
    val FLOAT64_BE: FixedLengthInterpreter<Float64Value> =
        FixedLengthInterpreter<Float64Value>(identifier = "float8be", valueLength = 8) { binary, position ->
            Float64Value(Float64.fromBits(bits = BigEndian.getUInt64(binary, position)))
        }

    /**
     * IEEE 754 double-precision (64-bit) floating point numbers (little endian).
     */
    val FLOAT64_LE: FixedLengthInterpreter<Float64Value> =
        FixedLengthInterpreter<Float64Value>(identifier = "float8le", valueLength = 8) { binary, position ->
            Float64Value(Float64.fromBits(bits = LittleEndian.getUInt64(binary, position)))
        }

    /**
     * IEEE 754 quadruple-precision (128-bit) floating point numbers (big endian).
     */
    val FLOAT128_BE: FixedLengthInterpreter<Float128Value> =
        FixedLengthInterpreter<Float128Value>(identifier = "float16be", valueLength = 16) { binary, position ->
            Float128Value(Float128.fromBits(bits = BigEndian.getUInt128(binary, position)))
        }

    /**
     * IEEE 754 quadruple-precision (128-bit) floating point numbers (little endian).
     */
    val FLOAT128_LE: FixedLengthInterpreter<Float128Value> =
        FixedLengthInterpreter<Float128Value>(identifier = "float16le", valueLength = 16) { binary, position ->
            Float128Value(Float128.fromBits(bits = LittleEndian.getUInt128(binary, position)))
        }
}
