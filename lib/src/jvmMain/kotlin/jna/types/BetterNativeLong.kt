package garden.ephemeral.hex.jna.types

import com.sun.jna.Native
import com.sun.jna.NativeLong

/**
 * Alternative to JNA's [NativeLong]:
 * - inherits the benefits from [BetterIntegerType].
 * - the value is always signed. If you want unsigned, use [BetterNativeULong].
 */
open class BetterNativeLong(value: Long = 0) :
    BetterIntegerType<BetterNativeLong>(Native.LONG_SIZE, value, unsigned = false)
