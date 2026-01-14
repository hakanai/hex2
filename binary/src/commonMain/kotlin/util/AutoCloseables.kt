package garden.ephemeral.hex.binary.util

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

/**
 * Creates a closeable which closes the two provided closeables in the specified order.
 */
fun closingInOrder(closeable1: AutoCloseable, closeable2: AutoCloseable) = AutoCloseable {
    closeable2.use {
        closeable1.close()
    }
}

/**
 * Begins a block to initialise a new resource which is dependent on the resource it's called on.
 *
 * This is a sort of workaround for Kotlin's lack of a try-with-resources pattern.
 * If the factory fails, the receiver is closed for you automatically.
 * If the factory succeeds, the new resource is returned, and the caller is still responsible for closing that.
 *
 * This only lets you create one resource each time, but you can chain calls.
 *
 * The primary limitation is that if your resource depended on _two_ resources,
 * there would be no way to represent that.
 *
 * @receiver the existing resource.
 * @param factory a factory function which receives the existing resource, using it to create the new resource.
 * @param C1 the type of the existing resource.
 * @param C2 the type of the new resource.
 * @return the new resource.
 */
@OptIn(ExperimentalContracts::class)
fun <C1 : AutoCloseable, C2 : AutoCloseable> C1.newDependent(factory: (C1) -> C2): C2 {
    contract {
        callsInPlace(factory, InvocationKind.EXACTLY_ONCE)
    }

    val dependency = this
    var shouldCloseDependency = true
    return AutoCloseable {
        if (shouldCloseDependency) {
            dependency.close()
        }
    }.use {
        factory(this).also {
            shouldCloseDependency = false
        }
    }
}
