package com.schedule.app.controller

import com.schedule.app.domain.JtsUser
import com.schedule.app.dto.ChatRoomDto
import com.schedule.app.dto.ChatMessageDto
import com.schedule.app.dto.OpenChatRoomRequest
import com.schedule.app.dto.SendMessageRequest
import com.schedule.app.service.ChatService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/chat")
class ChatController(private val chatService: ChatService) {

    @PostMapping("/rooms")
    fun getOrCreateRoom(
        @AuthenticationPrincipal user: JtsUser,
        @RequestBody req: OpenChatRoomRequest
    ): ResponseEntity<ChatRoomDto> =
        ResponseEntity.ok(chatService.getOrCreateRoom(req.jobSeq, user))

    @GetMapping("/rooms/{roomId}/messages")
    fun getMessages(
        @AuthenticationPrincipal user: JtsUser,
        @PathVariable roomId: Long,
        @RequestParam(defaultValue = "0") page: Int
    ): ResponseEntity<List<ChatMessageDto>> =
        ResponseEntity.ok(chatService.getMessages(roomId, user, page))

    @PostMapping("/rooms/{roomId}/messages")
    fun sendMessage(
        @AuthenticationPrincipal user: JtsUser,
        @PathVariable roomId: Long,
        @RequestBody req: SendMessageRequest
    ): ResponseEntity<ChatMessageDto> =
        ResponseEntity.ok(chatService.saveMessage(roomId, user, req))

    @PostMapping("/rooms/{roomId}/files")
    fun uploadFile(
        @AuthenticationPrincipal user: JtsUser,
        @PathVariable roomId: Long,
        @RequestParam("file") file: MultipartFile
    ): ResponseEntity<Map<String, String>> =
        ResponseEntity.ok(chatService.uploadFile(roomId, user, file))
}
