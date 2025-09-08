package com.example.userservice.model.dto.request

import jakarta.persistence.Column
import java.time.LocalDate

data class UserIdentityRequest(
    val id: Long? = null,
    val userId: Long,
    val passportSeriesNumber: String,
    val firstName: String,
    val lastName: String,
    val birthDate: LocalDate,
    val patronymic: String? = null,
)
