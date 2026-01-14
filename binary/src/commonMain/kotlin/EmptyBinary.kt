package garden.ephemeral.hex.binary

/**
 * A binary with 0 bytes of content.
 */
class EmptyBinary : AbstractBinary() {
    override fun length(): Long {
        return 0
    }

    override fun readSpi(position: Long): Byte {
        throw IllegalStateException("position should have been checked")
    }

    override fun readSpi(position: Long, buffer: OutBuffer) {
        throw IllegalStateException("range should have been checked")
    }
}
