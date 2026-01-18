package garden.ephemeral.hex.interpreters

/**
 * Base class for implementing values.
 */
abstract class AbstractValue : Value {
    /**
     * Implemented by subclasses to describe the value for when the
     * value is printed in the logs, or being viewed via a debugger.
     *
     * @param add a function passed down which can be used to
     *        append any relevant values.
     */
    abstract fun dumpDiagnostics(add: (name: String, value: Any) -> Unit)

    final override fun toString(): String = buildString {
        append(this::class.simpleName).append('(')
        var firstPropertyAppended = false
        dumpDiagnostics { name, value ->
            if (firstPropertyAppended) {
                append(", ")
            }
            append(name).append('=').append(value)
            firstPropertyAppended = true
        }
        append(')')
    }
}