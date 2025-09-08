package com.example.userservice.model.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "users")
data class User(

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(unique = true)
    var username: String,

    @Column(unique = true)
    var email: String,

    var password: String? = null,

    @Enumerated(EnumType.STRING)
    @ElementCollection(fetch = FetchType.EAGER)
    val roles: Set<Role> = setOf(Role.USER),

    @Enumerated(EnumType.STRING)
    @ElementCollection
    val providers: MutableSet<AuthProvider> = mutableSetOf(),

    @Enumerated(EnumType.STRING)
    var verificationStatus: VerificationStatus = VerificationStatus.NOT_VERIFIED,

    @OneToOne(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    var identityData: UserIdentity? = null,

    val createdAt: LocalDateTime = LocalDateTime.now()

)

enum class VerificationStatus {
    NOT_VERIFIED, // Не верифицирован, лимиты операций низкие
    VERIFICATION_PENDING, // Данные отправлены на проверку (имитацию)
    VERIFIED, // Верифицирован, полный доступ
    REJECTED // В верификации отказано
}

enum class AuthProvider {
    google,
    github,
    facebook
}

enum class Role {
    USER,
    ADMIN
}
