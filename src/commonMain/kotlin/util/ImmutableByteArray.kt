package garden.ephemeral.hex.util

@JvmInline
value class ImmutableByteArray(private val contents: ByteArray) {
    val length: Int get() = contents.size
    operator fun get(index: Int): Byte = contents[index]
}