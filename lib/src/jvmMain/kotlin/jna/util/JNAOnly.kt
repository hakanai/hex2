package garden.ephemeral.hex.jna.util

/**
 * Annotation to put on members which are only present for the sake of JNA to call them,
 * reflectively or otherwise.
 */
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CONSTRUCTOR)
@Retention(AnnotationRetention.BINARY)
@MustBeDocumented
annotation class JNAOnly
