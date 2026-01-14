package garden.ephemeral.hex.binary.util

/**
 * Returns a sequence where `separator` has been inserted between every consecutive pair of elements.
 *
 * @receiver the sequence to which to apply this operation.
 * @param separator the separator.
 * @return the new sequence.
 */
fun <T> Sequence<T>.intersperse(separator: T): Sequence<T> = sequence {
    val it = iterator()
    if (!it.hasNext()) return@sequence

    yield(it.next())
    while (it.hasNext()) {
        yield(separator)
        yield(it.next())
    }
}
