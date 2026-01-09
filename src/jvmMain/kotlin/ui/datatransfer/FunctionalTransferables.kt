package garden.ephemeral.hex.ui.datatransfer

import garden.ephemeral.hex.io.Path
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.awt.datatransfer.UnsupportedFlavorException

/**
 * A transferable which exports some data into a temp file before returning that file as a Java file list.
 */
fun tempFileTransferable(
    private val prefix: String,
    private val suffix: String,
    private val writeFileData: (Path) -> Unit,
): Transferable = FunctionalTransferable(
    flavor = DataFlavor.javaFileListFlavor,
    createTransferData = {
        val tempFile = Path.createTempFile(prefix = prefix, suffix = suffix)
        writeFileData(tempFile)
        listOf(tempFile)
    }
)
