package garden.ephemeral.hex.binary.io

/**
 * Abstract helper class for implementing [Path].
 */
abstract class AbstractPath : Path {

    abstract fun toStringImpl(separator: String): String

    final override fun toString(separator: String): String = toStringImpl(separator)

    final override fun toString(): String = toStringImpl(platformFileSeparator)
}
