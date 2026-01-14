package garden.ephemeral.hex.binary

internal class ByteArrayBinary(private val byteArray: ByteArray) : AbstractBinary() {
    override fun length(): Long {
        return byteArray.size.toLong()
    }

    override fun readSpi(position: Long): Byte = byteArray[position.toInt()]

    override fun readSpi(position: Long, buffer: OutBuffer) {
        buffer.withDirectAccess { array, arrayOffset, arrayLength ->
            this.byteArray.copyInto(
                destination = array,
                destinationOffset = arrayOffset,
                startIndex = position.toInt(),
                endIndex = position.toInt() + arrayLength
            )
        }
    }
}
