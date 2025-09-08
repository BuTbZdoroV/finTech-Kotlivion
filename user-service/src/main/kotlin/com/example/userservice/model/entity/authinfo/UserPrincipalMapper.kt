package com.example.userservice.model.entity.authinfo

import com.example.userservice.model.entity.User
import org.springframework.security.core.authority.SimpleGrantedAuthority

fun User.toUserPrincipal(attributes: Map<String, Any> = mutableMapOf()): UserPrincipal {
    val authorities = this.roles.map { SimpleGrantedAuthority(it.name) }

    return UserPrincipal(
        id = this.id ?: throw IllegalArgumentException("id is null"),
        _username = this.username,
        email = this.email,
        _authorities = authorities,
        authProviders = this.providers,
        _attributes = attributes
    )
}
