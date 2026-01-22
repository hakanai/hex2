package garden.ephemeral.hex.interpreters.util

interface AdditionOps<T> {
    operator fun plus(other: T): T
}
