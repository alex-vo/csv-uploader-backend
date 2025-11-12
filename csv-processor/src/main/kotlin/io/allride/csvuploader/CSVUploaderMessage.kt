package io.allride.csvuploader

enum class UploadStatus {
    SUCCESS, IN_PROGRESS, ERROR
}

data class CSVUploaderMessage(
    val status: UploadStatus,
    val message: String,
)