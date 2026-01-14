package garden.ephemeral.hex.binary.net

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.binary.BinaryFactory
import java.io.IOException

/**
 * Opens a URL, returning the content as a binary.  If the URL happens
 * to be a `file` URL then it will memory map the file.  Otherwise
 * it will read the entire stream into memory and expose that.
 *
 * @param url the location of the binary.
 * @return the binary.
 * @throws IOException if an error occurs opening the URL.
 */
@Throws(IOException::class)
fun loadBinaryFromURL(url: String): Binary {
    if (url.startsWith("file:")) {
        return BinaryFactory.openFileAsBinary(pathOfFileURL(url))
    } else {
        val data = loadDataFromURL(url)
        return BinaryFactory.wrap(data)
    }
}
