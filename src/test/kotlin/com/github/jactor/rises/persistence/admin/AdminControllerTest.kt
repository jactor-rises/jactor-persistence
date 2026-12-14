package com.github.jactor.rises.persistence.admin

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.github.jactor.rises.persistence.test.config.PermitAllTestSecurityConfig
import com.ninjasquad.springmockk.MockkBean
import io.mockk.coEvery
import io.mockk.coVerify
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest
import org.springframework.context.annotation.Import
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.reactive.server.expectBody

@WebFluxTest(AdminController::class)
@Import(PermitAllTestSecurityConfig::class)
internal class AdminControllerTest @Autowired constructor(
    private val webTestClient: WebTestClient,
    @MockkBean private val adminServiceMockk: AdminService,
) {
    @Test
    fun `should move deadbeat user from user to inactive user table`() {
        coEvery { adminServiceMockk.setUserInactive(username = "deadbeat") } returns true

        webTestClient
            .put()
            .uri("/admin/move/deadbeat")
            .exchange()
            .expectStatus()
            .isAccepted()
    }

    @Test
    fun `should not move deadbeat user from user to inactive user table when deadbeat is not a active user`() {
        coEvery { adminServiceMockk.setUserInactive(username = "deadbeat") } returns false

        webTestClient
            .put()
            .uri("/admin/move/deadbeat")
            .exchange()
            .expectStatus()
            .isNoContent()
    }

    @Test
    fun `should return number of addresses deleted by cleanup`() {
        coEvery { adminServiceMockk.cleanUnusedAddresses() } returns 4

        val deletedCount = webTestClient.delete()
            .uri("/admin/address/clean")
            .exchange()
            .expectStatus()
            .isOk
            .expectBody<Int>()
            .returnResult()
            .responseBody

        assertThat(deletedCount).isEqualTo(4)
        coVerify { adminServiceMockk.cleanUnusedAddresses() }
    }
}
