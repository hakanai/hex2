package garden.ephemeral.hex.binary.io

import java.nio.file.Path as NioPath

actual fun Path(first: String, vararg more: String): Path =
    JvmPath(NioPath.of(first, *more))
