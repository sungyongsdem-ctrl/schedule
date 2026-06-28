package com.schedule.app.domain

import jakarta.persistence.*
import java.time.LocalDateTime

enum class ScheduleType { DAILY, PERIOD, RECURRING, SPECIAL }
enum class RecurringType { WEEKLY, MONTHLY, YEARLY }

@Entity
@Table(name = "schedules")
data class Schedule(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    var title: String,

    var description: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var type: ScheduleType,

    @Column(nullable = false)
    var startDate: String,

    var endDate: String? = null,
    var startTime: String? = null,
    var endTime: String? = null,

    @Enumerated(EnumType.STRING)
    var recurringType: RecurringType? = null,

    var recurringEndDate: String? = null,
    var location: String? = null,
    var color: String? = null,
    var progress: Int? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    val createdBy: User,

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "schedule_participants",
        joinColumns = [JoinColumn(name = "schedule_id")],
        inverseJoinColumns = [JoinColumn(name = "user_id")]
    )
    val participants: MutableSet<User> = mutableSetOf(),

    @OneToOne(mappedBy = "schedule", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var chatRoom: ChatRoom? = null,

    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    var updatedAt: LocalDateTime = LocalDateTime.now()
)
