package garden.ephemeral.hex.binary.mapped

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.binary.io.IOException
import garden.ephemeral.hex.binary.io.Path
import garden.ephemeral.hex.binary.util.newDependent

/**
 * Opens a file, returning it as a binary.
 *
 * @param file the file.
 * @return the binary.
 * @throws IOException if the file could not be opened for reading.
 */
@Throws(IOException::class)
fun openFileAsBinary(file: Path): Binary = MappedFileSystems.System.mapReadOnly(file)
    .newDependent { MappedFileBinary(it) }
