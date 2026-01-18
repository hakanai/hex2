package garden.ephemeral.hex.interpreters.numbers.integers

import garden.ephemeral.hex.interpreters.numbers.SimpleNumericValue

/**
 * An unsigned byte value.
 */
class UByteValue(value: UByte) : SimpleNumericValue<UByte>(length = 1, value = value)

/**
 * An unsigned short value.
 */
class UShortValue(value: UShort) : SimpleNumericValue<UShort>(length = 2, value = value)

/**
 * An unsigned int value.
 */
class UIntValue(value: UInt) : SimpleNumericValue<UInt>(length = 4, value = value)

/**
 * An unsigned long value.
 */
class ULongValue(value: ULong) : SimpleNumericValue<ULong>(length = 8, value = value)