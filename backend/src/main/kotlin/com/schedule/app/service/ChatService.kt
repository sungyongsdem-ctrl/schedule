package com.schedule.app.service

import com.schedule.app.domain.ChatMessage
import com.schedule.app.domain.MessageType
import com.schedule.app.domain.User
import com.schedule.app.dto.ChatMessageDto
import com.schedule.app.dto.SendMessageRequest
import com.schedule.app.repository.ChatMessageRepository
import com.schedule.app.repository.ChatRoomRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Paths
import java.util.UUID

@Service
@Transactional
class ChatService(
    private val chatRoomRepository: ChatRoomRepository,
    private val chatMessageRepository: ChatMessageRepository
) {
    private val uploadDir = "uploads"

    fun getMessages(roomId: Long, page: Int, size: Int = 50): List<ChatMessageDto> {
        val pageable = PageRequest.of(page, size, Sort.by("createdAt").ascending())
        return chatMessageRepository.findByChatRoomIdOrderByCreatedAtDesc(roomId, pageable)
            .content.reversed().map { ChatMessageDto.from(it) }
    }

    fun saveMessage(roomId: Long, sender: User, req: SendMessageRequest): ChatMessageDto {
        val room = chatRoomRepository.findById(roomId).orElseThrow { IllegalArgumentException("채팅방을 찾을 수 없습니다") }
        val msg = chatMessageRepository.save(ChatMessage(
            chatRoom = room, sender = sender,
            content = req.content, messageType = req.messageType,
            fileUrl = req.fileUrl, fileName = req.fileName, progress = req.progress
        ))
        return ChatMessageDto.from(msg)
    }

    fun uploadFile(roomId: Long, file: MultipartFile): Map<String, String> {
        val dir = Paths.get(uploadDir)
        if (!Files.exists(dir)) Files.createDirectories(dir)
        val filename = "${UUID.randomUUID()}_${file.originalFilename}"
        val path = dir.resolve(filename)
        file.transferTo(path.toFile())
        return mapOf("url" to "/uploads/$filename", "fileName" to (file.originalFilename ?: filename))
    }
}
