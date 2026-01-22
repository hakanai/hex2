package garden.ephemeral.hex.binary.util

fun requireNonNegative(value: Int, name: String) =
    require(value >= 0) { "$name must be non-negative, but was: $value" }

fun requirePositive(value: Int, name: String) =
    require(value > 0) { "$name must be positive, but was: $value" }

fun requireNonNegative(value: Long, name: String) =
    require(value >= 0) { "$name must be non-negative, but was: $value" }

fun requirePositive(value: Long, name: String) =
    require(value > 0) { "$name must be positive, but was: $value" }

fun <V : Comparable<V>> requireInRange(value: V, range: ClosedRange<V>, name: String) =
    require(value in range) {
        "$name must be in range $range, but was $value"
    }

fun requireIndicesInRange(offset: Int, length: Int, array: ByteArray) =
    requireIndicesInRange(offset, length, array.size)

fun requireIndicesInRange(offset: Int, length: Int, size: Int) {
    requireNonNegative(offset, "offset")
    requireNonNegative(length, "length")
    requireNonNegative(size, "size")
    // checking offset + length > size, but want to avoid overflow
    if (offset > size - length) {
        throw IndexOutOfBoundsException("Range [$offset, ${offset + length}) out of bounds for size $size")
    }
}
