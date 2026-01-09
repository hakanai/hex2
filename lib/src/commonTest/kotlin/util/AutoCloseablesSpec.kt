package garden.ephemeral.hex.util

import io.kotest.assertions.throwables.shouldNotThrowAnyUnit
import io.kotest.assertions.throwables.shouldThrowUnit
import io.kotest.core.spec.style.FreeSpec
import io.kotest.core.spec.style.scopes.FreeSpecContainerScope.invoke
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.should
import io.kotest.matchers.shouldBe
import io.kotest.matchers.throwable.shouldHaveMessage
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class)
class AutoCloseablesSpec : FreeSpec({
    "closingInOrder" - {
        "closes the closeables in the expected order" {
            val closed = mutableListOf<String>()
            val resource1 = SampleResource(name = "resource1", onClose = {
                closed.shouldBeEmpty()
                closed.add("resource1")
            })
            val resource2 = SampleResource(name = "resource2", onClose = {
                closed.shouldContainExactly("resource1")
                closed.add("resource2")
            })
            closed.shouldBeEmpty()
            shouldNotThrowAnyUnit {
                closingInOrder(resource1, resource2).close()
            }
            closed.shouldContainExactly("resource1", "resource2")
        }

        "propagates the exception if the first closeable throws" {
            val resource1 = SampleResource(name = "resource1", onClose = throwing("resource1"))
            val resource2 = SampleResource(name = "resource2")
            shouldThrowUnit<SyntheticException> {
                closingInOrder(resource1, resource2).close()
            }.shouldHaveMessage("resource1")
        }

        "propagates the exception if the second closeable throws" {
            val resource1 = SampleResource(name = "resource1")
            val resource2 = SampleResource(name = "resource2", onClose = throwing("resource2"))
            shouldThrowUnit<SyntheticException> {
                closingInOrder(resource1, resource2).close()
            }.shouldHaveMessage("resource2")
        }

        "propagates the first exception if both throw" {
            val resource1 = SampleResource(name = "resource1", onClose = throwing("resource1"))
            val resource2 = SampleResource(name = "resource2", onClose = throwing("resource2"))
            shouldThrowUnit<SyntheticException> {
                closingInOrder(resource1, resource2).close()
            }
                .shouldHaveMessage("resource1")
                .should {
                    it.suppressedExceptions.shouldHaveSize(1)[0]
                        .shouldBeInstanceOf<SyntheticException>().shouldHaveMessage("resource2")
                }
        }
    }

    "newDependent" - {
        "for two resources" {
            val closed = mutableListOf<String>()
            SampleResource(name = "inner", onClose = {
                closed.shouldContainExactly("outer")
                closed.add("inner")
            })
                .newDependent { inner ->
                    inner.name shouldBe "inner"
                    SampleResource(name = "outer", dependency = inner, onClose = {
                        closed.shouldBeEmpty()
                        closed.add("outer")
                    })
                }
                .use { outer ->
                    outer.name shouldBe "outer"
                    closed.shouldBeEmpty()
                }

            closed.shouldContainExactly("outer", "inner")
        }

        "for a longer chain of resources" {
            val closed = mutableListOf<String>()
            SampleResource(name = "innermost", onClose = { closed.add("innermost") })
                .newDependent { innermost ->
                    SampleResource(name = "wrapper1", dependency = innermost, onClose = { closed.add("wrapper1") })
                }
                .newDependent { wrapper1 ->
                    SampleResource(name = "wrapper2", dependency = wrapper1, onClose = { closed.add("wrapper2") })
                }
                .newDependent { wrapper2 ->
                    SampleResource(name = "outermost", dependency = wrapper2, onClose = { closed.add("outermost") })
                }
                .use { outermost ->
                    outermost.name shouldBe "outermost"
                    closed.shouldBeEmpty()
                }

            closed.shouldContainExactly("outermost", "wrapper2", "wrapper1", "innermost")
        }
    }
}) {
    companion object {
        private fun succeeding() = AutoCloseable {}
        private fun throwing(message: String) = AutoCloseable { throw SyntheticException(message) }
    }

    private class SampleResource(val name: String, onClose: AutoCloseable = succeeding()) :
        AutoCloseable by onClose {
        constructor(name: String, dependency: AutoCloseable, onClose: AutoCloseable = succeeding()) :
                this(name = name, onClose = closingInOrder(onClose, dependency))
    }

    private class SyntheticException(message: String) : RuntimeException(message)
}
