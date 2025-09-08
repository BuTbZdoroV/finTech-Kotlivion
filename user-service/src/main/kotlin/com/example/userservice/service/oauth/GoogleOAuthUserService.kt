package com.example.userservice.service.oauth

import com.example.userservice.model.entity.AuthProvider
import com.example.userservice.model.entity.Role
import com.example.userservice.model.entity.User
import com.example.userservice.model.entity.authinfo.OAuthUserInfo
import com.example.userservice.model.entity.authinfo.OAuthUserInfoFactory
import com.example.userservice.model.entity.authinfo.toUserPrincipal
import com.example.userservice.repository.UserRepository
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.core.OAuth2AuthenticationException
import org.springframework.security.oauth2.core.OAuth2Error
import org.springframework.security.oauth2.core.OAuth2ErrorCodes
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service
import org.springframework.util.StringUtils

@Service
class GoogleOAuthUserService(
    val userRepository: UserRepository,
) : DefaultOAuth2UserService() {

    private val logger: Logger = LoggerFactory.getLogger(GoogleOAuthUserService::class.java)

    override fun loadUser(userRequest: OAuth2UserRequest): OAuth2User {
        try {
            val oAuth2User = super.loadUser(userRequest)
            return processUser(userRequest, oAuth2User)
        } catch (ex: OAuth2AuthenticationException) {
            logger.error("OAuth2 authentication failed: {}", ex.message)
            throw OAuth2AuthenticationException(OAuth2Error(OAuth2ErrorCodes.INVALID_REQUEST), ex)
        } catch (ex: Exception) {
            logger.error("Unexpected error during OAuth2 processing", ex)
            throw OAuth2AuthenticationException(OAuth2Error(OAuth2ErrorCodes.SERVER_ERROR), ex)
        }
    }

    /**
     * Обработка данных пользователя из OAuth2 провайдера
     * - Регистрирует нового пользователя, если email ну существует в базе данных
     * - Обновляет данные существующего пользователя при совпадении провайдера
     * - Блокирует вход при конфликте провайдеров и прочих ошибок
     *
     * @param userRequest запрос OAuth2 с метаданными клиента.
     * @param oAuth2User  данные пользователя от OAuth2 провайдера
     * @return UserPrincipal с данными пользователя для Spring Security
     * @throws OAuth2AuthenticationException при ошибках валидации или прочих конфликтах
     */
    private fun processUser(userRequest: OAuth2UserRequest, oAuth2User: OAuth2User): OAuth2User {

        val userInfo: OAuthUserInfo =
            OAuthUserInfoFactory.create(userRequest.clientRegistration.registrationId, oAuth2User.attributes)

        if (!StringUtils.hasText(userInfo.email)) {
            logger.error("User email is empty")
            throw OAuth2AuthenticationException(
                OAuth2Error(
                    OAuth2ErrorCodes.INVALID_REQUEST,
                    "Email is required",
                    null
                )
            )
        }

        val user = userRepository.findByEmail(userInfo.email)
        val providerId = userRequest.clientRegistration.registrationId
        val provider = AuthProvider.valueOf(providerId)


        val existingUser = user?.let { user ->
            updateExistingUser(user, userInfo, provider)
        } ?: registerUser(userInfo, provider)

        return existingUser.toUserPrincipal(attributes = oAuth2User.attributes)

    }


    private fun updateExistingUser(user: User, userInfo: OAuthUserInfo, provider: AuthProvider): User {
        user.providers.add(provider)
        if (user.username.isBlank()) user.username = userInfo.username
        if (user.email.isBlank()) user.email = user.email
        return userRepository.save(user)
    }

    private fun registerUser(userInfo: OAuthUserInfo, provider: AuthProvider): User {
        return User(
            email = userInfo.email,
            username = provider.name,
            providers = mutableSetOf(provider),
            roles = mutableSetOf(Role.USER),
        ).run { userRepository.save(this) }
    }

}