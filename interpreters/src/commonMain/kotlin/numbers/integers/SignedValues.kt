package garden.ephemeral.hex.interpreters.numbers.integers

import garden.ephemeral.hex.interpreters.numbers.SimpleNumericValue

/**
 * A signed byte value.
 */
class SByteValue(value: Byte) : SimpleNumericValue<Byte>(length = 1, value = value)

/**
 * A signed short value.
 */
class SShortValue(value: Short) : SimpleNumericValue<Short>(length = 2, value = value)

/**
 * A signed int value.
 */
class SIntValue(value: Int) : SimpleNumericValue<Int>(length = 4, value = value)

/**
 * A signed long value.
 */
class SLongValue(value: Long) : SimpleNumericValue<Long>(length = 8, value = value)
