package com.example.userservice.model.dto.request

import com.example.userservice.model.entity.AuthProvider

data class LoginRequest(
    val username: String,
    val email: String,
    val provider: AuthProvider
)
