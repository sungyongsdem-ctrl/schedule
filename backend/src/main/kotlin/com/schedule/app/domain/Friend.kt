package com.schedule.app.domain

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "friends", uniqueConstraints = [UniqueConstraint(columnNames = ["user_id", "friend_user_id"])])
data class Friend(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "friend_user_id", nullable = false)
    val friendUser: User,

    var nickname: String? = null,

    @Column(nullable = false, updatable = false)
    val addedAt: LocalDateTime = LocalDateTime.now()
)
