package com.example.userservice.model.entity.authinfo

import com.example.userservice.model.entity.AuthProvider
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.oauth2.core.user.OAuth2User
import java.security.Principal

data class UserPrincipal(
    val id: Long,
    private val _username: String,
    val email: String,
    val authProviders: MutableSet<AuthProvider>,
    private val _authorities: Collection<GrantedAuthority>,
    private val _attributes: Map<String, Any>
) : UserDetails, OAuth2User, Principal {

    override fun getAuthorities(): Collection<GrantedAuthority> {
        return _authorities
    }

    override fun getPassword(): String {
        return ""
    }

    override fun getUsername(): String {
        return email
    }

    override fun getAttributes(): Map<String, Any> {
        return _attributes
    }

    override fun getName(): String {
        return id.toString()
    }
}
