package garden.ephemeral.hex.interpreters.numbers.integers

import garden.ephemeral.hex.interpreters.numbers.SimpleNumericValue
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt16
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt32
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt64
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt8

/**
 * An unsigned 8-bit integer value.
 */
class UInt8Value(value: UInt8) : SimpleNumericValue<UInt8>(length = 1, value = value)

/**
 * An unsigned 16-bit integer value.
 */
class UInt16Value(value: UInt16) : SimpleNumericValue<UInt16>(length = 2, value = value)

/**
 * An unsigned 32-bit integer value.
 */
class UInt32Value(value: UInt32) : SimpleNumericValue<UInt32>(length = 4, value = value)

/**
 * An unsigned 64-bit integer value.
 */
class UInt64Value(value: UInt64) : SimpleNumericValue<UInt64>(length = 8, value = value)