package garden.ephemeral.hex.interpreters.numbers.integers.types

val x = 0.toUByte().plus(0UL)

fun UByte.plus(other: UInt128): UInt128 = toUInt128().plus(other)
fun UShort.plus(other: UInt128): UInt128 = toUInt128().plus(other)
fun UInt.plus(other: UInt128): UInt128 = toUInt128().plus(other)
fun ULong.plus(other: UInt128): UInt128 = toUInt128().plus(other)

fun UByte.minus(other: UInt128): UInt128 = toUInt128().minus(other)
fun UShort.minus(other: UInt128): UInt128 = toUInt128().minus(other)
fun UInt.minus(other: UInt128): UInt128 = toUInt128().minus(other)
fun ULong.minus(other: UInt128): UInt128 = toUInt128().minus(other)

fun UByte.times(other: UInt128): UInt128 = toUInt128().times(other)
fun UShort.times(other: UInt128): UInt128 = toUInt128().times(other)
fun UInt.times(other: UInt128): UInt128 = toUInt128().times(other)
fun ULong.times(other: UInt128): UInt128 = toUInt128().times(other)

fun UByte.div(other: UInt128): UInt128 = toUInt128().div(other)
fun UShort.div(other: UInt128): UInt128 = toUInt128().div(other)
fun UInt.div(other: UInt128): UInt128 = toUInt128().div(other)
fun ULong.div(other: UInt128): UInt128 = toUInt128().div(other)

fun UByte.rem(other: UInt128): UInt128 = toUInt128().rem(other)
fun UShort.rem(other: UInt128): UInt128 = toUInt128().rem(other)
fun UInt.rem(other: UInt128): UInt128 = toUInt128().rem(other)
fun ULong.rem(other: UInt128): UInt128 = toUInt128().rem(other)

fun UByte.floorDiv(other: UInt128): UInt128 = toUInt128().floorDiv(other)
fun UShort.floorDiv(other: UInt128): UInt128 = toUInt128().floorDiv(other)
fun UInt.floorDiv(other: UInt128): UInt128 = toUInt128().floorDiv(other)
fun ULong.floorDiv(other: UInt128): UInt128 = toUInt128().floorDiv(other)

fun UByte.mod(other: UInt128): UInt128 = toUInt128().mod(other)
fun UShort.mod(other: UInt128): UInt128 = toUInt128().mod(other)
fun UInt.mod(other: UInt128): UInt128 = toUInt128().mod(other)
fun ULong.mod(other: UInt128): UInt128 = toUInt128().mod(other)
