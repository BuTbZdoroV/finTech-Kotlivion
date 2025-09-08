package com.example.userservice.service.crypto

import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.Period
import java.util.regex.Pattern

@Service
class PassportValidationService {

    fun validatePassportData(
        passportSeriesNumber: String,
        firstName: String,
        lastName: String,
        birthDate: LocalDate
    ): ValidationResult {
        if (!isValidPassportFormat(passportSeriesNumber)) {
            return ValidationResult(false, "Неверный формат паспортных данных")
        }

        if (!isValidAge(birthDate)) {
            return ValidationResult(false, "Недействительная дата рождения")
        }

        if (!isValidName(firstName) || !isValidName(lastName)) {
            return ValidationResult(false, "Недействительные данные имени или фамилии")
        }

        return ValidationResult(true, "Данные прошли первоначальную проверку")
    }

    private fun isValidPassportFormat(passportSeriesNumber: String): Boolean {
        val pattern = Pattern.compile("^\\d{4}\\s?\\d{6}$")
        return pattern.matcher(passportSeriesNumber).matches()
    }

    private fun isValidAge(birthDate: LocalDate): Boolean {
        val age = Period.between(birthDate, LocalDate.now()).years
        return age in 14..120
    }

    private fun isValidName(name: String): Boolean {
        val pattern = Pattern.compile("^[a-zA-Zа-яА-ЯёЁ\\s-]+$")
        return pattern.matcher(name).matches() && name.length in 2..50
    }

    fun simulateExternalVerification(
        passportSeriesNumber: String,
        firstName: String,
        lastName: String,
        birthDate: LocalDate
    ): VerificationResult {
        Thread.sleep(2000)

        val isValid = passportSeriesNumber.hashCode() % 10 != 0 // 90% успешных проверок
        
        return if (isValid) {
            VerificationResult(true, "Паспортные данные подтверждены")
        } else {
            VerificationResult(false, "Паспортные данные не найдены в системе")
        }
    }

    data class ValidationResult(val isValid: Boolean, val message: String)
    data class VerificationResult(val isVerified: Boolean, val message: String)
}