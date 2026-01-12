package garden.ephemeral.hex.jna.win32.util.ordinals

/**
 * Annotation to put on methods of a library interface which will be configured to use
 * [OrdinalFunctionMapper] to resolve function names, instead of some variation on the method name.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
annotation class Ordinal(val value: Int)
