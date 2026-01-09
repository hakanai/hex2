package garden.ephemeral.hex.io

expect class Path {
    val name: String
    val parent: Path?
    val isAbsolute: Boolean

    override fun toString(): String

    override fun equals(other: Any?): Boolean

    override fun hashCode(): Int

    companion object {
        operator fun invoke(first: String, vararg more: String): Path

        fun createTempFile(prefix: String, suffix: String): Path
    }
}
