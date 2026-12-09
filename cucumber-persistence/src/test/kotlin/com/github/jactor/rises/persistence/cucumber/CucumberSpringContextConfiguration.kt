package com.github.jactor.rises.persistence.cucumber

import com.github.jactor.rises.shared.security.AuthenticationService
import com.github.jactor.rises.shared.security.AuthenticationServiceBean
import com.github.jactor.rises.shared.security.SecurityConfig
import io.cucumber.spring.CucumberContextConfiguration
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.test.context.TestPropertySource

@CucumberContextConfiguration
@TestPropertySource(
    properties = [
        $$"app.security.jwt-secret=${JWT_SECRET}",
        $$"app.security.jactor-password-hash=${JACTOR_PASSWORD_HASH}",
    ],
)
class CucumberSpringContextConfiguration(
    @Value($$"${app.security.jactor-password-hash}") private val jactorPasswordHash: String,
    @Value($$"${app.security.jwt-secret}") private val jwtSecret: String,
) {
    @Bean
    fun securityConfig(): SecurityConfig = SecurityConfig(jwtSecret = jwtSecret)

    @Bean
    fun authorizationService(securityConfig: SecurityConfig): AuthenticationService = AuthenticationServiceBean(
        jactorPasswordHash = jactorPasswordHash,
        passwordEncoder = securityConfig.passwordEncoder,
        jwtEncoder = securityConfig.jwtEncoder,
    )
}
