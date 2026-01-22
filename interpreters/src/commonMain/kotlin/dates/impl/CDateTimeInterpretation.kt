package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.dates.Epoch
import garden.ephemeral.hex.interpreters.dates.InstantValue
import garden.ephemeral.hex.interpreters.dates.UnnormalizedDuration
import garden.ephemeral.hex.interpreters.util.BigEndian
import garden.ephemeral.hex.interpreters.util.LittleEndian
import kotlinx.datetime.DateTimeUnit

private fun createCTime(length: Long, offset: Long) = InstantValue(
    length = length,
    epoch = Epoch.UNIX,
    offset = UnnormalizedDuration(value = offset, units = DateTimeUnit.SECOND),
)

private fun createCTime32(offset: Long) = createCTime(4, offset)

internal fun interpretCTimeBE32(binary: Binary, position: Long): InstantValue {
    // Value is the number of seconds intervals since January 1, 1970 (UTC)
    val offset = BigEndian.getSInt32(binary, position).toLong()
    return createCTime32(offset)
}

internal fun interpretCTimeLE32(binary: Binary, position: Long): InstantValue {
    // Value is the number of seconds intervals since January 1, 1970 (UTC)
    val offset = LittleEndian.getSInt32(binary, position).toLong()
    return createCTime32(offset)
}

private fun createCTime64(offset: Long) = createCTime(8, offset)

internal fun interpretCTimeBE64(binary: Binary, position: Long): InstantValue {
    // Value is the number of seconds intervals since January 1, 1970 (UTC)
    val offset = BigEndian.getSInt64(binary, position)
    return createCTime64(offset)
}

internal fun interpretCTimeLE64(binary: Binary, position: Long): InstantValue {
    // Value is the number of seconds intervals since January 1, 1970 (UTC)
    val offset = LittleEndian.getSInt64(binary, position)
    return createCTime64(offset)
}
