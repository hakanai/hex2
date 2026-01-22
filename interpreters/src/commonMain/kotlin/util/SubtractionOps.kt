package garden.ephemeral.hex.interpreters.util

interface SubtractionOps<T> {
    operator fun minus(other: T): T
}
