package io.allride.csvuploader.service

import io.allride.csvuploader.CSVProcessor
import io.allride.csvuploader.validation.CSVFileValidator
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Paths

private val log = KotlinLogging.logger {}

@Service
class FileProcessingService(
    private val csvFileValidator: CSVFileValidator,
    private val csvProcessor: CSVProcessor
) {

    fun initFileProcessing(uploadId: String, file: MultipartFile) {
        csvFileValidator.validate(file)
        storeFile(uploadId, file)
        csvProcessor.enqueueFileProcessing(uploadId)
    }

    private fun storeFile(uploadId: String, file: MultipartFile) {
        val resourcePath = Paths.get("uploads")
        val destinationFile = resourcePath.resolve("$uploadId.csv")
            .normalize()
            .toAbsolutePath()
        log.info { destinationFile }
        Files.copy(file.inputStream, destinationFile)
    }
}