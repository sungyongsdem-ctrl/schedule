package com.schedule.app.domain

import java.time.LocalDateTime

data class User(
    var id: Long = 0,
    var name: String = "",
    var phone: String = "",
    var mobileNumber: String? = null,
    var password: String = "",
    var email: String? = null,
    var birthDate: String? = null,
    var address: String? = null,
    var addressDetail: String? = null,
    var zip: String? = null,
    var userId: String? = null,
    var userSeCd: String? = null,
    var profileImage: String? = null,
    var createdAt: LocalDateTime = LocalDateTime.now(),
    var updatedAt: LocalDateTime = LocalDateTime.now()
)

data class UserCredentials(
    var id: String = "",
    var password: String = ""
)
