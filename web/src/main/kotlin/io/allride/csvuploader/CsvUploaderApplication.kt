package io.allride.csvuploader

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class CsvUploaderApplication

fun main(args: Array<String>) {
	runApplication<CsvUploaderApplication>(*args)
}
