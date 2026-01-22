package garden.ephemeral.hex.interpreters.numbers.floats

import garden.ephemeral.hex.interpreters.numbers.floats.types.Float128
import garden.ephemeral.hex.interpreters.numbers.floats.types.Float16
import garden.ephemeral.hex.interpreters.numbers.floats.types.Float32
import garden.ephemeral.hex.interpreters.numbers.floats.types.Float64
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt128
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt16
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt32
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt64

/**
 * IEEE 754 half-precision (16-bit) floating point.
 */
class Float16Value(value: Float16) : SimpleFloatingPointValue<Float16, UInt16>(length = 2, value = value)

/**
 * IEEE 754 single-precision (32-bit) floating point.
 */
class Float32Value(value: Float32) : SimpleFloatingPointValue<Float32, UInt32>(length = 4, value = value)

/**
 * IEEE 754 double-precision (64-bit) floating point.
 */
class Float64Value(value: Float64) : SimpleFloatingPointValue<Float64, UInt64>(length = 8, value = value)

/**
 * IEEE 754 quadruple-precision (128-bit) floating point.
 */
class Float128Value(value: Float128) : SimpleFloatingPointValue<Float128, UInt128>(length = 16, value = value)
