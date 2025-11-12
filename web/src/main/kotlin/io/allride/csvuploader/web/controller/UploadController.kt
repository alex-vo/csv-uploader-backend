package io.allride.csvuploader.web.controller

import io.allride.csvuploader.service.FileProcessingService
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.util.UUID

private val log = KotlinLogging.logger {}

@RestController
class UploadController(
    private val fileProcessingService: FileProcessingService,
) {

    @PostMapping("/upload")
    fun uploadFile(@RequestParam("file") file: MultipartFile): String {
        val uploadId = UUID.randomUUID().toString()
        log.info { "Uploading $uploadId $file" }
        fileProcessingService.initFileProcessing(uploadId, file)
        return uploadId
    }

}