package com.example.userservice.model.entity.authinfo

class GoogleAuthUserInfo(
    attributes: Map<String, Any>,
    override val id: String = attributes["sub"].toString(),
    override val username: String = attributes["username"].toString(),
    override val email: String = attributes["email"].toString(),
    override val imageUrl: String = attributes["image"].toString(),
) : OAuthUserInfo {}