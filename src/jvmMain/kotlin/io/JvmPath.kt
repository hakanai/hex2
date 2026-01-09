package garden.ephemeral.hex.io

import kotlin.io.path.name

actual class Path internal constructor(internal val internalPath: java.nio.file.Path) {
    actual val name: String get() = internalPath.name
    actual val parent: Path? get() = internalPath.parent?.let { Path(internalPath = it) }
    actual val isAbsolute: Boolean get() = internalPath.isAbsolute

    actual override fun toString(): String {
        return "Path($internalPath)"
    }

    actual override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Path) return false

        return toString() == other.toString()
    }

    actual override fun hashCode(): Int {
        return toString().hashCode()
    }

    actual companion object {
        actual operator fun invoke(first: String, vararg more: String): Path = Path(java.nio.file.Path.of(first, *more))

        actual fun createTempFile(prefix: String, suffix: String): Path = Path(java.nio.file.Files.createTempFile(prefix, suffix))
    }
}
