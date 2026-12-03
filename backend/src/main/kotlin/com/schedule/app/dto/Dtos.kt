package com.schedule.app.dto

import com.schedule.app.domain.*
import java.time.LocalDateTime

// Auth
data class RegisterRequest(
    val userId: String,
    val userSeCd: String,
    val password: String,
    val userNm: String,
    val email: String?,
    val emailVerificationToken: String?
)
data class LoginRequest(val userId: String, val password: String)
data class SendEmailCodeRequest(val email: String)
data class VerifyEmailCodeRequest(val email: String, val code: String)
data class LoginResponse(val token: String, val user: JtsUserDto)
data class ChangePasswordRequest(val currentPassword: String, val newPassword: String)
data class UpdateProfileRequest(
    val name: String?,
    val phone: String?,
    val email: String?,
    val birthDate: String?,
    val address: String?,
    val addressDetail: String? = null,
    val zip: String? = null
)

// User
/*data class UserDto(
    val id: Long,
    val name: String,
    val phone: String,
    val email: String?,
    val birthDate: String?,
    val address: String?,
    val addressDetail: String?,
    val zip: String?,
    val userId: String?,
    val userSeCd: String?,
    val profileImage: String?
) {
    companion object {
        fun from(u: User) = UserDto(
            u.id, u.name, if (u.userId != null) u.mobileNumber.orEmpty() else u.phone,
            u.email, u.birthDate, u.address,
            u.addressDetail, u.zip, u.userId, u.userSeCd, u.profileImage
        )
    }
}*/
data class JtsUserDto(
    val userSeq: Long,
    val userId: String?,
    val userSeCd: String?,
    val userPwd: String?,
    val userNm: String?,
    val brdt: String?,
    val mblTnenc: String?,
    val homeTelno: String?,
    val officeTelno: String?,
    val faxNo: String?,
    val homeAddr: String?,
    val homeAddrDtl: String?,
    val zip: String?,
    val cval: String?,
    val dval: String?,
    val regDt: String?,
    val emenc: String?,
    val lockAt: String?,
    val lockCnt: Long,
    val lockLastPnttm: String?,
    val startTelno: String?,
    val middleTelno: String?,
    val endTelno: String?,
    val useYn: String?,
    val sysRegUser: String?,
    val sysRegIp: String?,
    val sysRegDt: LocalDateTime,
    val sysUpdUser: String?,
    val sysUpdIp: String?,
    val sysUpdDt: LocalDateTime,
) {
    val id: Long
        get() = userSeq

    val name: String
        get() = userNm.orEmpty()

    val phone: String
        get() = if (!userId.isNullOrBlank()) mblTnenc.orEmpty() else homeTelno.orEmpty()

    val email: String?
        get() = emenc

    val birthDate: String?
        get() = brdt

    val address: String?
        get() = homeAddr

    val addressDetail: String?
        get() = homeAddrDtl

    val profileImage: String? = null

    val createdAt: LocalDateTime
        get() = sysRegDt

    val updatedAt: LocalDateTime
        get() = sysUpdDt

    companion object {
        fun from(u: JtsUser) = JtsUserDto(
            u.userSeq, u.userId, u.userSeCd, null, u.userNm, u.brdt, u.mblTnenc,
            u.homeTelno, u.officeTelno, u.faxNo, u.homeAddr, u.homeAddrDtl, u.zip, u.cval,
            u.dval, u.regDt, u.emenc, u.lockAt, u.lockCnt, u.lockLastPnttm, u.startTelno,
            u.middleTelno, u.endTelno, u.useYn, u.sysRegUser, u.sysRegIp, u.sysRegDt,
            u.sysUpdUser, u.sysUpdIp, u.sysUpdDt        )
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
    val timeZone: String,
    val recurringType: RecurringType?,
    val recurringEndDate: String?,
    val recurringWeekdays: List<String> = emptyList(),
    val repSpecialApplyDt1: String? = null,
    val repSpecialApplyDt2: String? = null,
    val repSpecialApplyDt3: String? = null,
    val location: String?,
    val color: String?,
    val invitedUserIds: List<Long> = emptyList(),
    val templateJobSeq: String? = null
)

// JtsJobTmplt
data class JtsJobTmplt(
    val jobSeq : String?,
    val userSeq : String?,
    val upJobSeq : String?,
    val coworkSeq : String?,
    val jobNm : String?,
    val jobDtl : String?,
    val jobLoc : String?,
    val jobStDt : String?,
    val jobEndDt : String?,
    val jobStDttm : String?,
    val jobEndDttm : String?,
    val publicYn : String?,
    val weekSeCd : String?,
    val daySeAplyDt : String?,
    val repSeCd : String?,
    val repSpclAplyDt1 : String?,
    val repSpclAplyDt2 : String?,
    val repSpclAplyDt3 : String?,
    val jobAplyYn : String?,
    val monInYn : String?,
    val tueInYn : String?,
    val wedInYn : String?,
    val thuInYn : String?,
    val friInYn : String?,
    val satInYn : String?,
    val sunInYn : String?,
    val prgrsRto : String?,
    val mainJobYn : String?,
    val sysRegUser : String?,
    val sysRegIp : String?,
    val sysUpdUser : String?,
    val sysUpdIp : String?,
    val progress : String?,
    val sender : String?,
    val invitedUserIds: List<Long> = emptyList()
)

data class InviteRequest(val userIds: List<Long>)
data class ProgressRequest(val progress: Int)
data class ScheduleEditRequest(
    val title: String,
    val description: String?,
    val startTime: String,
    val endTime: String,
    val timeZone: String
)

data class ScheduleDto(
    val id: Long,
    val parentId: Long?,
    val title: String,
    val description: String?,
    val type: ScheduleType,
    val startDate: String,
    val endDate: String?,
    val startTime: String?,
    val endTime: String?,
    val recurringType: RecurringType?,
    val recurringEndDate: String?,
    val recurringWeekdays: List<String> = emptyList(),
    val repSpecialApplyDt1: String?,
    val repSpecialApplyDt2: String?,
    val repSpecialApplyDt3: String?,
    val location: String?,
    val color: String?,
    val progress: Int?,
    val createdBy: JtsUserDto,
    val participants: List<JtsUserDto>,
    val chatRoomId: Long?,
    val createdAt: String,
    val updatedAt: String
)

data class AddScheduleTodoRequest(
    val todoTmpltJobSeq: String,
    val todoJobSeq: String
)

data class UpdateScheduleTodoRequest(val cmpltYn: String)

data class ScheduleTodoDto(
    val jobSeq: String,
    val todoJobSeq: String,
    val upTodoJobSeq: String,
    val todoJobSeCd: String,
    val todoTitle: String,
    val todoTmpltJobSeq: String?,
    val tmpltTodoJobSeq: String?,
    val todoGroupTitle: String?,
    val todoOrd: Int,
    val cmpltYn: String
)

// Chat
data class OpenChatRoomRequest(val jobSeq: Long)
data class ChatRoomDto(val id: Long, val jobSeq: Long)

data class SendMessageRequest(val content: String, val messageType: MessageType = MessageType.TEXT, val fileUrl: String? = null, val fileName: String? = null, val progress: Int? = null)

data class ChatMessageDto(
    val id: Long, val chatRoomId: Long, val sender: JtsUserDto,
    val content: String, val messageType: MessageType,
    val fileUrl: String?, val fileName: String?, val progress: Int?,
    val createdAt: String
) {
    companion object {
        fun from(m: ChatMessage) = ChatMessageDto(
            id = m.id, chatRoomId = m.chatRoom.id, sender = JtsUserDto.from(m.sender),
            content = m.content, messageType = m.messageType,
            fileUrl = m.fileUrl, fileName = m.fileName, progress = m.progress,
            createdAt = m.createdAt.toString()
        )
    }
}

// Friend
data class AddFriendRequest(val friendUserSeq: Long)
data class FriendCandidateDto(val id: Long, val name: String, val userId: String)

data class FriendDto(val id: Long, val user: JtsUserDto, val nickname: String?, val addedAt: String) {
    companion object {
        fun from(f: Friend) = FriendDto(f.id, JtsUserDto.from(f.friendUser), f.nickname, f.addedAt.toString())
    }
}

// Payment
data class PaymentRequest(val cardCompany: String, val cardNumber: String, val cardHolder: String)

data class PaymentDto(val id: Long, val cardCompany: String, val cardNumber: String, val cardHolder: String) {
    companion object {
        fun from(p: PaymentInfo) = PaymentDto(p.id, p.cardCompany, p.cardNumber, p.cardHolder)
    }
}
