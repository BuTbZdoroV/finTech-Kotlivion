package com.example.userservice.controller

import com.example.userservice.model.dto.request.UserIdentityRequest
import com.example.userservice.model.dto.request.UserRequest
import com.example.userservice.service.UserService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("/api/v1/users")
class UserController(val userService: UserService) {


    @GetMapping("/getFullData")
    fun getFullData(
        @RequestHeader(value = "X-User-Id") id: Long,
    ): ResponseEntity<Any> {
        return userService.getFullData(UserRequest(id = id))
    }

    @GetMapping("/getVerificationStatus")
    fun getVerificationStatus(@RequestHeader(value = "X-User-Id") userId: Long): ResponseEntity<Any> {
        return userService.getVerificationStatus(userId)
    }

    @PostMapping("/updateIdentityData")
    fun updateIdentityData(request: UserIdentityRequest): ResponseEntity<Any> {
        return userService.updateIdentityData(request)
    }


}