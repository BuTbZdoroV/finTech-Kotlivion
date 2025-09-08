package com.example.userservice.model.entity.authinfo

object OAuthUserInfoFactory {
    fun create(registrationId: String, attributes: Map<String, Any>): OAuthUserInfo {

        return when {
            registrationId.equals("google", ignoreCase = true) -> GoogleAuthUserInfo(attributes)
            else -> throw IllegalArgumentException("Unknown registration id $registrationId")

        }

    }
}