package garden.ephemeral.hex.io.mapped

import garden.ephemeral.hex.io.Path
import garden.ephemeral.hex.util.newDependent
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption

actual fun createPlatformMappedFileSystem(): MappableFileSystem = JvmMappableFileSystem()

/**
 * JVM implementation of a mappable filesystem.
 */
private class JvmMappableFileSystem : MappableFileSystem {
    override fun mapReadOnly(path: Path): CloseableMappedFile =
        checkNotNull(FileChannel.open(path.internalPath, StandardOpenOption.READ))
            .newDependent { FileChannelMappedFile(it) }
}
