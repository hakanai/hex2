package garden.ephemeral.hex.interpreters.numbers.integers

import garden.ephemeral.hex.interpreters.numbers.SimpleNumericValue

/**
 * A signed 8-bit integer value.
 */
class SInt8Value(value: Byte) : SimpleNumericValue<Byte>(length = 1, value = value)

/**
 * A signed 16-bit integer value.
 */
class SInt16Value(value: Short) : SimpleNumericValue<Short>(length = 2, value = value)

/**
 * A signed 32-bit integer value.
 */
class SInt32Value(value: Int) : SimpleNumericValue<Int>(length = 4, value = value)

/**
 * A signed 64-bit integer value.
 */
class SInt64Value(value: Long) : SimpleNumericValue<Long>(length = 8, value = value)
