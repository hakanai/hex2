package garden.ephemeral.hex.jna.util

/**
 * Exception thrown when calling a mutation method on an immutable object.
 */
class ImmutableException : UnsupportedOperationException("immutable reference")