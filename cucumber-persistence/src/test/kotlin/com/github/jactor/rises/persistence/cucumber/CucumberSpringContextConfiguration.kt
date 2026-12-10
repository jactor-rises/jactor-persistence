package com.github.jactor.rises.persistence.cucumber

import com.github.jactor.rises.shared.security.AuthenticationService
import com.github.jactor.rises.shared.security.AuthenticationServiceBean
import com.github.jactor.rises.shared.security.JwtToken
import com.github.jactor.rises.shared.security.SecurityConfig
import com.github.jactor.rises.shared.serialization.JsonMapper
import com.github.jactor.rises.shared.whenTrue
import io.cucumber.spring.CucumberContextConfiguration
import io.cucumber.spring.ScenarioScope
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.reactive.server.WebTestClient
import java.util.UUID

@ContextConfiguration(classes = [CucumberSpringConfiguration::class])
@CucumberContextConfiguration
@TestPropertySource(
    properties = [
        $$"app.security.jactor-password-hash=${JACTOR_PASSWORD_HASH}",
        $$"app.security.jwt-secret=${JWT_SECRET}",
    ],
)
class CucumberSpringContextConfiguration

@Configuration
@Import(ScenarioContext::class, ScenarioRestClient::class)
class CucumberSpringConfiguration(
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

@Component
@ScenarioScope
class ScenarioContext {
    var jwtToken: JwtToken? = null
    private var capturedResponseEntity: ResponseEntity<String>? = null

    val responseEntity: ResponseEntity<String>?
        get() = capturedResponseEntity

    val responseJson: String?
        get() = capturedResponseEntity?.body

    val statusCode: Int?
        get() = capturedResponseEntity?.statusCode?.value()

    internal fun clearResponse() {
        capturedResponseEntity = null
    }

    internal fun captureResponse(responseSpec: WebTestClient.ResponseSpec) {
        val result = responseSpec.expectBody().returnResult()
        val responseBody = result.responseBody?.decodeToString()
        capturedResponseEntity = ResponseEntity(responseBody, result.responseHeaders, result.status)

        println("> status=${result.status}")
        println("> headers=${result.responseHeaders}")
        println("> body=${responseBody?.let { "length: ${it.count()} characters" }}")

        result.responseHeaders.containsHeader("Authorization").whenTrue {
            result.responseHeaders["Authorization"]
                ?.firstOrNull()
                ?.removePrefix("Bearer ")
                ?.let { tokenValue -> jwtToken = JwtToken(id = UUID.randomUUID(), tokenValue = tokenValue) }
        }
    }
}

inline fun <reified T> ScenarioContext.mapResponse(): T {
    val json = this.responseJson ?: assertionError("No json response in ScenarioContext")
    return JsonMapper.objectMapper.readValue(json, T::class.java)
}
