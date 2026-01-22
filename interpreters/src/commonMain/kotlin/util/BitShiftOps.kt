package garden.ephemeral.hex.interpreters.util

interface BitShiftOps<T> {
    infix fun shl(bitCount: Int): T
    infix fun shr(bitCount: Int): T
}
