package com.schedule.app.domain

import java.time.LocalDateTime

data class ChatRoom(
    var id: Long = 0,
    var jobSeq: Long = 0,
    var createdAt: LocalDateTime = LocalDateTime.now()
)
