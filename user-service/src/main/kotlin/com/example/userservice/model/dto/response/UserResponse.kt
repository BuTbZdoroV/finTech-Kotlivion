package com.example.userservice.model.dto.response

import com.example.userservice.model.dto.request.UserIdentityRequest
import com.example.userservice.model.entity.AuthProvider
import com.example.userservice.model.entity.Role
import java.time.LocalDateTime

data class UserResponse(
    val id: Long? = null,
    val username: String? = null,
    val email: String? = null,
    val roles: Set<Role> = setOf(),
    val providers: Set<AuthProvider> = setOf(),
    val createdAt: LocalDateTime? = null,
    val identityData: UserIdentityResponse? = null

)
