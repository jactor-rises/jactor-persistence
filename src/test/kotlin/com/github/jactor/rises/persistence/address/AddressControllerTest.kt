package com.github.jactor.rises.persistence.address

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.UsernameContext
import com.github.jactor.rises.persistence.UuidV7
import com.github.jactor.rises.persistence.test.config.PermitAllTestSecurityConfig
import com.github.jactor.rises.persistence.test.initAddress
import com.github.jactor.rises.shared.api.AddressDto
import com.github.jactor.rises.shared.api.ChangeAddressCommand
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

@WebFluxTest(AddressController::class)
@Import(PermitAllTestSecurityConfig::class)
internal class AddressControllerTest @Autowired constructor(
    private val webTestClient: WebTestClient,
    @MockkBean private val addressServiceMockk: AddressService,
) {
    @Test
    fun `should create an address`() {
        val addressId = UuidV7.generate()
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
    fun `should update an address using the command id`() {
        val addressId = UuidV7.generate()
        val address = initAddress(
            persistent = Persistent(id = addressId),
            addressLine1 = "Updated street",
            city = "Bergen",
            zipCode = "5000",
        )
        val capturedAddress = slot<Address>()
        coEvery { addressServiceMockk.update(addressId, capture(capturedAddress)) } returns address

        val updatedAddress = webTestClient.put()
            .uri("/address")
            .bodyValue(
                ChangeAddressCommand(
                    addressId = addressId,
                    addressLine1 = "Updated street",
                    city = "Bergen",
                    zipCode = "5000",
                ),
            )
            .exchange()
            .expectStatus()
            .isAccepted
            .expectBody<AddressDto>()
            .returnResult()
            .responseBody

        assertThat(updatedAddress?.persistentDto?.id).isEqualTo(addressId)
        assertThat(capturedAddress.captured.addressLine1).isEqualTo("Updated street")
        assertThat(capturedAddress.captured.city).isEqualTo("Bergen")
        assertThat(capturedAddress.captured.zipCode).isEqualTo("5000")
        coVerify { addressServiceMockk.update(addressId, any()) }
    }

    @Test
    fun `should return not found when updating an unknown address`() {
        val addressId = UuidV7.generate()
        coEvery { addressServiceMockk.update(addressId, any()) } returns null

        webTestClient.put()
            .uri("/address")
            .bodyValue(
                ChangeAddressCommand(
                    addressId = addressId,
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
        val addressId = UuidV7.generate()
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
        val addressId = UuidV7.generate()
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
        val addressId = UuidV7.generate()
        coEvery { addressServiceMockk.find(addressId) } returns null

        webTestClient.get()
            .uri("/address/$addressId")
            .exchange()
            .expectStatus()
            .isNotFound
    }

    @Test
    fun `should find addresses by zipCode`() {
        val zipCode = "0123"
        val addresses = listOf(initAddress(zipCode = zipCode), initAddress(zipCode = zipCode))
        coEvery { addressServiceMockk.findByZipCode(zipCode) } returns addresses

        val foundAddresses = webTestClient.get()
            .uri("/address/zipCode/$zipCode")
            .exchange()
            .expectStatus()
            .isOk
            .expectBody<Array<AddressDto>>()
            .returnResult()
            .responseBody

        assertThat(foundAddresses?.size).isEqualTo(2)
    }

    @Test
    fun `should return an empty list when zip code has no matching addresses`() {
        coEvery { addressServiceMockk.findByZipCode("no-match") } returns emptyList()

        val foundAddresses = webTestClient.get()
            .uri("/address/zipCode/no-match")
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

        val deletedCount = webTestClient.delete()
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
