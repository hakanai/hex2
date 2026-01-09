package garden.ephemeral.hex.ui.datatransfer

import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.awt.datatransfer.UnsupportedFlavorException

/**
 * A transferable made up of functions which should hopefully allow composing them more easily.
 */
private class FunctionalTransferable(
    private val flavors: List<DataFlavor>,
    private val createTransferData: () -> Any,
) : AbstractTransferable() {
    override fun getTransferDataFlavors(): Array<out DataFlavor> = flavors.toTypedArray()

    override fun getTransferData(flavor: DataFlavor?): Any =
        if (isDataFlavorSupported(flavor)) {
            createTransferData()
        } else {
            throw UnsupportedFlavorException(flavor)
        }
}

/**
 * Creates a functional transferable.
 *
 * @param flavor the single flavor this transferable will accept.
 * @param createTransferData a function which will be called to create the transfer data if
 *   that flavor is requested.
 */
fun functionalTransferable(
    flavor: DataFlavor,
    createTransferData: () -> Any,
): Transferable = functionalTransferable(listOf(flavor), createTransferData)

/**
 * Creates a functional transferable.
 *
 * @param flavors the multiple flavor this transferable will accept.
 * @param createTransferData a function which will be called to create the transfer data if
 *   any of those flavors are requested.
 */
fun functionalTransferable(
    flavors: List<DataFlavor>,
    createTransferData: () -> Any,
): Transferable = FunctionalTransferable(flavors, createTransferData)
