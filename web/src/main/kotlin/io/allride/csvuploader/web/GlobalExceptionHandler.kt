package io.allride.csvuploader.web

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

data class ErrorResponse(val status: Int, val error: String, val message: String)

@ControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(InvalidFileFormatException::class)
    fun handleResponseStatus(ex: InvalidFileFormatException): ResponseEntity<ErrorResponse> {
        val body = ErrorResponse(
            status = HttpStatus.BAD_REQUEST.value(),
            error = "Invalid file format",
            message = ex.message ?: ""
        )
        return ResponseEntity(body, HttpStatus.BAD_REQUEST)
    }
}