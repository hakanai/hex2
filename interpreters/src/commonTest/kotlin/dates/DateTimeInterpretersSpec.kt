package garden.ephemeral.hex.interpreters.dates

import garden.ephemeral.hex.binary.binaryOf
import garden.ephemeral.hex.binary.binaryWrapping
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class, ExperimentalUnsignedTypes::class)
class DateTimeInterpretersSpec : FreeSpec({

    // TODO: We really should have tests for more of these

    "DOS date-times" - {
        val interpreter = DateTimeInterpreters.DOS_DATE_TIME
        val sampleBinary = binaryWrapping(byteArrayOf(0x67, 0x64, 0xAC.toByte(), 0x2E.toByte()))

        "interpreting values" {
            interpreter.interpret(sampleBinary, 0, 4) shouldBe LocalDateTimeValue(
                length = 4,
                year = 2003, month = 5, day = 12,
                hour = 12, minute = 35, second = 14, nanosecond = 0,
            )
        }
    }

    "Windows file times" - {
        val interpreter = DateTimeInterpreters.WINDOWS_FILE_TIME
        val sampleBinary = binaryOf(0x6DU, 0x1EU, 0xCFU, 0xEBU, 0x98U, 0xEEU, 0xCDU, 0x01U)

        "interprets some value" {
            val value: InstantValue = interpreter.interpret(sampleBinary, 0, 8)
            value.length shouldBe 8
            value.toKotlinInstant().toLocalDateTime(TimeZone.UTC) shouldBe LocalDateTime(
                year = 2013, month = 1, day = 9,
                hour = 18, minute = 41, second = 22, nanosecond = 227_159_700
            )
        }

        "invalid cases" - {
            "trying to interpret with the wrong length" {
                shouldThrow<IllegalArgumentException> {
                    interpreter.interpret(sampleBinary, 0, 9)
                }
            }
        }
    }
})
