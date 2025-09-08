package com.example.userservice.service.security

import com.example.userservice.model.entity.User
import com.example.userservice.model.entity.authinfo.UserPrincipal
import com.example.userservice.service.jwt.util.JwtUtils
import com.example.userservice.service.oauth.GoogleOAuthUserService
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Configuration
@EnableWebSecurity
class WebSecurityConfig(
    val jwtUtils: JwtUtils,
    val googleOAuthUserService: GoogleOAuthUserService,
    @param:Value("\${frontend.url}")
    val frontendUrl: String
) {


    @Bean
    fun configure(http: HttpSecurity): SecurityFilterChain {
        return http
            .csrf { configurer -> configurer.disable() }
            .cors { cors -> cors.disable() }
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers("/login").permitAll()
                    .anyRequest().permitAll()
            }
            .formLogin { form ->
                form
                    .loginProcessingUrl("/api/v1/users/auth/login")
                    .successHandler { request, response, authentication ->
                        val oauthToken = authentication.principal as OAuth2AuthenticationToken
                        val userPrincipal = oauthToken.principal as UserPrincipal
                        val jwt = jwtUtils.generateToken(userPrincipal)

                        response.setHeader("Authorization", "Bearer $jwt")
                        response.sendRedirect(frontendUrl)
                    }
            }
            .oauth2Login { oauth2 ->
                oauth2
                    .userInfoEndpoint { userInfo -> userInfo.userService(googleOAuthUserService) }
                    .successHandler { request, response, authentication ->
                        val oauthToken: OAuth2AuthenticationToken =
                            authentication.principal as OAuth2AuthenticationToken
                        val userPrincipal = oauthToken.principal as UserPrincipal

                        val jwt = jwtUtils.generateToken(userPrincipal)
                        response.setHeader("Authorization", "Bearer $jwt")
                        response.sendRedirect(
                            frontendUrl + "oauth-callback#token=" +
                                    URLEncoder.encode(
                                        jwt, StandardCharsets.UTF_8
                                    )
                        )
                    }
            }
            .logout { logout -> logout
                    .logoutUrl("/api/v1/users/auth/logout")
                    .logoutSuccessUrl("/")
                    .addLogoutHandler(SecurityContextLogoutHandler())
                    .invalidateHttpSession(true)
                    .deleteCookies("JSESSIONID")
                    .permitAll()
            }
            .build()

    }

}