package com.example.userservice.service.auth

import com.example.userservice.model.dto.request.LoginRequest
import com.example.userservice.model.dto.request.SignupRequest
import com.example.userservice.model.entity.AuthProvider
import com.example.userservice.model.entity.Role
import com.example.userservice.model.entity.User
import com.example.userservice.model.entity.authinfo.toUserPrincipal
import com.example.userservice.repository.UserRepository
import com.example.userservice.service.jwt.util.JwtUtils
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler
import org.springframework.stereotype.Service

private const val TOKEN_KEY = "token"

@Service
class AuthService(
    val userRepository: UserRepository,
    val jwtUtils: JwtUtils,
    @param:Value("\${user-service.url}")
    val userServiceUrl: String
) {

    val logger: Logger = LoggerFactory.getLogger(this.javaClass)

    fun register(request: SignupRequest): ResponseEntity<Any> {
        return when (request.provider) {
            AuthProvider.google -> if (userRepository.existsByEmail(request.email)) {
                ResponseEntity("Email already exists", HttpStatus.CONFLICT)
            } else {
                User(
                    email = request.email, username = request.username,
                    providers = mutableSetOf(request.provider),
                    roles = mutableSetOf(Role.USER),
                )
                    .run { userRepository.save(this) }
                    .run { jwtUtils.generateToken(this.toUserPrincipal()) }
                    .run { ResponseEntity.ok(mapOf(TOKEN_KEY to this)) }
            }

            else -> {
                return ResponseEntity("Bad Provider", HttpStatus.BAD_REQUEST)
            }
        }
    }

    fun login(request: LoginRequest): ResponseEntity<Any> {
        return when (request.provider) {
            AuthProvider.google -> ResponseEntity.status(HttpStatus.FOUND)
                .header(
                    HttpHeaders.LOCATION,
                    "$userServiceUrl/v1/users/oauth2/authorization/${request.provider}")
                .build()

            else -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("Unauthorized Provider")
        }
    }

    fun logout(request: HttpServletRequest, response: HttpServletResponse){
        var token = request.getHeader(HttpHeaders.AUTHORIZATION)

        if (token.isNullOrEmpty() || !token.startsWith("Bearer ")) {
            logger.warn("No Authorization header found")
            response.status = HttpServletResponse.SC_UNAUTHORIZED
            response.sendRedirect("/")
            return
        }

        token = token.replace("Bearer ", "")

        if (!jwtUtils.isTokenValid(token)) {
            logger.warn("Invalid Token")
            response.status = HttpServletResponse.SC_UNAUTHORIZED
            response.sendRedirect("/")
            return
        }

        logger.info("Logout request received: $token")

        SecurityContextLogoutHandler().logout(request, response, null)
        response.status = HttpServletResponse.SC_OK

    }


}