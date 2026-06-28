package com.schedule.app.service

import com.schedule.app.domain.Friend
import com.schedule.app.domain.User
import com.schedule.app.dto.AddFriendRequest
import com.schedule.app.dto.FriendDto
import com.schedule.app.repository.FriendRepository
import com.schedule.app.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class FriendService(
    private val friendRepository: FriendRepository,
    private val userRepository: UserRepository
) {
    fun getFriends(user: User): List<FriendDto> =
        friendRepository.findByUserId(user.id).map { FriendDto.from(it) }

    fun addFriend(user: User, req: AddFriendRequest): FriendDto {
        val friendUser = userRepository.findByPhone(req.phone)
            .orElseThrow { IllegalArgumentException("해당 전화번호로 등록된 사용자가 없습니다") }
        if (friendUser.id == user.id) error("자기 자신을 친구로 추가할 수 없습니다")
        if (friendRepository.existsByUserIdAndFriendUserId(user.id, friendUser.id)) error("이미 친구입니다")
        val friend = friendRepository.save(Friend(user = user, friendUser = friendUser))
        return FriendDto.from(friend)
    }

    fun removeFriend(user: User, friendId: Long) {
        val friend = friendRepository.findById(friendId).orElseThrow { IllegalArgumentException("친구를 찾을 수 없습니다") }
        if (friend.user.id != user.id) error("권한이 없습니다")
        friendRepository.delete(friend)
    }
}
