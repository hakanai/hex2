package garden.ephemeral.hex.interpreters.dates

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * Pseudo-enum for representing epochs.
 *
 * Mostly just wraps a Kotlin [Instant], but adds the semantics that it's
 * an epoch for some interpreter of instants.
 *
 * @property identifier a hopefully unique name for the epoch.
 *   Generally the same as the name of the `val` it's being assigned to.
 * @param instant the Kotlin instant for the epoch.
 */
@OptIn(ExperimentalTime::class)
class Epoch(val identifier: String, private val instant: Instant) {

    /**
     * Converts the epoch to a Kotlin instant.
     *
     * @return the instant.
     */
    fun toKotlinInstant(): Instant = instant

    override fun toString(): String = "$identifier ($instant)"

    companion object {
        /**
         * The UNIX epoch. Used by LibC, Java Standard Library, and probably many others.
         *
         * Also used by Kotlin's date-time classes, hence we can create it trivially from seconds.
         */
        val UNIX = Epoch(
            identifier = "UNIX",
            instant = Instant.fromEpochSeconds(0),
        )

        /**
         * The Julian epoch. Used by Lotus Notes and apparently some astronomical and software.
         *
         * Computed using Calendar for January 1, 4713 BC 00:00 UTC and then taking the value.
         */
        val Julian = Epoch(
            identifier = "Julian",
            // There was no year 0, so 4713 BC is (-4712).
            instant = LocalDate(year = -4712, month = 1, day = 1).atStartOfDayIn(TimeZone.UTC),
        )

        /**
         * Epoch used by macOS `NSDate`.
         *
         * AKA `CFDate` (, `CFAbsoluteTime`).
         *
         * Computed using Calendar for January 1, 2001 00:00 UTC and then taking the value.
         *
         * TODO: Is there a better name?
         */
        val NSDate = Epoch(
            identifier = "NSDate",
            instant = LocalDate(year = 2001, month = 1, day = 1).atStartOfDayIn(TimeZone.UTC)
        )

        /**
         * Epoch used by classic macOS.
         *
         * Computed using Calendar for January 1, 1904 00:00 UTC and then taking the value.
         */
        val MacClassic = Epoch(
            identifier = "MacClassic",
            instant = LocalDate(year = 1904, month = 1, day = 1).atStartOfDayIn(TimeZone.UTC),
        )

        /**
         * Epoch used by .NET's `DateTime`.
         */
        val DotNet = Epoch(
            identifier = "DotNet",
            instant = LocalDate(year = 1, month = 1, day = 1).atStartOfDayIn(TimeZone.UTC),
        )

        /**
         * Epoch used by Windows file times.
         * Used by NTFS, Active Directory, and some other Windows subsystems.
         *
         * Computed using Calendar for January 1, 1601 00:00 UTC and then taking the value.
         */
        val WindowsFileTime = Epoch(
            identifier = "WindowsFileTime",
            instant = LocalDate(year = 1601, month = 1, day = 1).atStartOfDayIn(TimeZone.UTC),
        )

        /**
         * Epoch used by the Microsoft OLE (Object Linking and Embedding) API.
         * Also used by various related applications, e.g., Word, Excel, etc.
         *
         * Computed using Calendar for December 30, 1899 00:00 UTC and then taking the value.
         */
        val OLE = Epoch(
            identifier = "WindowsOLE",
            instant = LocalDate(year = 1899, month = 12, day = 30).atStartOfDayIn(TimeZone.UTC),
        )
    }
}
