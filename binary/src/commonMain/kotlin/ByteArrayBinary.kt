package garden.ephemeral.hex.binary

internal class ByteArrayBinary(private val byteArray: ByteArray) : AbstractBinary() {
    override fun length(): Long = byteArray.size.toLong()

    override fun readSpi(position: Long): Byte = byteArray[position.toInt()]

    override fun readSpi(position: Long, buffer: OutBuffer) =
        buffer.write(byteArray, position.toInt(), buffer.remaining())
}
