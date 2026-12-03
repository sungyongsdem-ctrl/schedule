package com.schedule.app.repository

import com.schedule.app.domain.*
import org.apache.ibatis.annotations.Param
import java.util.Optional

interface UserRepository {
    fun findById(@Param("id") id: Long): Optional<JtsUser>
    fun findByPhone(@Param("phone") phone: String): Optional<JtsUser>
    fun findJtsUsersByNameOrId(
        @Param("keyword") keyword: String,
        @Param("currentUserSeq") currentUserSeq: String
    ): List<JtsUser>
    fun findJtsUserBySeq(@Param("userSeq") userSeq: Long): Optional<JtsUser>
    fun existsJtsUserId(@Param("userId") userId: String): Boolean
    fun findJtsCredentialsByUserId(@Param("userId") userId: String): List<JtsUserCredentials>
    fun findJtsCredentialsByUserSeq(@Param("userSeq") userSeq: String): List<JtsUserCredentials>
    fun updateJtsPassword(
        @Param("userSeq") userSeq: String,
        @Param("password") password: String
    ): Int
    fun insertJtsUser(@Param("user") user: JtsUser): Int
    fun updateJtsProfile(@Param("user") user: JtsUser): Int
    fun existsByPhone(@Param("phone") phone: String): Boolean
    fun findAllById(@Param("ids") ids: Collection<Long>): List<JtsUser>
}

interface ScheduleRepository {
    fun findJtsJobById(@Param("jobSeq") jobSeq: String): Optional<JtsJob>
    fun findJtsJobByUserSeq(@Param("userSeq") userSeq: String,  date: String): List<JtsJob>
    fun findOwnedJobTemplates(@Param("userSeq") userSeq: String): List<JtsJobTmplt>
    fun existsAutoGenerationExclusion(
        @Param("templateJobSeq") templateJobSeq: String,
        @Param("userSeq") userSeq: String,
        @Param("date") date: String
    ): Boolean
    fun insertAutoGenerationExclusion(
        @Param("templateJobSeq") templateJobSeq: String,
        @Param("userSeq") userSeq: String,
        @Param("date") date: String
    ): Int
    fun existsJtsJobByTemplateAndDate(
        @Param("templateJobSeq") templateJobSeq: String,
        @Param("userSeq") userSeq: String,
        @Param("date") date: String
    ): Boolean
    fun findChildJtsJobIds(@Param("jobSeq") jobSeq: String): List<String>
    fun existsJtsJobForUser(
        @Param("jobSeq") jobSeq: String,
        @Param("userId") userId: String
    ): Boolean
    fun findOwnedTopLevelJobTemplateTree(
        @Param("jobSeq") jobSeq: String,
        @Param("userSeq") userSeq: String
    ): List<JtsJobTmplt>
    fun findJtsJobByUserAndDateRange(
        @Param("userId") userId: String,
        @Param("startDate") startDate: String,
        @Param("endDate") endDate: String
    ): List<JtsJob>
    fun findJtsJobMemberUserIds(@Param("jobSeq") jobSeq: String): List<Long>
    fun insertJtsJobMember(
        @Param("jobSeq") jobSeq: String,
        @Param("userId") userId: String,
        @Param("actorId") actorId: String,
        @Param("remoteAddress") remoteAddress: String
    ): Int
    fun insertJtsJob(@Param("job") job: JtsJob): Int
    fun updateJtsJobProgress(
        @Param("jobSeq") jobSeq: String,
        @Param("ownerId") ownerId: String,
        @Param("progress") progress: Int
    ): Int
    fun updateJtsJobDetails(
        @Param("job") job: JtsJob,
        @Param("ownerId") ownerId: String
    ): Int
    fun deleteJtsJobMembers(@Param("jobSeq") jobSeq: String): Int
    fun deleteScheduleTodosByJob(@Param("jobSeq") jobSeq: String): Int
    fun deleteJtsJob(@Param("jobSeq") jobSeq: String, @Param("ownerId") ownerId: String): Int
}

interface ChatRoomRepository {
    fun findById(@Param("id") id: Long): Optional<ChatRoom>
    fun findByJobSeq(@Param("jobSeq") jobSeq: Long): Optional<ChatRoom>
    fun deleteByJobSeq(@Param("jobSeq") jobSeq: Long): Int
    fun insert(
        @Param("room") room: ChatRoom,
        @Param("userId") userId: String
    ): Int
}

interface ChatMessageRepository {
    fun deleteByJobSeq(@Param("jobSeq") jobSeq: Long): Int
    fun findByChatRoomIdOrderByCreatedAtDesc(
        @Param("chatRoomId") chatRoomId: Long,
        @Param("limit") limit: Int,
        @Param("offset") offset: Long
    ): List<ChatMessage>
    fun insert(@Param("message") message: ChatMessage): Int
}

interface FriendRepository {
    fun findByUserId(@Param("userId") userId: Long): List<Friend>
    fun existsByUserIdAndFriendUserId(
        @Param("userId") userId: Long,
        @Param("friendUserId") friendUserId: Long
    ): Boolean
    fun insertJtsFriend(
        @Param("userId") userId: Long,
        @Param("friendUserId") friendUserId: Long,
        @Param("remoteAddress") remoteAddress: String
    ): Int
    fun deleteByUserIdAndFriendUserId(
        @Param("userId") userId: Long,
        @Param("friendUserId") friendUserId: Long
    ): Int
}

interface PaymentInfoRepository {
    fun findByUserId(@Param("userId") userId: Long): Optional<PaymentInfo>
    fun insert(@Param("payment") payment: PaymentInfo): Int
    fun update(@Param("payment") payment: PaymentInfo): Int
}
