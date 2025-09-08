package com.example.gatewayservice.service.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient

@Configuration
class WebClientConfig(
    @param:Value("\${backend.url}")
    private val backendUrl: String
) {

    @Bean
    fun authServiceClient(): WebClient {
        return WebClient.builder().baseUrl(backendUrl).build()
    }

}