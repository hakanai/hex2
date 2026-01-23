package garden.ephemeral.hex.testing.annotation

/**
 * Marker interface to put on classes which can be run as tests,
 * or on annotations which would be put on testable classes.
 *
 * This gives an additional hint to IDEs and the like, that a class is runnable.
 * Test frameworks these days are so varied that figuring this out programmatically
 * has become a hard problem.
 *
 * By the way, there is an IDEA plugin that helps with kotest specifically,
 * but not everyone uses it.
 */
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
expect annotation class Testable()
