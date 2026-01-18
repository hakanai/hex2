package garden.ephemeral.hex.binary

/**
 * Wraps a byte array, returning it as a binary.
 *
 * @param array the byte array.
 * @return the binary.
 */
fun binaryWrapping(array: ByteArray): Binary {
    return ByteArrayBinary(array)
}

/**
 * Wraps a byte array, returning it as a binary.
 *
 * @param array the byte array.
 * @return the binary.
 */
@OptIn(ExperimentalUnsignedTypes::class)
fun binaryWrapping(array: UByteArray): Binary {
    return UByteArrayBinary(array)
}

/**
 * Creates a binary from a sequence of bytes.
 *
 * @param bytes the bytes.
 */
fun binaryOf(vararg bytes: Byte): Binary = binaryWrapping(byteArrayOf(*bytes))

/**
 * Creates a binary from a sequence of bytes.
 *
 * @param bytes the bytes.
 */
@OptIn(ExperimentalUnsignedTypes::class)
fun binaryOf(vararg bytes: UByte): Binary = binaryWrapping(ubyteArrayOf(*bytes))