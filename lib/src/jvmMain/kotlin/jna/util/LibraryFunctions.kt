package garden.ephemeral.hex.jna.util

import com.sun.jna.Library
import com.sun.jna.Native

/**
 * Alternative to `Native.load()` to remove the pesky need to pass the interface you want returned.
 * Would have done it as an extension function, but that doesn't work for classes imported from Java.
 * (Native Kotlin JNA when?)
 */
inline fun <reified L : Library> loadNative(name: String, options: Map<String, Any>): L =
    Native.load(name, L::class.java, options)

