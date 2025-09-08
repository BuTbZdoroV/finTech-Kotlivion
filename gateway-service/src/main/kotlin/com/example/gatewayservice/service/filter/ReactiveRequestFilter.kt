package com.example.gatewayservice.service.filter

import com.example.gatewayservice.model.dto.response.Role
import com.example.gatewayservice.model.dto.response.UserInfo
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.cloud.gateway.filter.GatewayFilterChain
import org.springframework.cloud.gateway.filter.GlobalFilter
import org.springframework.http.HttpStatus
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono

class ReactiveRequestFilter(
    private val logger: Logger = LoggerFactory.getLogger(ReactiveRequestFilter::class.java),
    private val userServiceClient: WebClient,
) : GlobalFilter {

    override fun filter(
        exchange: ServerWebExchange,
        chain: GatewayFilterChain
    ): Mono<Void> {

        val path = exchange.request.path.toString()

        logger.info("Request path: $path")
        if (isPublicEndpoint(path)) {
            logger.info("Public endpoint accepted: $path")
            return chain.filter(exchange)
        }

        val token = exchange.request.headers["Authorization"]?.firstOrNull()

        if (token.isNullOrEmpty() || !token.startsWith("Bearer ")) {
            logger.warn("Authorization header missing or invalid token: {}", path)
            return respondWithError(exchange, HttpStatus.UNAUTHORIZED, "Missing or invalid token")
        }

        return userServiceClient.post()
            .uri("/api/user/jwt/validate")
            .header("Authorization", token)
            .retrieve()
            .bodyToMono(UserInfo::class.java)
            .flatMap { processUserInfo(exchange, chain, it) }
            .onErrorResume { ex -> handleError(exchange, ex) }


    }

    private fun processUserInfo(
        exchange: ServerWebExchange,
        chain: GatewayFilterChain,
        userInfo: UserInfo
    ): Mono<Void> {
        if (isAdminEndpoint(exchange.request.path.toString()) && !hasAdminRole(userInfo.roles)) {
            return respondWithError(exchange, HttpStatus.FORBIDDEN, "Admin role required")
        }

        return chain.filter(exchange.mutate().request { builder ->
            builder
                .header("X-User-Id", userInfo.id.toString())
                .header("X-User-Email", userInfo.email)
                .header("X-User-Roles", userInfo.roles.toString())
        }.build())
    }

    private fun isPublicEndpoint(path: String): Boolean {
        return path.startsWith("/api/auth/")
    }

    private fun isAdminEndpoint(path: String): Boolean {
        return path.contains("/admin/")
    }

    private fun hasAdminRole(roles: Set<Role>?): Boolean {
        return !roles.isNullOrEmpty() && roles.contains(Role.ADMIN)
    }

    private fun respondWithError(
        exchange: ServerWebExchange,
        status: HttpStatus,
        message: String
    ): Mono<Void> {
        logger.warn("{}: {}", status.name, message)
        exchange.response.statusCode = status
        return exchange.response.setComplete()
    }

    private fun handleError(exchange: ServerWebExchange, ex: Throwable): Mono<Void> {
        logger.error("Token validation failed: {}", ex.message)
        logger.debug("Full error: ", ex) // Детальный лог для разработки

        logger.error(
            "Failed request: {} {}",
            exchange.request.method,
            exchange.request.path
        )

        return respondWithError(exchange, HttpStatus.UNAUTHORIZED, "Token validation failed")
    }
}