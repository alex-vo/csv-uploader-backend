package io.allride.csvuploader

import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@Component
class MessageBufferService(
    private val messagingTemplate: SimpMessagingTemplate
) {
    private val buffer = ConcurrentHashMap<String, MutableList<CSVUploaderMessage>>()
    private val subscribedClients = ConcurrentHashMap.newKeySet<String>()
    private val scheduler = Executors.newScheduledThreadPool(1)

    fun sendMessage(uploadId: String, message: CSVUploaderMessage) {
        if (subscribedClients.contains(uploadId)) {
            messagingTemplate.convertAndSend("/topic/$uploadId", message)
        } else {
            buffer.computeIfAbsent(uploadId) {
                scheduleBufferExpiration(uploadId)
                mutableListOf()
            }.add(message)
        }
    }

    fun handleSubscription(uploadId: String) {
        subscribedClients.add(uploadId)
        buffer.remove(uploadId)?.let { messages ->
            messages.forEach { msg ->
                messagingTemplate.convertAndSend("/topic/$uploadId", msg)
            }
        }
    }

    fun handleUnsubscription(uploadId: String) {
        subscribedClients.remove(uploadId)
        buffer.remove(uploadId)
    }

    private fun scheduleBufferExpiration(uploadId: String) {
        scheduler.schedule({
            if (!subscribedClients.contains(uploadId)) {
                buffer.remove(uploadId)
            }
        }, 30, TimeUnit.SECONDS)
    }

}