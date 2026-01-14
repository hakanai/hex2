package garden.ephemeral.hex.binary.io

import java.nio.file.Files

actual fun createTempFile(prefix: String, suffix: String): Path =
    JvmPath(Files.createTempFile(prefix, suffix))

actual fun deleteFile(file: Path) = Files.delete((file as JvmPath).internalPath)

actual fun readDataFromFile(file: Path): ByteArray =
    Files.readAllBytes((file as JvmPath).internalPath)

actual fun writeDataToFile(file: Path, data: ByteArray) {
    Files.write((file as JvmPath).internalPath, data)
}
