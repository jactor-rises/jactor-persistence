package com.github.jactor.rises.persistence.cucumber

import com.github.jactor.rises.shared.UuidV7
import com.github.jactor.rises.shared.security.JwtToken
import com.github.jactor.rises.shared.serialization.JsonMapper
import com.github.jactor.rises.shared.whenNotNull
import com.github.jactor.rises.shared.whenTrue
import io.cucumber.spring.ScenarioScope
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component
import org.springframework.test.web.reactive.server.WebTestClient

@Component
@ScenarioScope
class ScenarioContext {
    var jwtToken: JwtToken? = null
    private var capturedResponseEntity: ResponseEntity<String>? = null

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
                ?.let { tokenValue -> jwtToken = JwtToken(id = UuidV7.generate(), tokenValue = tokenValue) }
        }
    }
}

inline fun <reified T> ScenarioContext.mapResponse(): T {
    val json = this.responseJson ?: assertionError("No json response in ScenarioContext")
    return JsonMapper.objectMapper.readValue(json, T::class.java)
}

@Component
@ScenarioScope
class ScenarioRestClient @Autowired constructor(private val scenarioContext: ScenarioContext) {
    var baseUrl: String? = null
    var endpoint: String? = null

    fun performDelete() {
        val requestJwtToken = scenarioContext.jwtToken
        scenarioContext.clearResponse()

        val uriSpec = bindWebTestClientToServer()
            .delete()
            .uri { builder ->
                builder.path(endpoint ?: assertionError("endpoint er ikke satt!"))
                builder.build()
            }

        requestJwtToken?.let { token ->
            uriSpec.headers { it.set(HttpHeaders.AUTHORIZATION, token.createBearerToken()) }
        }

        scenarioContext.captureResponse(uriSpec.exchange())
    }

    fun performGet(parameter: Pair<String, String>? = null) {
        val requestJwtToken = scenarioContext.jwtToken
        scenarioContext.clearResponse()

        val uriSpec = bindWebTestClientToServer()
            .get()
            .uri { builder ->
                builder.path(endpoint ?: assertionError("endpoint er ikke satt!"))
                parameter?.let { (val name = first, val value = second) -> builder.queryParam(name, value) }
                builder.build()
            }

        requestJwtToken?.let { token ->
            uriSpec.headers { it.set(HttpHeaders.AUTHORIZATION, token.createBearerToken()) }
        }

        scenarioContext.captureResponse(uriSpec.exchange())
    }

    fun performPost(body: String?) {
        val requestBody = body ?: assertionError("ingen body request til post!")
        val requestJwtToken = scenarioContext.jwtToken
        scenarioContext.clearResponse()

        val uriSpec = endpoint.whenNotNull { uri -> bindWebTestClientToServer(requestBody).post().uri(uri) }
            ?: bindWebTestClientToServer(requestBody).post()

        requestJwtToken?.let { token ->
            uriSpec.headers { it.set(HttpHeaders.AUTHORIZATION, token.createBearerToken()) }
        }

        scenarioContext.captureResponse(
            uriSpec.contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .exchange()
        )
    }

    fun performPut(body: String? = null) {
        val requestJwtToken = scenarioContext.jwtToken
        scenarioContext.clearResponse()

        val uriSpec = bindWebTestClientToServer(requestBody = body)
            .put()
            .uri { builder ->
                builder.path(endpoint ?: assertionError("endpoint er ikke satt!"))
                builder.build()
            }

        requestJwtToken?.let { token ->
            uriSpec.headers { it.set(HttpHeaders.AUTHORIZATION, token.createBearerToken()) }
        }

        val responseSpec = body?.let { requestBody ->
            uriSpec.contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .exchange()
        } ?: uriSpec.exchange()

        scenarioContext.captureResponse(responseSpec)
    }

    private fun bindWebTestClientToServer(requestBody: String? = null) = WebTestClient
        .bindToServer()
        .baseUrl(baseUrl ?: assertionError("baseUrl er ikke satt!"))
        .filter { request, next ->
            val requestHeaders: Map<String, List<String>> = request.headers().headerSet().associate { header ->
                val headerValues = if (header.key.equals(HttpHeaders.AUTHORIZATION, ignoreCase = true) ||
                    header.key.equals(HttpHeaders.PROXY_AUTHORIZATION, ignoreCase = true) ||
                    header.key.equals(HttpHeaders.COOKIE, ignoreCase = true)
                ) {
                    listOf("[REDACTED]")
                } else {
                    header.value
                }

                header.key to headerValues
            }

            println("> request uri=${request.url()}")
            println("> request headers=$requestHeaders")
            println("> request body=${requestBody ?: "<none>"}")

            next.exchange(request)
        }
        .build()
}
