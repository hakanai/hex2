package garden.ephemeral.hex.binary.net

import garden.ephemeral.hex.binary.io.Path
import garden.ephemeral.hex.binary.io.platformFileSeparator

private val DriveLetterRegex = Regex("^([a-zA-Z])[:|]")

fun extractFileURLPath(url: String): String {
    require(url.startsWith("file:")) { "Invalid URL (no protocol)" }

    println("url = $url")

    var start = 5
    var pos = start
    while (url[pos] == '/') pos++
    val initialSlashes = pos - start

    start = pos

    var path: String

    when (initialSlashes) {
        0, 1, 3 -> path = url.substring(start).replace(platformFileSeparator, "/")

        2, 4, 5 -> throw UnsupportedOperationException("UNC file URLs not yet supported: $url")

        else -> throw IllegalArgumentException("Invalid URL (too many slashes): $url")
    }

    val match = DriveLetterRegex.matchAt(path, 0)
    path = if (match != null) {
        path.replace(DriveLetterRegex, "$1:")
    } else {
        "/$path"
    }

    return path
}

expect fun loadDataFromURL(url: String): ByteArray

expect fun pathOfFileURL(url: String): Path
