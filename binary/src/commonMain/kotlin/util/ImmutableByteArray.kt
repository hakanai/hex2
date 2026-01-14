package garden.ephemeral.hex.binary.util

/**
 * A holder for an immutable byte array.
 * It just guards a normal [ByteArray]. If you use reflection to access that, you are a bad person.
 */
@JvmInline
value class ImmutableByteArray(private val contents: ByteArray) {
    val length: Int get() = contents.size
    operator fun get(index: Int): Byte = contents[index]
}