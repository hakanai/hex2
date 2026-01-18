package garden.ephemeral.hex.interpreters.util

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.primitives.Primitives

/**
 * Little Endian utilities.
 */
object BigEndian {
    fun getShort(binary: Binary, position: Long): Short = Primitives.getShort(
        binary.read(position),
        binary.read(position + 1)
    )

    fun getUShort(binary: Binary, position: Long): UShort = Primitives.getUShort(
        binary.read(position),
        binary.read(position + 1)
    )

    @JvmStatic
    fun getInt(binary: Binary, position: Long): Int = Primitives.getInt(
        binary.read(position),
        binary.read(position + 1),
        binary.read(position + 2),
        binary.read(position + 3)
    )

    @JvmStatic
    fun getUInt(binary: Binary, position: Long): UInt = Primitives.getUInt(
        binary.read(position),
        binary.read(position + 1),
        binary.read(position + 2),
        binary.read(position + 3)
    )

    @JvmStatic
    fun getLong(binary: Binary, position: Long): Long = Primitives.getLong(
        binary.read(position),
        binary.read(position + 1),
        binary.read(position + 2),
        binary.read(position + 3),
        binary.read(position + 4),
        binary.read(position + 5),
        binary.read(position + 6),
        binary.read(position + 7)
    )

    fun getULong(binary: Binary, position: Long): ULong = Primitives.getULong(
        binary.read(position),
        binary.read(position + 1),
        binary.read(position + 2),
        binary.read(position + 3),
        binary.read(position + 4),
        binary.read(position + 5),
        binary.read(position + 6),
        binary.read(position + 7)
    )
}
