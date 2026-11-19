package com.schedule.app.service

import com.schedule.app.domain.ChatMessage
import com.schedule.app.domain.ChatRoom
import com.schedule.app.domain.JtsUser
import com.schedule.app.dto.ChatMessageDto
import com.schedule.app.dto.ChatRoomDto
import com.schedule.app.dto.SendMessageRequest
import com.schedule.app.repository.ChatMessageRepository
import com.schedule.app.repository.ChatRoomRepository
import com.schedule.app.repository.ScheduleRepository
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
    private val chatMessageRepository: ChatMessageRepository,
    private val scheduleRepository: ScheduleRepository
) {
    private val uploadDir = "uploads"

    fun getOrCreateRoom(jobSeq: Long, user: JtsUser): ChatRoomDto {
        require(jobSeq > 0) { "업무 번호가 올바르지 않습니다" }
        requireJobAccess(jobSeq, user)
        val room = chatRoomRepository.findByJobSeq(jobSeq).orElseGet {
            chatRoomRepository.insert(ChatRoom(jobSeq = jobSeq), user.userSeq.toString())
            chatRoomRepository.findByJobSeq(jobSeq)
                .orElseThrow { IllegalStateException("채팅방을 저장하지 못했습니다") }
        }
        return ChatRoomDto(room.id, jobSeq)
    }

    fun getMessages(roomId: Long, user: JtsUser, page: Int, size: Int = 50): List<ChatMessageDto> {
        requireRoomAccess(roomId, user)
        require(page >= 0) { "Page index must not be less than zero" }
        require(size > 0) { "Page size must not be less than one" }
        val offset = page.toLong() * size
        return chatMessageRepository.findByChatRoomIdOrderByCreatedAtDesc(roomId, size, offset)
            .reversed().map { ChatMessageDto.from(it) }
    }

    fun saveMessage(roomId: Long, sender: JtsUser, req: SendMessageRequest): ChatMessageDto {
        require(req.content.isNotBlank()) { "메시지 내용을 입력해 주세요" }
        require(req.content.length <= 2000) { "메시지는 2000자 이내로 입력해 주세요" }
        val room = requireRoomAccess(roomId, sender)
        val msg = ChatMessage(
            chatRoom = room, sender = sender,
            content = req.content, messageType = req.messageType,
            fileUrl = req.fileUrl, fileName = req.fileName, progress = req.progress
        )
        chatMessageRepository.insert(msg)
        return ChatMessageDto.from(msg)
    }

    fun uploadFile(roomId: Long, user: JtsUser, file: MultipartFile): Map<String, String> {
        requireRoomAccess(roomId, user)
        val dir = Paths.get(uploadDir)
        if (!Files.exists(dir)) Files.createDirectories(dir)
        val filename = "${UUID.randomUUID()}_${file.originalFilename}"
        val path = dir.resolve(filename)
        file.transferTo(path.toFile())
        return mapOf("url" to "/uploads/$filename", "fileName" to (file.originalFilename ?: filename))
    }

    private fun requireRoomAccess(roomId: Long, user: JtsUser) =
        chatRoomRepository.findById(roomId)
            .orElseThrow { IllegalArgumentException("채팅방을 찾을 수 없습니다") }
            .also { requireJobAccess(it.jobSeq, user) }

    private fun requireJobAccess(jobSeq: Long, user: JtsUser) {
        require(scheduleRepository.existsJtsJobForUser(jobSeq.toString(), user.userSeq.toString())) {
            "일정 참여자만 채팅방을 이용할 수 있습니다"
        }
    }
}
