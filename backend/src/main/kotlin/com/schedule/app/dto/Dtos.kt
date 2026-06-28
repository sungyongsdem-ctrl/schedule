package com.schedule.app.dto

import com.schedule.app.domain.*

// Auth
data class RegisterRequest(val name: String, val phone: String, val password: String, val email: String? = null)
data class LoginRequest(val phone: String, val password: String)
data class LoginResponse(val token: String, val user: UserDto)
data class ChangePasswordRequest(val currentPassword: String, val newPassword: String)
data class UpdateProfileRequest(val name: String?, val phone: String?, val email: String?, val birthDate: String?, val address: String?)

// User
data class UserDto(val id: Long, val name: String, val phone: String, val email: String?, val birthDate: String?, val address: String?, val profileImage: String?) {
    companion object {
        fun from(u: User) = UserDto(u.id, u.name, u.phone, u.email, u.birthDate, u.address, u.profileImage)
    }
}

// Schedule
data class ScheduleRequest(
    val title: String,
    val description: String?,
    val type: ScheduleType,
    val startDate: String,
    val endDate: String?,
    val startTime: String?,
    val endTime: String?,
    val recurringType: RecurringType?,
    val recurringEndDate: String?,
    val location: String?,
    val color: String?,
    val invitedUserIds: List<Long> = emptyList()
)

data class InviteRequest(val userIds: List<Long>)
data class ProgressRequest(val progress: Int)

data class ScheduleDto(
    val id: Long,
    val title: String,
    val description: String?,
    val type: ScheduleType,
    val startDate: String,
    val endDate: String?,
    val startTime: String?,
    val endTime: String?,
    val recurringType: RecurringType?,
    val recurringEndDate: String?,
    val location: String?,
    val color: String?,
    val progress: Int?,
    val createdBy: UserDto,
    val participants: List<UserDto>,
    val chatRoomId: Long?,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun from(s: Schedule) = ScheduleDto(
            id = s.id, title = s.title, description = s.description, type = s.type,
            startDate = s.startDate, endDate = s.endDate, startTime = s.startTime, endTime = s.endTime,
            recurringType = s.recurringType, recurringEndDate = s.recurringEndDate,
            location = s.location, color = s.color, progress = s.progress,
            createdBy = UserDto.from(s.createdBy),
            participants = s.participants.map { UserDto.from(it) },
            chatRoomId = s.chatRoom?.id,
            createdAt = s.createdAt.toString(), updatedAt = s.updatedAt.toString()
        )
    }
}

// Chat
data class SendMessageRequest(val content: String, val messageType: MessageType = MessageType.TEXT, val fileUrl: String? = null, val fileName: String? = null, val progress: Int? = null)

data class ChatMessageDto(
    val id: Long, val chatRoomId: Long, val sender: UserDto,
    val content: String, val messageType: MessageType,
    val fileUrl: String?, val fileName: String?, val progress: Int?,
    val createdAt: String
) {
    companion object {
        fun from(m: ChatMessage) = ChatMessageDto(
            id = m.id, chatRoomId = m.chatRoom.id, sender = UserDto.from(m.sender),
            content = m.content, messageType = m.messageType,
            fileUrl = m.fileUrl, fileName = m.fileName, progress = m.progress,
            createdAt = m.createdAt.toString()
        )
    }
}

// Friend
data class AddFriendRequest(val phone: String, val name: String)

data class FriendDto(val id: Long, val user: UserDto, val nickname: String?, val addedAt: String) {
    companion object {
        fun from(f: Friend) = FriendDto(f.id, UserDto.from(f.friendUser), f.nickname, f.addedAt.toString())
    }
}

// Payment
data class PaymentRequest(val cardCompany: String, val cardNumber: String, val cardHolder: String)

data class PaymentDto(val id: Long, val cardCompany: String, val cardNumber: String, val cardHolder: String) {
    companion object {
        fun from(p: PaymentInfo) = PaymentDto(p.id, p.cardCompany, p.cardNumber, p.cardHolder)
    }
}
