package garden.ephemeral.hex.jna.util

import com.sun.jna.NativeLibrary
import java.lang.reflect.Method

/**
 * A function mapper which undoes the mangling Kotlin performs on function names.
 *
 * A workaround for this kind of exception:
 * ```
 * java.lang.UnsatisfiedLinkError: Error looking up function 'DwmSetWindowAttribute-qUAJ4Is':
 *     The specified procedure could not be found.
 * ````
 *
 * @param delegate the delegate mapper to pass to, after we do our unmangling.
 */
class UnmanglingFunctionMapper(internal val delegate: BetterFunctionMapper) : BetterFunctionMapper {
    override fun getFunctionName(library: NativeLibrary, method: Method, name: String): String {
        val newName = method.name.substringBefore('-')
        return delegate.getFunctionName(library, method, newName)
    }
}
