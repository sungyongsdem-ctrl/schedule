package com.schedule.app.service

import com.schedule.app.domain.JtsUser
import com.schedule.app.dto.AddFriendRequest
import com.schedule.app.dto.FriendCandidateDto
import com.schedule.app.dto.FriendDto
import com.schedule.app.repository.FriendRepository
import com.schedule.app.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional
class FriendService(
    private val friendRepository: FriendRepository,
    private val userRepository: UserRepository
) {
    fun getFriends(user: JtsUser): List<FriendDto> =
        friendRepository.findByUserId(user.userSeq).map { FriendDto.from(it) }

    fun searchUsers(user: JtsUser, keyword: String): List<FriendCandidateDto> {
        val query = keyword.trim()
        require(query.isNotEmpty()) { "이름 또는 아이디를 입력하세요" }
        return userRepository.findJtsUsersByNameOrId(query, user.userSeq.toString())
            .mapNotNull { candidate ->
                candidate.userId.takeIf { it.isNotBlank() }
                    ?.let { FriendCandidateDto(candidate.userSeq, candidate.userNm, it) }
            }
    }

    fun addFriend(user: JtsUser, req: AddFriendRequest, remoteAddress: String): FriendDto {
        require(req.friendUserSeq > 0) { "추가할 사용자를 선택하세요" }
        val friendUser = userRepository.findJtsUserBySeq(req.friendUserSeq)
            .orElseThrow { IllegalArgumentException("사용자를 찾을 수 없습니다") }
        require(friendUser.userId.isNotBlank()) { "JTS 사용자 아이디가 없습니다" }
        if (friendUser.userSeq == user.userSeq) error("자기 자신을 친구로 추가할 수 없습니다")
        if (friendRepository.existsByUserIdAndFriendUserId(user.userSeq, friendUser.userSeq)) error("이미 친구입니다")
        check(friendRepository.insertJtsFriend(user.userSeq, friendUser.userSeq, remoteAddress) == 1) {
            "JTS 친구 정보를 저장하지 못했습니다"
        }
        return FriendDto(
            id = friendUser.userSeq,
            user = com.schedule.app.dto.JtsUserDto.from(friendUser),
            nickname = null,
            addedAt = LocalDateTime.now().toString()
        )
    }

    fun removeFriend(user: JtsUser, friendId: Long) {
        if (friendRepository.deleteByUserIdAndFriendUserId(user.userSeq, friendId) == 0) {
            throw IllegalArgumentException("친구를 찾을 수 없습니다")
        }
    }
}
