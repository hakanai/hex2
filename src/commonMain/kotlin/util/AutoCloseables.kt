package garden.ephemeral.hex.util

/**
 * Helper for chains of resource initialisation where each resource depends on the next.
 *
 * In these situations, you want to automatically close all intermediate resources if something
 * goes wrong, but if you do it unconditionally, the resource you return will have been closed
 * before anyone gets to use it.
 *
 * The implied relationship between the two resources is that when the outer resource is closed,
 * the inner resource is closed along with it. This is not enforced by us yet.
 *
 * @param CI the type of the inner resource.
 * @param CO the type of the outer resource.
 * @param factory a factory which, given the inner resource, creates the outer resource.
 * @return the newly created outer resource.
 */
fun <CI : AutoCloseable, CO : AutoCloseable> CI.letCloseable(factory: (CI) -> CO): CO {
    return ClearableAutoCloseable(this).use { clearable ->
        let(factory).also {
            clearable.clear()
        }
    }
}

private class ClearableAutoCloseable(delegate: AutoCloseable) : AutoCloseable {
    private var delegate: AutoCloseable? = delegate

    fun clear() {
        delegate = null
    }

    override fun close() {
        delegate?.close()
    }
}
