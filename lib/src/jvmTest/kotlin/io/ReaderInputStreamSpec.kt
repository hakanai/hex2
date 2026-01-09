package garden.ephemeral.hex.io

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FreeSpec
import io.kotest.core.spec.style.scopes.FreeSpecContainerScope.invoke
import io.kotest.core.spec.style.scopes.FreeSpecRootScope.invoke
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.comparables.shouldBeLessThanOrEqualTo
import io.kotest.matchers.shouldBe
import java.io.InputStream
import java.nio.charset.Charset
import kotlin.compareTo
import kotlin.random.Random

class ReaderInputStreamSpec : FreeSpec({
    val testString = "\u00e0 peine arriv\u00e9s nous entr\u00e2mes dans sa chambre"
    val largeTestString = testString.repeat(100)

    data class CharsetExample(val testString: String, val charset: Charset)

    val random = Random.Default

    fun create(): InputStream = ReaderInputStream(reader = testString.reader(), charset = Charsets.ISO_8859_1)

    "specific charset examples" - {
        val charsetExamples = sequenceOf(
            CharsetExample(testString = "\u0391", charset = Charset.forName("Cp930")),
            CharsetExample(testString = "A", charset = Charsets.ISO_8859_1),
            CharsetExample(testString = "\u0391", charset = Charsets.UTF_8),
        )

        charsetExamples.forEach { (testString, charset) ->
            "using $charset" {
                val expected = testString.toByteArray(charset)
                testString.reader().inputStream(charset = charset).use { inputStream ->
                    inputStream.readAllBytes() shouldBe expected
                }
            }
        }
    }

    "buffered reads" - {
        sequenceOf(
            CharsetExample(testString = largeTestString, charset = Charsets.UTF_8),
            CharsetExample(testString = testString, charset = Charsets.UTF_8),
        ).forEach { (testString, charset) ->
            val expected = testString.toByteArray(charset)
            testString.reader().inputStream(charset).use { inputStream ->
                val buffer = ByteArray(128)
                var offset = 0
                while (true) {
                    val bufferLength = random.nextInt(64)
                    var bufferOffset = random.nextInt(64)
                    var read = inputStream.read(buffer, bufferOffset, bufferLength)
                    if (read == -1) {
                        offset shouldBe expected.size
                        break
                    }
                    read shouldBeLessThanOrEqualTo bufferLength
                    while (read compareTo 0) {
                        offset shouldBeLessThan expected.size
                        buffer[bufferOffset] shouldBe expected[offset]
                        offset++
                        bufferOffset++
                        read--
                    }
                }
            }
        }
    }

    "single byte reads" - {
        "with large UTF-8" {
            sequenceOf(
                CharsetExample(testString = largeTestString, charset = Charsets.UTF_8),
                CharsetExample(testString = testString, charset = Charsets.UTF_16),
                CharsetExample(testString = testString, charset = Charsets.UTF_8),
            ).forEach { (testString, charset) ->
                val bytes = testString.toByteArray(charset)
                testString.reader().inputStream(charset).use { inputStream ->
                    bytes.forEach { b ->
                        inputStream.read() shouldBe (b.toInt() and 0xFF)
                    }
                    inputStream.read() shouldBe -1
                }
            }
        }
    }

    "available method" - {
        "always returns 0" {
            create().use { inputStream ->
                inputStream.available() shouldBe 0
            }
        }

        "throws an error if the stream has been closed" {
            create().use { inputStream ->
                inputStream.close()
                shouldThrow<IOException> {
                    inputStream.available() shouldBe 0
                }
            }
        }
    }

    "close method" - {
        "can be called more than once" {
            create().use { inputStream ->
                inputStream.close()
                inputStream.close()
                inputStream.close()
            }
        }

        "makes later reads fail" {
            create().use { inputStream ->
                inputStream.close()
                shouldThrow<IOException> {
                    inputStream.read()
                }
            }
        }
    }

    "reads of 0 length don't actually use the stream" {
        create().use { inputStream ->
            inputStream.close()
            inputStream.read(ByteArray(1), 0, 0) shouldBe 0
        }
    }
})