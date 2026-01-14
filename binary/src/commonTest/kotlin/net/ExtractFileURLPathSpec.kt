package garden.ephemeral.hex.binary.net

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class ExtractFileURLPathSpec : FreeSpec({
    "Non-file URL" {
        shouldThrow<IllegalArgumentException> {
            extractFileURLPath("http://example.com")
        }
    }

    "Local files" - {
        "standard file URL with 1 slash" {
            extractFileURLPath("file:/path/to/file") shouldBe "/path/to/file"
        }

        "standard file URL with 3 slashes" {
            extractFileURLPath("file:///path/to/file") shouldBe "/path/to/file"
        }

        "with drive letters" - {
            "and no slashes" {
                extractFileURLPath("file:c:/path/to/file") shouldBe "c:/path/to/file"
            }
            "and 1 slash" {
                extractFileURLPath("file:/c:/path/to/file") shouldBe "c:/path/to/file"
            }
            "and 1 slash" {
                extractFileURLPath("file:///c:/path/to/file") shouldBe "c:/path/to/file"
            }
        }
        "with drive letters and the wrong separator" - {
            "and no slashes" {
                extractFileURLPath("file:c|/path/to/file") shouldBe "c:/path/to/file"
            }
            "and 1 slash" {
                extractFileURLPath("file:/c|/path/to/file") shouldBe "c:/path/to/file"
            }
            "and 1 slash" {
                extractFileURLPath("file:///c|/path/to/file") shouldBe "c:/path/to/file"
            }
        }
    }

    "Non-local files" - {
        // TODO: No real idea what to do for any of these. Even if you get the path out,
        //       what good is it? How do you make a path (which MUST be on the local
        //       system) from a UNC path?
        "with 2 slashes" {
            shouldThrow<UnsupportedOperationException> {
                extractFileURLPath("file://host.example.com/path/to/file")
            }
        }
        "with 4 slashes" {
            shouldThrow<UnsupportedOperationException> {
                extractFileURLPath("file:////host.example.com/path/to/file")
            }
        }
        "with 5 slashes" {
            shouldThrow<UnsupportedOperationException> {
                extractFileURLPath("file://///host.example.com/path/to/file")
            }
        }
    }
})