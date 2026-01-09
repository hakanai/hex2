import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.types.shouldBeInstanceOf
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import kotlin.time.measureTimedValue

const val CHUNK_SIZE = 16*1024L

class BinaryFileStateTest : FreeSpec({
    "it opens files" {
        val state = BinaryFileState(
            filePath = "C:\\Users\\trejkaz\\Downloads\\idolmaster-2-dlc\\[Hien] THE iDOLM@STER 2 (JPN) Complete DLC Set.pkg".toPath(),
            fileSystem = FileSystem.SYSTEM,
        )
        // TODO: It would be much better if this happened without me having to tell it.
        //       I think I'd rather just say give me some bytes, reopen the file if you need to.
        state.openFile()
        val openState = state.openState.shouldBeInstanceOf<OpenState.Opened>()
        val fileSize = openState.size()
        println("File size: $fileSize")
        val (result, time) = measureTimedValue {
            var fileOffset = 0L
            var hash = 0
            while (fileOffset < fileSize) {
                val byteCount = CHUNK_SIZE.coerceAtMost(fileSize - fileOffset)
                val byteString = openState.readBytes(fileOffset = fileOffset, byteCount = byteCount)
                hash += byteString.hashCode()
            }
        }
        println("Reading whole file took: $time  (hash = $result)")
    }
})

