package garden.ephemeral.hex.interpreters.numbers.integers.types

import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt16.Companion.wrap

fun Short.toUInt16(): UInt16 = toUShort().toUInt16()
fun UShort.toUInt16(): UInt16 = wrap()
