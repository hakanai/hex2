package garden.ephemeral.hex.interpreters.numbers.floats.types

import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt128
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt16
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt32
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt64

class Float16 private constructor(bits: UInt16) :
    AbstractBinaryFloat<Float16, UInt16>(type = Float16, bits = bits), FloatingPointConversions {

    override fun toFloat16(): Float16 = this
    override fun toFloat32(): Float32 = convertTo(targetType = Float32)
    override fun toFloat64(): Float64 = convertTo(targetType = Float64)
    override fun toFloat128(): Float128 = convertTo(targetType = Float128)

    companion object : BinaryFloatingPointCompanion<Float16, UInt16> by BinaryFloatingPointCompanion(
        name = "Float16",
        fromBits = ::Float16,
        mantissaBits = 10,
        exponentBits = 5,
        bitsType = UInt16,
    )
}

class Float32 private constructor(bits: UInt32) :
    AbstractBinaryFloat<Float32, UInt32>(type = Float32, bits = bits), FloatingPointConversions {

    override fun toFloat16(): Float16 = convertTo(targetType = Float16)
    override fun toFloat32(): Float32 = this
    override fun toFloat64(): Float64 = convertTo(targetType = Float64)
    override fun toFloat128(): Float128 = convertTo(targetType = Float128)

    override fun toFloat(): Float = Float.fromBits(bits.toInt())

    companion object : BinaryFloatingPointCompanion<Float32, UInt32> by BinaryFloatingPointCompanion(
        name = "Float32",
        fromBits = ::Float32,
        mantissaBits = 23,
        exponentBits = 8,
        bitsType = UInt32,
    )
}

class Float64 private constructor(bits: UInt64) :
    AbstractBinaryFloat<Float64, UInt64>(type = Float64, bits = bits), FloatingPointConversions {

    override fun toFloat16(): Float16 = convertTo(targetType = Float16)
    override fun toFloat32(): Float32 = convertTo(targetType = Float32)
    override fun toFloat64(): Float64 = this
    override fun toFloat128(): Float128 = convertTo(targetType = Float128)

    override fun toDouble(): Double = Double.fromBits(bits.toLong())

    companion object : BinaryFloatingPointCompanion<Float64, UInt64> by BinaryFloatingPointCompanion(
        name = "Float64",
        fromBits = ::Float64,
        mantissaBits = 52,
        exponentBits = 11,
        bitsType = UInt64,
    )
}

class Float128 private constructor(bits: UInt128) :
    AbstractBinaryFloat<Float128, UInt128>(type = Float128, bits = bits), FloatingPointConversions {

    override fun toFloat16(): Float16 = convertTo(targetType = Float16)
    override fun toFloat32(): Float32 = convertTo(targetType = Float32)
    override fun toFloat64(): Float64 = convertTo(targetType = Float64)
    override fun toFloat128(): Float128 = this

    companion object : BinaryFloatingPointCompanion<Float128, UInt128> by BinaryFloatingPointCompanion(
        name = "Float128",
        fromBits = ::Float128,
        mantissaBits = 112,
        exponentBits = 15,
        bitsType = UInt128,
    )
}