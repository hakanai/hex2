package garden.ephemeral.hex.binary

import java.nio.ByteBuffer
import java.util.concurrent.locks.ReadWriteLock
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.Volatile

/**
 * Binary which wraps a byte buffer.
 *
 * @property byteBuffer the wrapped byte buffer.
 */
internal class ByteBufferBinary(private val byteBuffer: ByteBuffer) : AbstractBinary() {
    /**
     * Will be set to `true` on `close()`.
     */
    @Volatile
    private var closed = false

    /**
     * A lock allowing multiple reading threads to get in at the same time, giving `close()` a way to determine
     * when all reads have finished. This is so that it can set the `closed` flag and clean the buffer,
     * while knowing that a read can't be half-completed.
     */
    private val lock: ReadWriteLock = ReentrantReadWriteLock()

    override fun length(): Long = byteBuffer.capacity().toLong()

    private inline fun <R : Any> withReadLock(block: () -> R): R {
        lock.readLock().lock()
        try {
            check(!closed) { "close() has already been called" }
            return block()
        } finally {
            lock.readLock().unlock()
        }
    }

    override fun readSpi(position: Long): Byte = withReadLock {
        byteBuffer.get(position.toInt())
    }

    override fun readSpi(position: Long, buffer: OutBuffer): Unit = withReadLock {
        if (byteBuffer.hasArray()) {
            buffer.write(
                data = byteBuffer.array(),
                dataIndex = byteBuffer.arrayOffset(),
                dataLength = buffer.remaining(),
            )
        } else {
            // not array-backed
            buffer.withDirectAccess { array, arrayOffset, arrayLength ->
                byteBuffer.get(
                    /* index = */ position.toInt(),
                    /* dst = */ array,
                    /* offset = */ arrayOffset,
                    /* length = */ arrayLength,
                )
            }
        }
    }

    override fun close() {
        lock.writeLock().lock()
        try {
            closed = true
        } finally {
            lock.writeLock().unlock()
        }
    }
}
