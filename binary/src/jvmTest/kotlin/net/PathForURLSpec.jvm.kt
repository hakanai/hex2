package garden.ephemeral.hex.binary.url

import garden.ephemeral.hex.binary.io.JvmPath
import garden.ephemeral.hex.binary.net.pathOfFileURL
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import java.nio.file.Path

class PathForURLSpec : FreeSpec({
    "converting a valid file URL to a path" {
        val file = Path.of(System.getProperty("user.home"))
        pathOfFileURL(file.toUri().toURL().toString()) shouldBe JvmPath(file)
    }

    "fallback handling for invalid URLs" {
        pathOfFileURL("file:/path/with spaces") shouldBe JvmPath(Path.of("/path/with spaces"))
    }
})
