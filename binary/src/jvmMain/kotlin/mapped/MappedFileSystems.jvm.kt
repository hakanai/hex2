package garden.ephemeral.hex.binary.mapped

actual object MappedFileSystems {
    actual val System: MappedFileSystem get() = JvmMappedFileSystem()
}