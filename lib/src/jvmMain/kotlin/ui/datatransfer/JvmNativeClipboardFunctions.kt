package garden.ephemeral.hex.ui.datatransfer

import garden.ephemeral.hex.viewer.BinaryFileState

private val SpacedHexFormat = HexFormat {
    bytes.byteSeparator = " "
}

actual fun createNativeClipEntryForBinarySelection(state: BinaryFileState, range: LongRange): Any {
    return compositeTransferable(
        lazyTempFileTransferable(
            prefix = "hex-copy",
            suffix = ".dat",
            writeFileData = { tempFile ->
                if (state.openState is BinaryFileState.Opened) {
                    (state.openState as BinaryFileState.Opened).mappedFile
                        .slice(byteRange = range)
                        .copyToFile(destinationFile = tempFile)
                } else {
                    TODO("How to handle the case where the file isn't open?")
                }
            },
        ),
        lazyTextTransferable(
            lazyFragments = {
                if (state.openState is BinaryFileState.Opened) {
                    val mappedFile = (state.openState as BinaryFileState.Opened).mappedFile
                    val firstChunkStart = (range.first / state.chunkSize) * state.chunkSize
                    val lastChunkStart = (range.last / state.chunkSize) * state.chunkSize
                    (firstChunkStart..lastChunkStart step state.chunkSize)
                        .asSequence()
                        .map { chunkStart ->
                            val startOffsetInChunk =
                                if (chunkStart == firstChunkStart) (range.first % state.chunkSize) else 0L
                            val endOffsetInChunk =
                                if (chunkStart == lastChunkStart) (range.last % state.chunkSize) else 0L
                            mappedFile.slice(byteRange = startOffsetInChunk..endOffsetInChunk)
                                .copyToNewByteArray()
                                .toHexString(format = SpacedHexFormat)
                        }
                } else {
                    TODO("How to handle the case where the file isn't open?")
                }
            },
            separator = SpacedHexFormat.bytes.byteSeparator,
        ),
    )

}
