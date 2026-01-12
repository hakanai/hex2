package garden.ephemeral.hex.jna

import com.sun.jna.FunctionMapper
import com.sun.jna.Library
import com.sun.jna.Library.OPTION_FUNCTION_MAPPER
import com.sun.jna.Library.OPTION_TYPE_MAPPER
import com.sun.jna.Native
import com.sun.jna.TypeMapper
import com.sun.jna.win32.W32APIOptions
import garden.ephemeral.hex.jna.util.CompositeTypeMapper
import garden.ephemeral.hex.jna.util.UnmanglingFunctionMapper
import garden.ephemeral.hex.jna.util.loadNative
import garden.ephemeral.hex.jna.win32.util.W32APIBetterFunctionMapper
import garden.ephemeral.hex.jna.win32.util.W32APIExtraTypeMapper
import garden.ephemeral.hex.jna.win32.util.ordinals.Ordinal
import garden.ephemeral.hex.jna.win32.util.ordinals.OrdinalFunctionMapper
import garden.ephemeral.hex.jna.win32.util.ordinals.OrdinalInvocationMapper

private inline fun <reified T : Any> MutableMap<String, Any>.replaceValue(
    key: String,
    crossinline replacement: (original: T) -> T
) {
    computeIfPresent(key) { _, original ->
        if (original is T) {
            replacement(original)
        } else {
            original
        }
    }
}

/**
 * Options suitable for most Win32 libraries.
 */
private val UNMANGLING_OPTIONS: Map<String, Any> = buildMap {
    putAll(W32APIOptions.DEFAULT_OPTIONS)

    replaceValue<TypeMapper>(OPTION_TYPE_MAPPER) { original: TypeMapper ->
        CompositeTypeMapper(W32APIExtraTypeMapper(), original)
    }

    replaceValue<FunctionMapper>(OPTION_FUNCTION_MAPPER) { original: FunctionMapper ->
        var mapper = W32APIBetterFunctionMapper.equivalentTo(original)
        mapper = UnmanglingFunctionMapper(mapper)
        mapper.asFunctionMapper()
    }
}

/**
 * Options suitable for Win32 libraries using [@Ordinal][Ordinal] annotations to specify
 * function ordinals directly.
 */
private val ORDINAL_OPTIONS: Map<String, Any> = buildMap {
    putAll(W32APIOptions.DEFAULT_OPTIONS)

    replaceValue<TypeMapper>(OPTION_TYPE_MAPPER) { original: TypeMapper ->
        CompositeTypeMapper(W32APIExtraTypeMapper(), original)
    }

    replaceValue<FunctionMapper>(OPTION_FUNCTION_MAPPER) { original: FunctionMapper ->
        var mapper = W32APIBetterFunctionMapper.equivalentTo(original)
        mapper = UnmanglingFunctionMapper(mapper)
        mapper = OrdinalFunctionMapper(mapper)
        mapper.asFunctionMapper()
    }

    put(Library.OPTION_INVOCATION_MAPPER, OrdinalInvocationMapper)
}

/**
 * Like [loadNative], but it specifies the options appropriate for a Win32 library.
 */
inline fun <reified L : Library> loadNativeWin32(name: String): L = loadNativeWin32(name, L::class.java)

/**
 * This function is only here as an intermediate for the other overload.
 */
fun <L : Library> loadNativeWin32(name: String, interfaceClass: Class<L>): L =
    Native.load(name, interfaceClass, UNMANGLING_OPTIONS)

/**
 * Like [loadNative], but it specifies the options appropriate for a library
 * using ordinals to look up its functions.
 */
inline fun <reified L : Library> loadNativeWin32Ordinal(name: String): L = loadNativeWin32Ordinal(name, L::class.java)

/**
 * This function is only here as an intermediate for the other overload.
 */
fun <L : Library> loadNativeWin32Ordinal(name: String, interfaceClass: Class<L>): L =
    Native.load(name, interfaceClass, ORDINAL_OPTIONS)
