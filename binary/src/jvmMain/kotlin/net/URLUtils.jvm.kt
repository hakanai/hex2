package garden.ephemeral.hex.binary.net

import garden.ephemeral.hex.binary.io.JvmPath
import garden.ephemeral.hex.binary.io.Path
import java.io.ByteArrayOutputStream
import java.net.URI
import java.net.URISyntaxException
import java.nio.file.Path as NioPath

actual fun pathOfFileURL(url: String): Path {
    require(url.startsWith("file:"))
    return try {
        val uri = URI(url)
        return JvmPath(NioPath.of(uri))
    } catch (e: URISyntaxException) {
        // Tolerance for bad URLs, but should not happen.
        // TODO: Better logger
        println("Illegal URI syntax in URL somehow: $url")
        e.printStackTrace()

        val extractedPath = extractFileURLPath(url)
        JvmPath(NioPath.of(extractedPath))
    }
}

actual fun loadDataFromURL(url: String): ByteArray {
    val url = URI(url).toURL()
    return ByteArrayOutputStream().use { outputStream ->
        url.openStream().use { inputStream ->
            val buf = ByteArray(16 * 1024)
            var bytesRead: Int
            while ((inputStream.read(buf).also { bytesRead = it }) != -1) {
                outputStream.write(buf, 0, bytesRead)
            }
        }
        outputStream.toByteArray()
    }
}
