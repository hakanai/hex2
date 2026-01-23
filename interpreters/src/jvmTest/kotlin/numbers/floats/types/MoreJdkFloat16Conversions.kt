package garden.ephemeral.hex.interpreters.numbers.floats.types

import garden.ephemeral.hex.testing.toJdkFloat16
import jdk.incubator.vector.Float16 as JdkFloat16

internal fun Float32.toJdkFloat16(): JdkFloat16 = toFloat().toJdkFloat16()
internal fun Float64.toJdkFloat16(): JdkFloat16 = toDouble().toJdkFloat16()

