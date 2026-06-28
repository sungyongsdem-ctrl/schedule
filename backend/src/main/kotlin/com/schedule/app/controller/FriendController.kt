package com.schedule.app.controller

import com.schedule.app.domain.User
import com.schedule.app.dto.*
import com.schedule.app.service.FriendService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/friends")
class FriendController(private val friendService: FriendService) {

    @GetMapping
    fun getFriends(@AuthenticationPrincipal user: User): ResponseEntity<List<FriendDto>> =
        ResponseEntity.ok(friendService.getFriends(user))

    @PostMapping
    fun addFriend(@AuthenticationPrincipal user: User, @RequestBody req: AddFriendRequest): ResponseEntity<FriendDto> =
        ResponseEntity.ok(friendService.addFriend(user, req))

    @DeleteMapping("/{friendId}")
    fun removeFriend(@AuthenticationPrincipal user: User, @PathVariable friendId: Long): ResponseEntity<Void> {
        friendService.removeFriend(user, friendId)
        return ResponseEntity.noContent().build()
    }
}
