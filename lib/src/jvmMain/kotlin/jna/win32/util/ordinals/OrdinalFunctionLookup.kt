package garden.ephemeral.hex.jna.win32.util.ordinals

import com.sun.jna.Function
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.NativeLibrary
import garden.ephemeral.hex.jna.win32.defs.Kernel32
import java.lang.reflect.Method

internal fun ordinalFunctionLookup(library: NativeLibrary, method: Method): Function? {
    val annotation: Ordinal = method.getAnnotation(Ordinal::class.java)
        ?: return null

    val ordinal = annotation.value

    // Because JNA don't let us get at the handle they already opened... :(
    // At least this API doesn't require me to free it?
    val hLibModule = Kernel32.GetModuleHandle(library.name)
    val pFunction = Kernel32.GetProcAddress(hLibModule, ordinal)

    // No accessor to get encoding out of the library. And also, Function doesn't get
    // the encoding setting out of options even if you provide the options!
    val encoding = library.options.getOrElse(Library.OPTION_STRING_ENCODING) {
        Native.getDefaultStringEncoding()
    } as String

    // I see Win32 code elsewhere passing `ALT_CONVENTION`, so I assume that is the
    // correct flags for this situation too.
    // Nasty: There is no way to pass options in here, so we have a hack elsewhere
    // which injects them during invocation.
    return Function.getFunction(pFunction, Function.ALT_CONVENTION, encoding)
}