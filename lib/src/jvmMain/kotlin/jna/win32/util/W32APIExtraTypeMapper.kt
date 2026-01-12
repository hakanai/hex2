package garden.ephemeral.hex.jna.win32.util

import com.sun.jna.DefaultTypeMapper
import com.sun.jna.FromNativeConverter
import com.sun.jna.ToNativeConverter
import com.sun.jna.platform.EnumConverter
import garden.ephemeral.hex.jna.win32.defs.UxTheme

/**
 * Type mapper containing a few additional types we declared.
 */
class W32APIExtraTypeMapper: DefaultTypeMapper() {
    init {
        addEnumConverter<UxTheme.IMMERSIVE_HC_CACHE_MODE>()
        addEnumConverter<UxTheme.PreferredAppMode>()
    }

    private inline fun <reified E : Enum<E>> addEnumConverter() {
        val cls = E::class.java
        addTypeConverter(cls, EnumConverter<E>(cls))
    }

    override fun getFromNativeConverter(javaType: Class<*>?): FromNativeConverter? {
        return super.getFromNativeConverter(javaType)
    }

    override fun getToNativeConverter(javaType: Class<*>?): ToNativeConverter? {
        return super.getToNativeConverter(javaType)
    }
}
