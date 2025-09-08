package com.example.userservice.model.dto.response

import java.time.LocalDate

data class UserIdentityResponse(
    val id: Long? = null,
    var passportSeriesNumber: String? = null,
    var firstName: String? = null,
    var lastName: String? = null,
    var patronymic: String? = null,
    var birthDate: LocalDate? = null,
)
