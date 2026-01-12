package garden.ephemeral.hex.jna.types

import com.sun.jna.Pointer
import garden.ephemeral.hex.jna.util.JNAOnly

/**
 * Special implementation of [BetterPointerType] for those cases where a pointer
 * is being abused as a value.
 *
 * The main point of extending it is just to add the meaning to your own pointer type.
 *
 * @param pointer the pointer.
 */
abstract class OpaquePointerType : BetterPointerType<Nothing> {
    @JNAOnly
    internal constructor() : super()
    constructor(pointer: Pointer) : super(Pointer.createConstant(Pointer.nativeValue(pointer)))

    override fun storeValue(value: Nothing, pointer: Pointer) {
        throw AssertionError("Should not be callable")
    }

    override fun loadValue(pointer: Pointer): Nothing {
        throw AssertionError("Should not be callable")
    }
}