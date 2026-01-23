@file:OptIn(ExperimentalKotest::class)

package garden.ephemeral.hex.testing

import io.kotest.common.ExperimentalKotest
import io.kotest.property.Gen
import io.kotest.property.PropTestConfig
import io.kotest.property.PropertyContext
import io.kotest.property.checkAll

val StandardConfig = PropTestConfig(
    iterations = 20_000,
)

// Convenience overloads which provide the standard config for you
// Spinning out all the overloads...
suspend fun <A> standardCheckAll(genA: Gen<A>, property: PropertyContext.(A) -> Unit): PropertyContext = checkAll(StandardConfig, genA, property)
suspend fun <A, B> standardCheckAll(genA: Gen<A>, genB: Gen<B>, property: PropertyContext.(A, B) -> Unit): PropertyContext = checkAll(StandardConfig, genA, genB, property)
suspend fun <A, B, C> standardCheckAll(genA: Gen<A>, genB: Gen<B>, genC: Gen<C>, property: PropertyContext.(A, B, C) -> Unit): PropertyContext = checkAll(StandardConfig, genA, genB, genC, property)
suspend fun <A, B, C, D> standardCheckAll(genA: Gen<A>, genB: Gen<B>, genC: Gen<C>, genD: Gen<D>, property: PropertyContext.(A, B, C, D) -> Unit): PropertyContext = checkAll(StandardConfig, genA, genB, genC, genD, property)
suspend fun <A, B, C, D, E> standardCheckAll(genA: Gen<A>, genB: Gen<B>, genC: Gen<C>, genD: Gen<D>, genE: Gen<E>, property: PropertyContext.(A, B, C, D, E) -> Unit): PropertyContext = checkAll(StandardConfig, genA, genB, genC, genD, genE, property)
suspend fun <A, B, C, D, E, F> standardCheckAll(genA: Gen<A>, genB: Gen<B>, genC: Gen<C>, genD: Gen<D>, genE: Gen<E>, genF: Gen<F>, property: PropertyContext.(A, B, C, D, E, F) -> Unit): PropertyContext = checkAll(StandardConfig, genA, genB, genC, genD, genE, genF, property)
suspend fun <A, B, C, D, E, F, G> standardCheckAll(genA: Gen<A>, genB: Gen<B>, genC: Gen<C>, genD: Gen<D>, genE: Gen<E>, genF: Gen<F>, genG: Gen<G>, property: PropertyContext.(A, B, C, D, E, F, G) -> Unit): PropertyContext = checkAll(StandardConfig, genA, genB, genC, genD, genE, genF, genG, property)
suspend fun <A, B, C, D, E, F, G, H> standardCheckAll(genA: Gen<A>, genB: Gen<B>, genC: Gen<C>, genD: Gen<D>, genE: Gen<E>, genF: Gen<F>, genG: Gen<G>, genH: Gen<H>, property: PropertyContext.(A, B, C, D, E, F, G, H) -> Unit): PropertyContext = checkAll(StandardConfig, genA, genB, genC, genD, genE, genF, genG, genH, property)
