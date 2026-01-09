package garden.ephemeral.hex.ui.datatransfer

import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable

/**
 * Helper base class for implementing transferables.
 */
abstract class AbstractTransferable : Transferable {

    // Here so subclasses will get `Array<out DataFlavor>` instead of `Array<out DataFlavor?>?`
    abstract override fun getTransferDataFlavors(): Array<out DataFlavor>

    final override fun isDataFlavorSupported(flavor: DataFlavor?): Boolean = transferDataFlavors.contains(flavor)
}
