package com.github.jactor.rises.persistence.cucumber

import com.github.jactor.rises.shared.security.AuthenticationService
import com.github.jactor.rises.shared.whenNotNull
import com.willowtreeapps.opentest4k.AssertionFailedError
import io.cucumber.java.no.Gitt
import io.cucumber.java.no.Når
import io.cucumber.java.no.Så
import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient

class RestClientStepDefs @Autowired constructor(
    private val authenticationService: AuthenticationService,
    private val scenarioContext: ScenarioContext,
) {
    private var baseUrl: String? = null
    private var endpoint: String? = null

    @Gitt("base url {string}")
    fun `gitt base url`(baseUrl: String) {
        this.baseUrl = baseUrl
    }

    @Gitt("at et autentiseringstoken blir generert")
    fun `gitt at et autentiseringstoken blir generert`() {
        val jactorPassword = requireNotNull(System.getenv("JACTOR_PASSWORD")) {
            "JACTOR_PASSWORD must be set to create an authorization token for Cucumber tests"
        }

        scenarioContext.jwtToken = runBlocking {
            authenticationService.authenticate(username = "jactor", password = jactorPassword)
        } ?: assertionError("Could not create an authorization token for Cucumber tests")
    }

    @Gitt("endpoint {string}")
    fun endpoint(endpoint: String?) {
        this.endpoint = endpoint
    }

    @Når("man utfører en http get")
    fun `når man utfører en http get`() {
        performGet()
    }

    @Når("man utfører en http put")
    fun `når man utfører en http put`() {
        performPut()
    }

    @Når("man utfører en http get med parameter {string} = {string}")
    fun `når man utfører en http get med parameter {string} = {string}`(name: String, value: String) {
        performGet(parameter = name to value)
    }

    @Når("en post gjøres for body:")
    fun `en post gjøres for body`(json: String?) {
        performPost(body = json)
    }

    @Så("skal statuskode være {int}")
    fun `skal statuskode være`(kode: Int?) {
        assertThat(scenarioContext.statusCode).isEqualTo(kode)
    }

    @Så("skal statuskode være enten {int} eller {int}")
    fun `skal statuskode være enten-eller`(enKode: Int?, enAnnenKode: Int?) {
        assertThat(scenarioContext.statusCode).isIn(enKode, enAnnenKode)
    }

    @Så("responsen skal inneholde {string}")
    fun `skal responsen inneholde`(responseJson: String?) {
        assertThat(scenarioContext.responseJson).isNotNull().contains(responseJson)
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

    private fun performGet(parameter: Pair<String, String>? = null) {
        val requestJwtToken = scenarioContext.jwtToken
        scenarioContext.clearResponse()

        val uriSpec = bindWebTestClientToServer()
            .get()
            .uri { builder ->
                builder.path(endpoint ?: assertionError("endpoint er ikke satt!"))
                parameter?.let { builder.queryParam(it.first, it.second) }
                builder.build()
            }

        requestJwtToken?.let { token ->
            uriSpec.headers { it.set(HttpHeaders.AUTHORIZATION, token.createBearerToken()) }
        }

        scenarioContext.captureResponse(uriSpec.exchange())
    }

    private fun performPut() {
        val requestJwtToken = scenarioContext.jwtToken
        scenarioContext.clearResponse()

        val uriSpec = bindWebTestClientToServer()
            .put()
            .uri { builder ->
                builder.path(endpoint ?: assertionError("endpoint er ikke satt!"))
                builder.build()
            }

        requestJwtToken?.let { token ->
            uriSpec.headers { it.set(HttpHeaders.AUTHORIZATION, token.createBearerToken()) }
        }

        scenarioContext.captureResponse(uriSpec.exchange())
    }

    private fun performPost(body: String?) {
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
}

private fun assertionError(message: String): Nothing = throw AssertionFailedError(message)
