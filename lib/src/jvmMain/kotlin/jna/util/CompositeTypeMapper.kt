package garden.ephemeral.hex.jna.util

import com.sun.jna.FromNativeConverter
import com.sun.jna.ToNativeConverter
import com.sun.jna.TypeMapper

/**
 * A type mapper which asks multiple mappers in sequence.
 *
 * @param childMappers the child mappers.
 */
class CompositeTypeMapper(private vararg val childMappers: TypeMapper): TypeMapper {
    override fun getFromNativeConverter(javaType: Class<*>?): FromNativeConverter? {
        return childMappers.firstNotNullOfOrNull { it.getFromNativeConverter(javaType) }
    }

    override fun getToNativeConverter(javaType: Class<*>?): ToNativeConverter? {
        return childMappers.firstNotNullOfOrNull { it.getToNativeConverter(javaType) }
    }
}
