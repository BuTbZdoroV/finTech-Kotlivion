package com.example.userservice.service

import com.example.userservice.model.dto.request.UserIdentityRequest
import com.example.userservice.model.dto.request.UserRequest
import com.example.userservice.model.dto.response.UserIdentityResponse
import com.example.userservice.model.dto.response.UserResponse
import com.example.userservice.model.entity.UserIdentity
import com.example.userservice.model.entity.VerificationStatus
import com.example.userservice.repository.UserRepository
import com.example.userservice.service.crypto.EncryptionService
import com.example.userservice.service.crypto.PassportValidationService
import com.example.userservice.service.utils.UserUtils
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException

@Service
class UserService(
    val userRepository: UserRepository,
    val userUtils: UserUtils,
    val encryptionService: EncryptionService,
    val passportValidationService: PassportValidationService
) {


    @Transactional(readOnly = true)
    fun getFullData(request: UserRequest): ResponseEntity<Any> {
        return userUtils.findByRequest(request)
            .run {
                UserResponse(
                    id = this.id,
                    username = this.username,
                    email = encryptionService.encrypt(this.email),
                    roles = this.roles,
                    providers = this.providers,
                    createdAt = this.createdAt
                )
            }.run { ResponseEntity.ok(this) }
    }


    @Transactional
    fun updateIdentityData(request: UserIdentityRequest): ResponseEntity<Any> {

        val validationResult = passportValidationService.validatePassportData(
            request.passportSeriesNumber,
            request.firstName,
            request.lastName,
            request.birthDate
        )

        if (!validationResult.isValid) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, validationResult.message)
        }

        return userRepository.findById(request.userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
            .apply {
                when (this.verificationStatus) {
                    VerificationStatus.VERIFICATION_PENDING -> throw ResponseStatusException(HttpStatus.CONFLICT, "Verification pending.")
                    VerificationStatus.VERIFIED -> throw ResponseStatusException(HttpStatus.CONFLICT, "Verification active.")
                    VerificationStatus.REJECTED,
                    VerificationStatus.NOT_VERIFIED -> return@apply
                    else -> throw ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error.")
                }
            }
            .apply {
                identityData = UserIdentity(
                    user = this,
                    firstName = request.firstName,
                    lastName = request.lastName,
                    patronymic = request.patronymic,
                    birthDate = request.birthDate,
                    passportSeriesNumber = encryptionService.encrypt(request.passportSeriesNumber),
                )
                verificationStatus = VerificationStatus.VERIFICATION_PENDING
            }
            .run { userRepository.save(this) }
            .also { simulateVerificationProcess(it.id!!, request) }
            .run { ResponseEntity.ok("Данные приняты на проверку. Ожидайте подтверждения.") }
    }

    @Async
    fun simulateVerificationProcess(userId: Long, request: UserIdentityRequest) {
        val verificationResult = passportValidationService.simulateExternalVerification(
            request.passportSeriesNumber,
            request.firstName,
            request.lastName,
            request.birthDate
        )

        userRepository.findById(userId).get().run {
            this.verificationStatus = if (verificationResult.isVerified) {
                VerificationStatus.VERIFIED
            } else {
                VerificationStatus.REJECTED
            }
        }
    }

    @Transactional(readOnly = true)
    fun getVerificationStatus(userId: Long): ResponseEntity<Any> {
        return userRepository.findById(userId).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
            .run { ResponseEntity.ok(mapOf("verificationStatus" to this.verificationStatus)) }
    }


}