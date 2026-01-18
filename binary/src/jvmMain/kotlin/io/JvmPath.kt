package garden.ephemeral.hex.binary.io

import kotlin.io.path.name
import java.nio.file.Path as NioPath

class JvmPath internal constructor(internal val internalPath: NioPath) : AbstractPath() {
    override val name: String get() = internalPath.name
    override val parent: JvmPath? get() = internalPath.parent?.let { JvmPath(internalPath = it) }
    override val isAbsolute: Boolean get() = internalPath.isAbsolute

    override fun toStringImpl(separator: String): String {
        val allParts = buildList {
            add(internalPath.root.toString().removeSuffix(platformFileSeparator))
            addAll(internalPath)
        }
        return allParts.joinToString(separator = separator)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is JvmPath) return false

        return internalPath == other.internalPath
    }

    override fun hashCode(): Int {
        return toString().hashCode()
    }
}