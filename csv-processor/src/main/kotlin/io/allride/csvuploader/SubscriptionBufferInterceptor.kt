package io.allride.csvuploader

import org.springframework.context.event.EventListener
import org.springframework.messaging.simp.stomp.StompHeaderAccessor
import org.springframework.stereotype.Component
import org.springframework.web.socket.messaging.SessionSubscribeEvent

@Component
class SubscriptionBufferInterceptor(
    private val bufferService: MessageBufferService
) {
    @EventListener
    fun handleSubscription(event: SessionSubscribeEvent) {
        val accessor = StompHeaderAccessor.wrap(event.message)
        val destination = accessor.destination ?: return
        val uploadId = destination.removePrefix("/topic/")

        bufferService.handleSubscription(uploadId)
    }
}