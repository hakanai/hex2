package garden.ephemeral.hex.interpreters.util

interface DivisionOps<T> {
    operator fun div(other: T): T
    operator fun rem(other: T): T

    fun floorDiv(other: T): T
    fun mod(other: T): T
}
