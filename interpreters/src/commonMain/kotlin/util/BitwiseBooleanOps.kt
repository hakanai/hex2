package garden.ephemeral.hex.interpreters.util

interface BitwiseBooleanOps<T> {
    infix fun and(other: T): T

    /**
     * Performs a bitwise OR operation between the two values.
     */
    infix fun or(other: T): T

    /**
     * Performs a bitwise XOR operation between the two values.
     */
    infix fun xor(other: T): T

    /**
     * Inverts the bits in this value.
     */
    operator fun inv(): T
}
