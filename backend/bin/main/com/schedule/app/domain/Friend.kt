package com.schedule.app.domain

import java.time.LocalDateTime

data class Friend(
    var id: Long = 0,
    var user: JtsUser = JtsUser(),
    var friendUser: JtsUser = JtsUser(),
    var nickname: String? = null,
    var addedAt: LocalDateTime = LocalDateTime.now()
)
