package com.schedule.app.domain

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "users")
data class User(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    var name: String,

    @Column(unique = true, nullable = false)
    var phone: String,

    @Column(nullable = false)
    var password: String,

    var email: String? = null,
    var birthDate: String? = null,
    var address: String? = null,
    var profileImage: String? = null,

    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    var updatedAt: LocalDateTime = LocalDateTime.now()
)
