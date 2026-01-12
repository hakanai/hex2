package garden.ephemeral.hex.jna.win32.util.ordinals

import com.sun.jna.NativeLibrary
import garden.ephemeral.hex.jna.util.BetterFunctionMapper
import java.lang.reflect.Method

/**
 * Function mapper which uses an explicit [@Ordinal][Ordinal] annotation on all methods,
 * which specifies where the function sits in the list of functions.
 *
 * @param fallback a fallback mapper to use when the annotation is not present.
 */
class OrdinalFunctionMapper(private val fallback: BetterFunctionMapper) : BetterFunctionMapper {
    override fun getFunctionName(library: NativeLibrary, method: Method, name: String): String {
        val function = ordinalFunctionLookup(library, method)
            ?: return fallback.getFunctionName(library, method, name)

        // There's a superb chance this will fail later,
        // but given the API of FunctionMapper, I can't do much.
        // TODO: I could have BetterFunctionMapper return Function instead,
        //       and push the problem one layer down?
        return function.name
    }
}
