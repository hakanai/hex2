package garden.ephemeral.hex.jna.types

import com.sun.jna.FromNativeContext
import com.sun.jna.IntegerType
import garden.ephemeral.hex.jna.util.ImmutableException
import garden.ephemeral.hex.jna.win32.defs.DWORD

/**
 * Alternative subclass to JNA's [IntegerType] with the following improvements:
 * - the value is immutable.
 * - those missing methods from [Number], not defined on [IntegerType], are implemented.
 * - new methods to convert to unsigned types.
 * - implements `Comparable<BetterIntegerType<T>>` so that subclasses don't have to.
 */
abstract class BetterIntegerType<T : BetterIntegerType<T>>(size: Int, value: Long = 0, unsigned: Boolean = false) :
    IntegerType(size, value, unsigned), Comparable<BetterIntegerType<T>> {

    private val immutable = true

    fun toUByte(): UByte = toByte().toUByte()

    fun toUShort(): UShort = toShort().toUShort()

    fun toUInt(): UInt = toInt().toUInt()

    fun toULong(): ULong = toLong().toULong()

    override fun toByte(): Byte = toInt().toByte()

    override fun toShort(): Short = toInt().toShort()

    override fun setValue(value: Long) {
        // Will be `false` for call from superclass constructor
        if (immutable) {
            throw ImmutableException()
        }
        super.setValue(value)
    }

    private val converter: (Any?) -> Any by lazy {
        val nullDefault = when (nativeType()) {
            Byte::class.javaObjectType -> 0.toByte()
            Short::class.javaObjectType -> 0.toShort()
            Int::class.javaObjectType -> 0
            Long::class.javaObjectType -> 0L
            else -> error("Unsupported native type: ${nativeType()}")
        }

        val constructor = this::class.constructors
            .singleOrNull { it.parameters.size == 1 }
            ?: error("Expected single-parameter constructor on ${javaClass.simpleName}")

        val unsignedConverter: (Any) -> Any = when (constructor.parameters[0].type) {
            ULong::class -> { v -> (v as Long).toULong() }
            UInt::class -> { v -> (v as Int).toUInt() }
            UShort::class -> { v -> (v as Short).toUShort() }
            UByte::class -> { v -> (v as Byte).toUByte() }
            else -> { v -> v }
        }

        // Return complete conversion function
        { nativeValue ->
            val value = nativeValue ?: nullDefault
            val converted = unsignedConverter(value)
            constructor.call(converted)
        }
    }

    final override fun fromNative(nativeValue: Any?, context: FromNativeContext?): Any {
        val x = DWORD::class.java.constructors[0].parameterTypes
        return converter(nativeValue)
    }

    final override fun nativeType(): Class<*>? {
        return super.nativeType()
    }

    final override fun toNative():  Any? {
        return super.toNative()
    }

    override fun compareTo(other: BetterIntegerType<T>): Int = compare<BetterIntegerType<T>>(this, other)
}
