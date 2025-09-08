package com.example.gatewayservice.model.dto.response


data class UserInfo(
    val id: Long? = null,
    val name: String? = null,
    val email: String? = null,
    val imageUrl: String? = null,
    val roles: Set<Role>? = null,
    val authProvider: AuthProvider
)

enum class AuthProvider {
    google,
    github,
    facebook
}


enum class Role {
    USER,
    ADMIN
}
