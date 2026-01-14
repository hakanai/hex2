package garden.ephemeral.hex.binary.mapped

expect object MappedFileSystems {

    /**
     * A mapped file system which can open files on the local system.
     */
    val System: MappedFileSystem
}
