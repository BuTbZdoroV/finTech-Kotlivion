package com.example.userservice.controller.auth

import com.example.userservice.model.dto.request.LoginRequest
import com.example.userservice.model.dto.request.SignupRequest
import com.example.userservice.service.auth.AuthService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/users/auth")
class AuthController(val authService: AuthService) {


    @PostMapping("/register")
    fun register(request: SignupRequest): ResponseEntity<Any> {
        return authService.register(request)
    }

    @PostMapping("/login")
    fun login(request: LoginRequest): ResponseEntity<Any> {
        return authService.login(request)
    }



}