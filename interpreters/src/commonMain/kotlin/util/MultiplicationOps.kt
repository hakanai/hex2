package garden.ephemeral.hex.interpreters.util

interface MultiplicationOps<T> {
    operator fun times(other: T): T
}
