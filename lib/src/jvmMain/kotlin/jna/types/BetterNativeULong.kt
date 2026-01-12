package garden.ephemeral.hex.jna.types

import com.sun.jna.Native

/**
 * Alternative to JNA's [com.sun.jna.NativeLong]:
 * - inherits the benefits from [BetterIntegerType].
 * - the value is always unsigned. If you want signed, use [BetterNativeLong].
 */
open class BetterNativeULong(value: Long = 0) :
    BetterIntegerType<BetterNativeLong>(Native.LONG_SIZE, value, unsigned = true)
