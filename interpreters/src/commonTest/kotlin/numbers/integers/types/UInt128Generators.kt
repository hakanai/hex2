package garden.ephemeral.hex.interpreters.numbers.integers.types

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.frequency
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.of
import io.kotest.property.arbitrary.uLong
import kotlin.random.Random
import kotlin.random.nextULong

fun UInt128.Companion.random(bits: Int, rng: Random = Random.Default): UInt128 {
    require(bits in 0..128)
    return when {
        bits == 0 -> UInt128.ZERO
        bits <= 64 -> (rng.nextULong() and ((1uL shl bits) - 1uL)).toUInt128()
        else -> {
            val highBits = bits - 64
            val high = rng.nextULong() and ((1uL shl highBits) - 1uL)
            val low = rng.nextULong()
            UInt128(high, low)
        }
    }
}

fun ULong.highestSetBit64(): Int {
    return 63 - this.countLeadingZeroBits()
}

fun UInt128.highestSetBit(): Int {
    return if (high != 0UL) {
        64 + high.highestSetBit64()
    } else {
        low.highestSetBit64()
    }
}

fun Arb.Companion.uint128(range: ClosedRange<UInt128>): Arb<UInt128> = arbitrary { randomSource ->
    val min = range.start
    val max = range.endInclusive
    require(min <= max) { "Invalid range" }

    val diff = max - min
    val bits = diff.highestSetBit() + 1 // helper: index of highest set bit
    var value: UInt128
    do {
        val candidate = UInt128.random(bits, randomSource.random)
        value = min + candidate
    } while (value > max)
    value
}


fun Arb.Companion.uint128(): Arb<UInt128> {
    val uniform = arbitrary {
        UInt128(
            high = it.random.nextULong(),
            low = it.random.nextULong()
        )
    }

    val edgeCases = Arb.of(
        UInt128.ZERO,
        UInt128.ONE,
        UInt128.MAX_VALUE,
        UInt128.MAX_VALUE - UInt128.ONE,
        UInt128(1u, 0u),          // 2^64
        UInt128(0u, 1u),          // 1
        UInt128(ULong.MAX_VALUE, 0u),
        UInt128(0u, ULong.MAX_VALUE)
    )

    val powersOfTwo = Arb.int(0..127).map { UInt128.ONE shl it }

    val denseLow = Arb.uLong().map { UInt128(0u, it) }

    val denseHigh = Arb.uLong().map { UInt128(it, 0u) }

    return Arb.frequency(
        5 to uniform,
        3 to powersOfTwo,
        2 to edgeCases,
        2 to denseLow,
        2 to denseHigh
    )
}

fun Arb<UInt128>.nonZero() = this.filter { it != UInt128.ZERO }
