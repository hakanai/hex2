package garden.ephemeral.hex.interpreters.util

interface BitCountOps<T> {
    fun countOneBits(): Int
    fun countLeadingZeroBits(): Int
    fun countTrailingZeroBits(): Int
    fun takeHighestOneBit(): T
    fun takeLowestOneBit(): T
}
