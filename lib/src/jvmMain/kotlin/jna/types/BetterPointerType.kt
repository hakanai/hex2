package garden.ephemeral.hex.jna.types

import com.sun.jna.Memory
import com.sun.jna.Pointer
import com.sun.jna.PointerType
import garden.ephemeral.hex.jna.util.ImmutableException

/**
 * Alternative to JNA's built-in [PointerType], with the following improvements:
 * - The pointer is immutable.
 * - The pointer cannot be `null`.
 *   If you want a null in a pointer type, use `?` on your own type, and use an actual `null`.
 * - The data it points at may be set as immutable.
 *   Subclasses can obviously ignore this, but that's on them.
 * - We add a [value] property to get/set the value, with a proper type.
 *   Subclasses implement the two abstract methods to load or store it.
 *
 * @param pointer the pointer.
 * @param immutable if `true` (the default), the data the pointer points at will be immutable.
 */
abstract class BetterPointerType<V> : PointerType {
    private val immutable: Boolean

    /**
     * Internal constructor intended for only JNA to call.
     */
    internal constructor() : super() {
        this.immutable = true
    }
    constructor(pointer: Pointer, immutable: Boolean = true) : super(pointer) {
        this.immutable = immutable
    }

    /**
     * Alternate constructor which accepts the value and allocates some memory for you,
     * but you have to tell us how much.
     *
     * @param value the value.
     * @param valueSize the number of bytes that value will take to store.
     * @param immutable if `true` (the default), the data the pointer points at will be immutable.
     */
    constructor(value: V, valueSize: Long, immutable: Boolean = true) : this(
        pointer = Memory(valueSize),
        immutable = immutable
    ) {
        this.value = value
    }

    /**
     * The value stored at the memory pointed at by the pointer.
     *
     * Accessing this will copy data, so beware of performance issues if you do it a lot!
     *
     * Attempting to set the value will throw [ImmutableException] if this pointer
     * has been set to immutable.
     */
    var value: V
        get() {
            return loadValue(pointer = pointer)
        }
        set(value) {
            if (immutable) {
                throw ImmutableException()
            }
            storeValue(value, pointer)
        }

    /**
     * Overridden to load the value from a pointer.
     *
     * @param pointer the pointer.
     */
    abstract fun loadValue(pointer: Pointer): V

    /**
     * Overridden to store the value to a pointer.
     *
     * @param value the value.
     * @param pointer the pointer to copy the value to.
     */
    abstract fun storeValue(value: V, pointer: Pointer)

    /**
     * Overridden to assert that the pointer is not `null`.
     *
     * @throws IllegalStateException if the pointer was `null`.
     */
    final override fun getPointer(): Pointer {
        return checkNotNull(super.getPointer())
    }

    /**
     * Overridden to make the pointer itself immutable.
     *
     * @throws ImmutableException always.
     */
    final override fun setPointer(pointer: Pointer?): Nothing {
        throw ImmutableException()
    }

    final override fun toString(): String = "$pointer"
}

