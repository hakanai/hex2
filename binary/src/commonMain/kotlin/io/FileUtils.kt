package garden.ephemeral.hex.binary.io

/**
 * Creates a temporary file in the default temp file location.
 *
 * @param prefix the prefix for the file.
 * @param suffix the suffix for the file.
 * @return the temp file.
 * @throws IOException
 */
expect fun createTempFile(prefix: String, suffix: String): Path

/**
 * Deletes the given path.
 *
 * (Not recursively.)
 */
expect fun deleteFile(file: Path)

/**
 * Reads all data from the given file.
 *
 * @param file the file.
 * @return the data.
 * @throws IOException
 */
expect fun readDataFromFile(file: Path): ByteArray

/**
 * Writes data to the given file.
 *
 * @param file the file.
 * @param data the data to write.
 * @throws IOException
 */
expect fun writeDataToFile(file: Path, data: ByteArray)
