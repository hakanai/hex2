package garden.ephemeral.hex.binary.mapped

import garden.ephemeral.hex.binary.io.JvmPath
import garden.ephemeral.hex.binary.io.Path
import garden.ephemeral.hex.binary.util.newDependent
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption

/**
 * JVM implementation of a mapped filesystem.
 */
internal class JvmMappedFileSystem : MappedFileSystem {
    override fun mapReadOnly(path: Path): CloseableMappedFile =
        checkNotNull(FileChannel.open((path as JvmPath).internalPath, StandardOpenOption.READ))
            .newDependent { FileChannelMappedFile(it) }
}
