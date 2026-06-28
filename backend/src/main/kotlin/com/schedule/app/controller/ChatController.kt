package com.schedule.app.controller

import com.schedule.app.domain.User
import com.schedule.app.dto.ChatMessageDto
import com.schedule.app.service.ChatService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/chat")
class ChatController(private val chatService: ChatService) {

    @GetMapping("/rooms/{roomId}/messages")
    fun getMessages(
        @PathVariable roomId: Long,
        @RequestParam(defaultValue = "0") page: Int
    ): ResponseEntity<List<ChatMessageDto>> =
        ResponseEntity.ok(chatService.getMessages(roomId, page))

    @PostMapping("/rooms/{roomId}/files")
    fun uploadFile(
        @AuthenticationPrincipal user: User,
        @PathVariable roomId: Long,
        @RequestParam("file") file: MultipartFile
    ): ResponseEntity<Map<String, String>> =
        ResponseEntity.ok(chatService.uploadFile(roomId, file))
}
