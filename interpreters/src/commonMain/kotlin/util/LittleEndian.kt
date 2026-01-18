package garden.ephemeral.hex.interpreters.util

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.primitives.Primitives

/**
 * Little Endian utilities.
 */
object LittleEndian {
    fun getShort(binary: Binary, position: Long): Short = Primitives.getShort(
        binary.read(position + 1),
        binary.read(position)
    )

    fun getUShort(binary: Binary, position: Long): UShort = Primitives.getUShort(
        binary.read(position + 1),
        binary.read(position)
    )

    fun getInt(binary: Binary, position: Long): Int = Primitives.getInt(
        binary.read(position + 3),
        binary.read(position + 2),
        binary.read(position + 1),
        binary.read(position)
    )

    fun getUInt(binary: Binary, position: Long): UInt = Primitives.getUInt(
        binary.read(position + 3),
        binary.read(position + 2),
        binary.read(position + 1),
        binary.read(position)
    )

    fun getLong(binary: Binary, position: Long): Long = Primitives.getLong(
        binary.read(position + 7),
        binary.read(position + 6),
        binary.read(position + 5),
        binary.read(position + 4),
        binary.read(position + 3),
        binary.read(position + 2),
        binary.read(position + 1),
        binary.read(position)
    )

    fun getULong(binary: Binary, position: Long): ULong = Primitives.getULong(
        binary.read(position + 7),
        binary.read(position + 6),
        binary.read(position + 5),
        binary.read(position + 4),
        binary.read(position + 3),
        binary.read(position + 2),
        binary.read(position + 1),
        binary.read(position)
    )
}
