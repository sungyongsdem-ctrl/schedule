package com.schedule.app.controller

import com.schedule.app.domain.JtsUser
import com.schedule.app.dto.*
import com.schedule.app.service.FriendService
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/friends")
class FriendController(private val friendService: FriendService) {

    @GetMapping
    fun getFriends(@AuthenticationPrincipal user: JtsUser): ResponseEntity<List<FriendDto>> =
        ResponseEntity.ok(friendService.getFriends(user))

    @GetMapping("/search")
    fun searchUsers(
        @AuthenticationPrincipal user: JtsUser,
        @RequestParam keyword: String
    ): ResponseEntity<List<FriendCandidateDto>> =
        ResponseEntity.ok(friendService.searchUsers(user, keyword))

    @PostMapping
    fun addFriend(
        @AuthenticationPrincipal user: JtsUser,
        @RequestBody req: AddFriendRequest,
        request: HttpServletRequest
    ): ResponseEntity<FriendDto> =
        ResponseEntity.ok(friendService.addFriend(user, req, request.remoteAddr))

    @DeleteMapping("/{friendId}")
    fun removeFriend(@AuthenticationPrincipal user: JtsUser, @PathVariable friendId: Long): ResponseEntity<Void> {
        friendService.removeFriend(user, friendId)
        return ResponseEntity.noContent().build()
    }
}
