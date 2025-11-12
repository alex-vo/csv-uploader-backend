package io.allride.csvuploader

import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import io.allride.csvuploader.UploadStatus.*
import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.annotation.PostConstruct
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.springframework.stereotype.Component
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

private val log = KotlinLogging.logger {}

@Component
class CSVProcessor(
    private val bufferService: MessageBufferService
) {

    private val q = Channel<String>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @PostConstruct
    fun startConsumer() {
        scope.launch {
            try {
                while (true) {
                    val uploadId = q.receive()
                    processQueueItem(uploadId)
                }
            } catch (e: Exception) {
                log.error(e) { "Message consumer cancelled." }
            } finally {
                log.info { "Message consumer stopped." }
            }
        }
    }

    fun enqueueFileProcessing(uploadId: String) {
        scope.launch {
            delay(1000)
            bufferService.sendMessage(uploadId, CSVUploaderMessage(IN_PROGRESS, "starting processing file"))
            q.send(uploadId)
        }
    }

    private suspend fun processQueueItem(uploadId: String) {
        delay(2000)
        log.info { "Processed message $uploadId" }
        val path = Paths.get("uploads/$uploadId.csv")

        try {
            processFile(path)
            bufferService.sendMessage(uploadId, CSVUploaderMessage(SUCCESS, "file processing finished successfully"))
        } catch (e: Exception) {
            log.error(e) { "File processing failed" }
            bufferService.sendMessage(uploadId, CSVUploaderMessage(ERROR, "file processing failed: ${e.message}"))
        }
        bufferService.handleUnsubscription(uploadId)
        log.info { "deleting $path" }
        Files.delete(path)
    }

    private fun processFile(path: Path) = Files.newInputStream(path).use {
        val errors = mutableListOf<String>()
        csvReader().open(it) {
            readAllAsSequence().forEach { row ->
                if (row.size != 4) {
                    val errorMessage = "Invalid row: ${row.joinToString(",")}"
                    errors.add(errorMessage)
                    log.error { errorMessage }
                    return@forEach
                }

                log.info { "Processing row: ${row.joinToString(",")}..." }
                log.info { "Processed UserData(id=${row[0]}, firstName=${row[1]}, lastName=${row[2]}, email=${row[3]})" }
            }
        }
        if (!errors.isEmpty()) {
            throw RuntimeException("Error occurred while processing file:\n${errors.joinToString("\n")}")
        }
    }
}