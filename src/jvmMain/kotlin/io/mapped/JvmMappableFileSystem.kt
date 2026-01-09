package garden.ephemeral.hex.io

import garden.ephemeral.hex.util.newDependent
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption

internal class JvmMappableFileSystem : MappableFileSystem {
    override fun mapReadOnly(path: Path): CloseableMappedFile =
        checkNotNull(FileChannel.open(path.internalPath, StandardOpenOption.READ))
            .newDependent { fileChannel -> JvmMappedFile(fileChannel = fileChannel) }
}
