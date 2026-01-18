package garden.ephemeral.hex.interpreters.numbers.integers.types

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.frequency
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.of
import io.kotest.property.arbitrary.uLong
import kotlin.random.nextULong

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
