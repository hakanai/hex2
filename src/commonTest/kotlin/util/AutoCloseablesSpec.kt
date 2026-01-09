package garden.ephemeral.hex.util

import kotlin.jvm.functions.Function2

fun main() {
    // TODO: Hammer down this API to something actually clean and useful.
    initializing {
        val innerResource = Resource { throw RuntimeException("Synthetic 1") }.closeOnFailure()

        val innerResource2 = OuterResource(innerResource) { throw RuntimeException("Synthetic 2") }.closeOnFailure()

        OuterResource(innerResource2, onClose = {})
    }.use { _ ->
        // some action
    }
}

class Resource(private val onClose: () -> Unit) : AutoCloseable {
    override fun close() = onClose()
}

class OuterResource(private val innerResource: AutoCloseable, private val onClose: () -> Unit) : AutoCloseable {
    override fun close() {
        var cause: Throwable? = null
        try {
            onClose()
        } catch (e: Exception) {
            cause = e
            throw e
        } finally {
            innerResource.closeFinally(cause)
        }
    }
}

private fun AutoCloseable?.closeFinally(cause: Throwable?): Unit = when {
    this == null -> {}
    cause == null -> close()
    else -> try {
        close()
    } catch (e: Throwable) {
        cause.addSuppressed(e)
    }
}

@Throws(java.lang.Exception::class)
fun <R, A : java.lang.AutoCloseable?, B : java.lang.AutoCloseable?> jUsing(
    a: A?,
    b: B?,
    block: Function2<A?, B?, R?>
): R? {
    a.use {
        b.use {
            return block.invoke(a, b)
        }
    }
}
