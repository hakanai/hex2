@file:Suppress("FunctionName", "SpellCheckingInspection")

package garden.ephemeral.hex.jna.win32.defs

import com.sun.jna.Native
import com.sun.jna.Pointer

/**
 * Tests if a value is valid for [MAKEINTRESOURCE].
 * Essentially equates to i is a short, and not negative.
 * ```
 * #define IS_INTRESOURCE(_r) ((((ULONG_PTR)(_r)) >> 16) == 0)
 * ```
 */
fun IS_INTRESOURCE(i: Int): Boolean {
    return (i shr 16) == 0
}

/**
 * Converts an integer value to a resource type compatible with the resource-management functions.
 * This macro is used in place of a string containing the name of the resource.
 *
 * ```
 * #define MAKEINTRESOURCEA(i) ((LPSTR)((ULONG_PTR)((WORD)(i))))
 * #define MAKEINTRESOURCEW(i) ((LPWSTR)((ULONG_PTR)((WORD)(i))))
 * #ifdef UNICODE
 * #define MAKEINTRESOURCE  MAKEINTRESOURCEW
 * #else
 * #define MAKEINTRESOURCE  MAKEINTRESOURCEA
 * #endif // !UNICODE
 * ```
 */
fun MAKEINTRESOURCE(i: Int): String {
    // Deliberately casts down to truncate the value, and then back up.
    val ulongPtr = ULONG_PTR(i.toUShort().toULong())
    val pointer = ulongPtr.toPointer()

    // Matches what JNA checks
    return if (java.lang.Boolean.getBoolean("w32.ascii")) {
        LPSTR(pointer).value
    } else {
        LPWSTR(pointer).value
    }
}

/**
 * Magic value for an invalid handle.
 */
val INVALID_HANDLE_VALUE = HANDLE(Pointer.createConstant(if (Native.POINTER_SIZE == 8) -1 else 0xFFFFFFFFL))
