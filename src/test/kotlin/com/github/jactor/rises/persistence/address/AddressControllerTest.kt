package com.github.jactor.rises.persistence.address

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.UsernameContext
import com.github.jactor.rises.persistence.test.config.PermitAllTestSecurityConfig
import com.github.jactor.rises.persistence.test.initAddress
import com.github.jactor.rises.shared.api.AddressDto
import com.github.jactor.rises.shared.api.PersistentDto
import com.ninjasquad.springmockk.MockkBean
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.slot
import kotlinx.coroutines.reactor.mono
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest
import org.springframework.context.annotation.Import
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.reactive.server.expectBody
import java.util.UUID

@WebFluxTest(AddressController::class)
@Import(PermitAllTestSecurityConfig::class)
internal class AddressControllerTest @Autowired constructor(
    private val webTestClient: WebTestClient,
    @MockkBean private val addressServiceMockk: AddressService,
) {
    @Test
    fun `should create an address`() {
        val addressId = UUID.randomUUID()
        val address = initAddress(
            persistent = Persistent(id = addressId),
            addressLine1 = "First street",
            city = "Oslo",
            zipCode = "0123",
        )

        coEvery { addressServiceMockk.create(any()) } returns address

        val createdAddress = webTestClient.post()
            .uri("/address")
            .bodyValue(address.toAddressDto())
            .exchange()
            .expectStatus()
            .isCreated
            .expectBody<AddressDto>()
            .returnResult()
            .responseBody

        assertThat(createdAddress?.persistentDto?.id).isEqualTo(addressId)
        coVerify { addressServiceMockk.create(any()) }
    }

    @Test
    fun `should update an address using the path id`() {
        val addressId = UUID.randomUUID()
        val address = initAddress(
            persistent = Persistent(id = addressId),
            addressLine1 = "Updated street",
            city = "Bergen",
            zipCode = "5000",
        )
        coEvery { addressServiceMockk.update(addressId, any()) } returns address

        val updatedAddress = webTestClient.put()
            .uri("/address/$addressId")
            .bodyValue(
                AddressDto(
                    persistentDto = PersistentDto(createdBy = "creator", modifiedBy = "modifier"),
                    addressLine1 = "Updated street",
                    city = "Bergen",
                    zipCode = "5000",
                ),
            )
            .exchange()
            .expectStatus()
            .isAccepted
            .expectBody(AddressDto::class.java)
            .returnResult()
            .responseBody

        assertThat(updatedAddress?.persistentDto?.id).isEqualTo(addressId)
        coVerify { addressServiceMockk.update(addressId, any()) }
    }

    @Test
    fun `should return not found when updating an unknown address`() {
        val addressId = UUID.randomUUID()
        coEvery { addressServiceMockk.update(addressId, any()) } returns null

        webTestClient.put()
            .uri("/address/$addressId")
            .bodyValue(
                AddressDto(
                    persistentDto = PersistentDto(createdBy = "creator", modifiedBy = "modifier"),
                    addressLine1 = "Updated street",
                    city = "Bergen",
                    zipCode = "5000",
                ),
            )
            .exchange()
            .expectStatus()
            .isNotFound
    }

    @Test
    fun `should use authenticated username when creating an address without persistence usernames`() {
        val addressId = UUID.randomUUID()
        val capturedAddress = slot<Address>()
        val address = initAddress(persistent = Persistent(id = addressId))
        coEvery { addressServiceMockk.create(capture(capturedAddress)) } returns address

        mono {
            AddressController(addressServiceMockk).post(
                AddressDto(
                    addressLine1 = "First street",
                    city = "Oslo",
                    zipCode = "0123",
                ),
            )
        }.contextWrite { context -> UsernameContext.withUsername(context, "jwt-user") }.block()

        assertThat(capturedAddress.captured.persistent.createdBy).isEqualTo("jwt-user")
        assertThat(capturedAddress.captured.persistent.modifiedBy).isEqualTo("jwt-user")
    }

    @Test
    fun `should get an address by id`() {
        val addressId = UUID.randomUUID()
        val address = initAddress(persistent = Persistent(id = addressId))
        coEvery { addressServiceMockk.find(addressId) } returns address

        val foundAddress = webTestClient.get()
            .uri("/address/$addressId")
            .exchange()
            .expectStatus()
            .isOk
            .expectBody<AddressDto>()
            .returnResult()
            .responseBody

        assertThat(foundAddress?.persistentDto?.id).isEqualTo(addressId)
    }

    @Test
    fun `should return not found when address id does not exist`() {
        val addressId = UUID.randomUUID()
        coEvery { addressServiceMockk.find(addressId) } returns null

        webTestClient.get()
            .uri("/address/$addressId")
            .exchange()
            .expectStatus()
            .isNotFound
    }

    @Test
    fun `should find addresses by postcode`() {
        val postcode = "0123"
        val addresses = listOf(initAddress(zipCode = postcode), initAddress(zipCode = postcode))
        coEvery { addressServiceMockk.findByPostcode(postcode) } returns addresses

        val foundAddresses = webTestClient.get()
            .uri("/address/postcode/$postcode")
            .exchange()
            .expectStatus()
            .isOk
            .expectBody<Array<AddressDto>>()
            .returnResult()
            .responseBody

        assertThat(foundAddresses?.size).isEqualTo(2)
    }

    @Test
    fun `should return an empty list when postcode has no matching addresses`() {
        coEvery { addressServiceMockk.findByPostcode("no-match") } returns emptyList()

        val foundAddresses = webTestClient.get()
            .uri("/address/postcode/no-match")
            .exchange()
            .expectStatus()
            .isOk
            .expectBody<Array<AddressDto>>()
            .returnResult()
            .responseBody

        assertThat(foundAddresses).isNotNull().isEmpty()
    }

    @Test
    fun `should return number of addresses deleted by cleanup`() {
        coEvery { addressServiceMockk.cleanUnused() } returns 4

        val deletedCount = webTestClient.post()
            .uri("/address/clean")
            .exchange()
            .expectStatus()
            .isOk
            .expectBody<Int>()
            .returnResult()
            .responseBody

        assertThat(deletedCount).isEqualTo(4)
        coVerify { addressServiceMockk.cleanUnused() }
    }
}
