package garden.ephemeral.hex.io

import io.kotest.core.spec.style.FreeSpec

class BinaryFileStateTest : FreeSpec({
//    fun timeReadingFile(chunkSize: Long) {
//        BinaryFileState(
//            filePath = "C:\\Users\\trejkaz\\Downloads\\idolmaster-2-dlc\\[Hien] THE iDOLM@STER 2 (JPN) Complete DLC Set.pkg".toPath(),
//            fileSystem = FileSystem.SYSTEM,
//        ).use { state ->
//            // TODO: It would be much better if this happened without me having to tell it.
//            //       I think I'd rather just say give me some bytes, reopen the file if you need to.
//            val openState = state.openState.shouldBeInstanceOf<OpenState.Opened>()
//            val fileSize = state.size
//            println("Running timings for file size: $fileSize  chunk size: $chunkSize")
//            repeat(10) {
//                val (hash, time) = measureTimedValue {
//                    var fileOffset = 0L
//                    var hash = 0
//                    while (fileOffset < fileSize) {
//                        val byteCount = chunkSize.coerceAtMost(fileSize - fileOffset)
//                        val byteString = state.getChunk(fileOffset = fileOffset, byteCount = byteCount)
//                        hash += byteString.hashCode()
//                        fileOffset += chunkSize
//                    }
//                    hash
//                }
//                println("Reading whole file (our loop) took: $time  (hash = $hash)")
//            }
//        }
//    }
//
//    "it opens files" {
//        val chunkSizesToTry = listOf(4*1024L, 8*1024L, 16*1024L, 32*1024L, 64*1024L, 128*1024L)
//        chunkSizesToTry.forEach { chunkSize ->
//            timeReadingFile(chunkSize = chunkSize)
//        }
//    }
    TODO()

})

