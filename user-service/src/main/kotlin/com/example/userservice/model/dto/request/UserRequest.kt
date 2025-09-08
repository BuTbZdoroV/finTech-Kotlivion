package com.example.userservice.model.dto.request

import com.example.userservice.model.entity.Role

data class UserRequest(
    val id: Long? = null,
    val username: String? = null,
    val email: String? = null,
    val roles: Set<Role> = setOf(),
    val identityData: UserIdentityRequest? = null
)
