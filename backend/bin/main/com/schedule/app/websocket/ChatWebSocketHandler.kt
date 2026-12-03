package com.schedule.app.websocket

import com.schedule.app.config.JwtUtil
import com.schedule.app.dto.ChatMessageDto
import com.schedule.app.dto.SendMessageRequest
import com.schedule.app.repository.UserRepository
import com.schedule.app.service.ChatService
import org.springframework.messaging.handler.annotation.DestinationVariable
import org.springframework.messaging.handler.annotation.Header
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Controller

@Controller
class ChatWebSocketHandler(
    private val chatService: ChatService,
    private val jwtUtil: JwtUtil,
    private val userRepository: UserRepository,
    private val messagingTemplate: SimpMessagingTemplate
) {
    @MessageMapping("/chat/{roomId}")
    fun handleMessage(
        @DestinationVariable roomId: Long,
        @Header("Authorization", required = false) authHeader: String?,
        req: SendMessageRequest
    ) {
        val token = authHeader?.removePrefix("Bearer ") ?: return
        if (!jwtUtil.validateToken(token)) return
        val userSeq = jwtUtil.getUserSeq(token) ?: return
        val user = userRepository.findById(userSeq).orElse(null) ?: return

        val dto: ChatMessageDto = chatService.saveMessage(roomId, user, req)
        messagingTemplate.convertAndSend("/topic/chat/$roomId", dto)
    }
}
