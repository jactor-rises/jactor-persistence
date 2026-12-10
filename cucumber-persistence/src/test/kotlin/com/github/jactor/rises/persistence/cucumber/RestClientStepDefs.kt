package com.github.jactor.rises.persistence.cucumber

import com.github.jactor.rises.shared.security.AuthenticationService
import com.willowtreeapps.opentest4k.AssertionFailedError
import io.cucumber.java.no.Gitt
import io.cucumber.java.no.Når
import io.cucumber.java.no.Så
import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.springframework.beans.factory.annotation.Autowired

class RestClientStepDefs @Autowired constructor(
    private val authenticationService: AuthenticationService,
    private val scenarioContext: ScenarioContext,
    private val scenarioRestClient: ScenarioRestClient,
) {
    @Gitt("base url {string}")
    fun `gitt base url`(baseUrl: String) {
        scenarioRestClient.baseUrl = baseUrl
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
        scenarioRestClient.endpoint = endpoint
    }

    @Når("man utfører en http delete")
    fun `når man utfører en http delete`() {
        scenarioRestClient.performDelete()
    }

    @Når("man utfører en http get")
    fun `når man utfører en http get`() {
        scenarioRestClient.performGet()
    }

    @Når("man utfører en http put")
    fun `når man utfører en http put`() {
        scenarioRestClient.performPut()
    }

    @Når("man utfører en http get med parameter {string} = {string}")
    fun `når man utfører en http get med parameter {string} = {string}`(name: String, value: String) {
        scenarioRestClient.performGet(parameter = name to value)
    }

    @Når("en post gjøres for body:")
    fun `en post gjøres for body`(json: String?) {
        scenarioRestClient.performPost(body = json)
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
}

fun assertionError(message: String): Nothing = throw AssertionFailedError(message)
