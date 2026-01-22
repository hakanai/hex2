package garden.ephemeral.hex.interpreters.util

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.binary.readToNewBuffer
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt128
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt16
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt16.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt32
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt32.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt64
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt64.Companion.wrap

/**
 * Little Endian utilities.
 */
object LittleEndian {
    fun getSInt16(binary: Binary, position: Long): Short {
        val buffer = binary.readToNewBuffer(position, 2)
        return (buffer[0].toUByte().toInt() or
                (buffer[1].toUByte().toInt() shl 8)
                ).toShort()
    }

    fun getUInt16(binary: Binary, position: Long): UInt16 =
        getSInt16(binary, position).toUShort().wrap()

    private fun bytesToInt(buffer: ByteArray, offset: Int): Int =
        buffer[offset].toUByte().toInt() or
                (buffer[offset + 1].toUByte().toInt() shl 8) or
                (buffer[offset + 2].toUByte().toInt() shl 16) or
                (buffer[offset + 3].toUByte().toInt() shl 24)

    fun getSInt32(binary: Binary, position: Long): Int {
        val buffer = binary.readToNewBuffer(position, 4)
        return bytesToInt(buffer = buffer, offset = 0)
    }

    fun getUInt32(binary: Binary, position: Long): UInt32 =
        getSInt32(binary, position).toUInt().wrap()

    private fun bytesToLong(buffer: ByteArray, offset: Int): Long {
        val low = bytesToInt(buffer = buffer, offset = offset)
        val high = bytesToInt(buffer = buffer, offset = offset + 4)
        return low.toLong() or (high.toLong() shl 32)
    }

    fun getSInt64(binary: Binary, position: Long): Long {
        val buffer = binary.readToNewBuffer(position, 8)
        return bytesToLong(buffer = buffer, offset = 0)
    }

    fun getUInt64(binary: Binary, position: Long): UInt64 =
        getSInt64(binary, position).toULong().wrap()

    // no SInt128 type yet

    fun getUInt128(binary: Binary, position: Long): UInt128 {
        val buffer = binary.readToNewBuffer(position, 16)
        val low = bytesToLong(buffer = buffer, offset = 0).toULong()
        val high = bytesToLong(buffer = buffer, offset = 8).toULong()
        return UInt128(high = high, low = low)
    }
}
