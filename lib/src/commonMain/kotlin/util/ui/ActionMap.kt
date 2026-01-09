package garden.ephemeral.hex.util.ui

/**
 * A map to look up actions by key.
 */
class ActionMap(
    private val parent: ActionMap? = null,
    builderAction: MutableMap<Key, Action>.() -> Unit
) {
    private val storage: Map<Key, Action> = buildMap(builderAction)

    operator fun get(key: Key): Action = storage.getOrElse(key = key) {
        parent?.get(key) ?: throw IllegalArgumentException("Key $key not found in action map")
    }

    @JvmInline
    value class Key(private val diagnosticName: String) {
        override fun toString() = diagnosticName
    }
}
