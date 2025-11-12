package io.allride.csvuploader.validation

import io.allride.csvuploader.web.InvalidFileFormatException
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile

@Component
class CSVFileValidator {
    fun validate(file: MultipartFile) {
        val isValid = file.originalFilename
            ?.endsWith(".csv", ignoreCase = true) == true &&
                file.contentType == "text/csv"

        if (!isValid) {
            throw InvalidFileFormatException("Invalid file format")
        }
    }
}