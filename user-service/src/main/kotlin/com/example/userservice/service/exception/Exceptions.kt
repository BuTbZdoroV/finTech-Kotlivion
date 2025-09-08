package com.example.userservice.service.exception

import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException

open class InvalidRequestException(message: String) : ResponseStatusException(HttpStatus.BAD_REQUEST, message)
open class UserNotFoundException(message: String) : ResponseStatusException(HttpStatus.NOT_FOUND, message)