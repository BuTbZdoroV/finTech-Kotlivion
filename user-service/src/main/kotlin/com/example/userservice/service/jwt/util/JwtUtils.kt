package com.example.userservice.service.jwt.util

import com.example.userservice.model.entity.authinfo.UserPrincipal
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.util.*
import javax.crypto.SecretKey

@Component
class JwtUtils(
    @param:Value("\${jwt.secret-key}")
    val secretKeyString: String,
    @param:Value("\${jwt.expiration}")
    val expirationTime: Long
) {

    val logger: Logger = LoggerFactory.getLogger(JwtUtils::class.java)
    val secretKey: SecretKey = Keys.hmacShaKeyFor(secretKeyString.toByteArray(StandardCharsets.UTF_8))

    fun generateToken(
        userPrincipal: UserPrincipal,
        expirationTime: Long = this.expirationTime
    ): String {

        val claims = mutableMapOf<String, Any>()

        claims["roles"] = userPrincipal.authorities.map { it.authority }
        claims["authProviders"] = userPrincipal.authProviders

        return Jwts.builder()
            .setClaims(claims)
            .setSubject(userPrincipal.id.toString())
            .setIssuedAt(Date())
            .setExpiration(Date(System.currentTimeMillis() + expirationTime))
            .signWith(secretKey)
            .compact()
    }

    fun isTokenValid(token: String): Boolean {
        try {
            Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
            return true
        } catch (e: Exception) {
            logger.error(e.message)
            return false
        }
    }


    fun extractUserId(token: String): String {
        val claims = Jwts.parserBuilder()
            .setSigningKey(secretKey)
            .build()
            .parseClaimsJws(token)
            .getBody()

        return claims.subject
    }

}