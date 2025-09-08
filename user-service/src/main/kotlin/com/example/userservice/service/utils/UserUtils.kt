package com.example.userservice.service.utils

import com.example.userservice.model.dto.request.UserRequest
import com.example.userservice.model.entity.User
import com.example.userservice.repository.UserRepository
import com.example.userservice.service.exception.InvalidRequestException
import com.example.userservice.service.exception.UserNotFoundException
import org.springframework.stereotype.Component

@Component
class UserUtils(val userRepository: UserRepository) {

    fun findByRequest(request: UserRequest): User = when {
        request.id != null -> userRepository.findById(request.id)
            .orElseThrow { UserNotFoundException("User not found by id: ${request.id}") }
        request.email != null -> userRepository.findByEmail(request.email)
            ?: throw UserNotFoundException("User not found by email: ${request.email}")
        request.username != null -> userRepository.findByUsername(request.username)
            ?: throw UserNotFoundException("User not found by nickName: ${request.username}")
        else -> throw InvalidRequestException("At least one search criteria must be provided")
    }
}