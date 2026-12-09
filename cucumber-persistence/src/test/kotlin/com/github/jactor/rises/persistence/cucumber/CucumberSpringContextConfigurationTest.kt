package com.github.jactor.rises.persistence.cucumber

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.github.jactor.rises.shared.security.AuthenticationService
import com.github.jactor.rises.shared.security.SecurityConfig
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig

@SpringJUnitConfig(CucumberSpringContextConfiguration::class)
class CucumberSpringContextConfigurationTest @Autowired constructor(
    private val authenticationService: AuthenticationService,
    private val securityConfig: SecurityConfig,
) {

    @Test
    fun `creates a token from the Spring context that the decoder accepts`() {
        val jwtToken = runBlocking {
            authenticationService.authenticate(username = "jactor", password = JACTOR_PASSWORD)
        }

        val decodedJwt = securityConfig.jwtDecoder.decode(requireNotNull(jwtToken).tokenValue).block()

        assertThat(decodedJwt?.subject).isEqualTo("jactor")
    }

    private companion object {
        private const val JACTOR_PASSWORD = "cucumber-context-test-password"
        private const val JWT_SECRET = "0123456789abcdef0123456789abcdef"
        private val JACTOR_PASSWORD_HASH = requireNotNull(BCryptPasswordEncoder().encode(JACTOR_PASSWORD))

        @JvmStatic
        @DynamicPropertySource
        fun registerAuthenticationProperties(registry: DynamicPropertyRegistry) {
            registry.add("app.security.jwt-secret") { JWT_SECRET }
            registry.add("app.security.jactor-password-hash") { JACTOR_PASSWORD_HASH }
        }
    }
}
