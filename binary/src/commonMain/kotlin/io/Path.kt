package garden.ephemeral.hex.binary.io

/**
 * Stand-in for JVM's [Path] but abstracted so that we could potentially make it multiplatform.
 */
interface Path {
    val name: String
    val parent: Path?
    val isAbsolute: Boolean

    fun toString(separator: String): String

    override fun toString(): String

    override fun equals(other: Any?): Boolean

    override fun hashCode(): Int
}
