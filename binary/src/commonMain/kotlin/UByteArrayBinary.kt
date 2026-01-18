package garden.ephemeral.hex.binary

@OptIn(ExperimentalUnsignedTypes::class)
internal class UByteArrayBinary(private val ubyteArray: UByteArray) : AbstractBinary() {
    override fun length(): Long = ubyteArray.size.toLong()

    override fun readSpi(position: Long): Byte = ubyteArray[position.toInt()].toByte()

    override fun readSpi(position: Long, buffer: OutBuffer) =
        buffer.write(ubyteArray, position.toInt(), buffer.remaining())
}
