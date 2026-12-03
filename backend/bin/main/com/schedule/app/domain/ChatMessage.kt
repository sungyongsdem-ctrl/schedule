package com.schedule.app.domain

import java.time.LocalDateTime

enum class MessageType { TEXT, FILE, IMAGE, PROGRESS }

data class ChatMessage(
    var id: Long = 0,
    var chatRoom: ChatRoom = ChatRoom(),
    var sender: JtsUser = JtsUser(),
    var content: String = "",
    var messageType: MessageType = MessageType.TEXT,
    var fileUrl: String? = null,
    var fileName: String? = null,
    var progress: Int? = null,
    var createdAt: LocalDateTime = LocalDateTime.now()
)
