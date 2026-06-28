package com.schedule.app.repository

import com.schedule.app.domain.*
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.Optional

interface UserRepository : JpaRepository<User, Long> {
    fun findByPhone(phone: String): Optional<User>
    fun existsByPhone(phone: String): Boolean
}

interface ScheduleRepository : JpaRepository<Schedule, Long> {
    @Query("""
        SELECT DISTINCT s FROM Schedule s
        LEFT JOIN FETCH s.createdBy
        LEFT JOIN FETCH s.participants
        WHERE (s.createdBy.id = :userId OR :userId MEMBER OF s.participants)
        AND (s.startDate <= :endDate AND (s.endDate IS NULL AND s.startDate >= :startDate OR s.endDate >= :startDate))
        ORDER BY s.startDate ASC, s.startTime ASC
    """)
    fun findByParticipantAndDateRange(
        @Param("userId") userId: Long,
        @Param("startDate") startDate: String,
        @Param("endDate") endDate: String
    ): List<Schedule>
}

interface ChatRoomRepository : JpaRepository<ChatRoom, Long> {
    fun findByScheduleId(scheduleId: Long): Optional<ChatRoom>
}

interface ChatMessageRepository : JpaRepository<ChatMessage, Long> {
    fun findByChatRoomIdOrderByCreatedAtDesc(chatRoomId: Long, pageable: Pageable): Page<ChatMessage>
}

interface FriendRepository : JpaRepository<Friend, Long> {
    fun findByUserId(userId: Long): List<Friend>
    fun findByUserIdAndFriendUserId(userId: Long, friendUserId: Long): Optional<Friend>
    fun existsByUserIdAndFriendUserId(userId: Long, friendUserId: Long): Boolean
}

interface PaymentInfoRepository : JpaRepository<PaymentInfo, Long> {
    fun findByUserId(userId: Long): Optional<PaymentInfo>
}
