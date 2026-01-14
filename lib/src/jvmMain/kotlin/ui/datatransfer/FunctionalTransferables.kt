package garden.ephemeral.hex.ui.datatransfer

import garden.ephemeral.hex.binary.io.Path
import garden.ephemeral.hex.binary.io.createTempFile
import garden.ephemeral.hex.binary.util.intersperse
import garden.ephemeral.hex.io.inputStream
import garden.ephemeral.hex.io.joinToReader
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.DataFlavor.javaJVMLocalObjectMimeType
import java.awt.datatransfer.Transferable
import java.awt.datatransfer.UnsupportedFlavorException

/**
 * A transferable where the text has not been gathered up-front, but is done some time later,
 * when you actually paste it somewhere.
 *
 * @param lazyFragments a function which will generate the fragments making up the text.
 * @param separator a separator placed between those fragments.
 * @return the transferable.
 */
fun lazyTextTransferable(lazyFragments: () -> Sequence<String>, separator: String = ""): Transferable {
    val textFragments by lazy { lazyFragments().intersperse(separator) }
    return compositeTransferable(
        functionalTransferable(
            flavor = DataFlavor("text/plain;class=java.io.Reader"),
            createTransferData = {
                textFragments.joinToReader()
            },
        ),
        functionalTransferable(
            flavors = listOf(
                DataFlavor("text/plain;class=java.lang.String"),
                DataFlavor("${javaJVMLocalObjectMimeType};class=java.lang.String"),
            ),
            createTransferData = {
                textFragments.joinToString()
            }
        ),
        functionalTransferable(
            flavor = DataFlavor("text/plain;charset=UTF-8;class=java.io.InputStream"),
            createTransferData = {
                textFragments.joinToReader().inputStream()
            }
        ),
    )
}

/**
 * A transferable which exports some data into a temp file before returning that file as a Java file list.
 *
 * @param prefix the prefix for the temp file's name.
 * @param suffix the suffix for the temp file's name.
 * @param writeFileData a function which will be called to write data into the file.
 * @return the transferable.
 */
fun lazyTempFileTransferable(
    prefix: String,
    suffix: String,
    writeFileData: (Path) -> Unit,
): Transferable = functionalTransferable(
    flavor = DataFlavor.javaFileListFlavor,
    createTransferData = {
        val tempFile = createTempFile(prefix = prefix, suffix = suffix)
        writeFileData(tempFile)
        listOf(tempFile)
    }
)

/**
 * A transferable made up of multiple other transferables, each providing a different view of the data.
 *
 * @param components the individual transferables making up the whole.
 *   As a general rule, the more "rich" flavors should be listed first.
 * @return the composite transferable.
 */
fun compositeTransferable(vararg components: Transferable) : Transferable = compositeTransferable(components.toList())

/**
 * A transferable made up of multiple other transferables, each providing a different view of the data.
 *
 * @param components the individual transferables making up the whole.
 *   As a general rule, the more "rich" flavors should be listed first.
 * @return the composite transferable.
 */
fun compositeTransferable(components: List<Transferable>) : Transferable =
    object : AbstractTransferable() {
        override fun getTransferDataFlavors(): Array<out DataFlavor> = components
            .flatMap { it.transferDataFlavors.asSequence() }
            .toTypedArray()

        override fun getTransferData(flavor: DataFlavor?): Any = components
            .firstOrNull { it.isDataFlavorSupported(flavor) }
            ?.getTransferData(flavor)
            ?: throw UnsupportedFlavorException(flavor)
    }
