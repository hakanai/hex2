package garden.ephemeral.hex.jna.util

import com.sun.jna.FunctionMapper
import com.sun.jna.NativeLibrary
import java.lang.reflect.Method

/**
 * A better function mapper interface, where the name is passed along
 * when mapping, which allows mappers to be chained together more easily.
 */
interface BetterFunctionMapper {
    fun getFunctionName(library: NativeLibrary, method: Method, name: String): String

    /**
     * Converts to a FunctionMapper which starts the chain by getting the method name
     * and passing to our [getFunctionName] method.
     *
     * @return an implementation of [FunctionMapper].
     */
    fun asFunctionMapper(): FunctionMapper {
        return FunctionMapper { library, method -> getFunctionName(library, method, method.name) }
    }
}
