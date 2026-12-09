package com.github.jactor.rises.persistence.address

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.test.initAddress
import com.github.jactor.rises.persistence.test.initAddressDao
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import org.junit.jupiter.api.Test
import java.time.LocalDateTime
import java.util.UUID

internal class AddressServiceTest {
    private val addressRepositoryMockk = mockk<AddressRepository>()
    private val addressService = AddressServiceBean(addressRepositoryMockk)

    @Test
    suspend fun `should create an address`() {
        val savedAddressDao = slot<AddressDao>()
        val addressId = UUID.randomUUID()
        coEvery { addressRepositoryMockk.save(capture(savedAddressDao)) } answers {
            savedAddressDao.captured.apply { id = addressId }
        }

        val createdAddress = addressService.create(
            initAddress(
                addressLine1 = "First street",
                city = "Oslo",
                zipCode = "0123",
            ),
        )

        assertThat(createdAddress.id).isEqualTo(addressId)
        assertThat(savedAddressDao.captured.addressLine1).isEqualTo("First street")
        coVerify { addressRepositoryMockk.save(any()) }
    }

    @Test
    suspend fun `should update the address content while preserving creation metadata`() {
        val addressId = UUID.randomUUID()
        val createdAt = LocalDateTime.of(2024, 1, 2, 3, 4)
        val existingAddressDao = initAddressDao(
            id = addressId,
            createdBy = "original creator",
            timeOfCreation = createdAt,
        )
        val savedAddressDao = slot<AddressDao>()
        coEvery { addressRepositoryMockk.findById(addressId) } returns existingAddressDao
        coEvery { addressRepositoryMockk.save(capture(savedAddressDao)) } answers { savedAddressDao.captured }

        val updatedAddress = addressService.update(
            addressId,
            initAddress(
                persistent = Persistent(id = UUID.randomUUID()),
                addressLine1 = "Updated street",
                city = "Bergen",
                zipCode = "5000",
            ),
        )

        assertThat(updatedAddress?.id).isEqualTo(addressId)
        assertThat(savedAddressDao.captured.id).isEqualTo(addressId)
        assertThat(savedAddressDao.captured.createdBy).isEqualTo("original creator")
        assertThat(savedAddressDao.captured.timeOfCreation).isEqualTo(createdAt)
        assertThat(savedAddressDao.captured.addressLine1).isEqualTo("Updated street")
        assertThat(savedAddressDao.captured.city).isEqualTo("Bergen")
    }

    @Test
    suspend fun `should not save when updating an unknown address`() {
        val addressId = UUID.randomUUID()
        coEvery { addressRepositoryMockk.findById(addressId) } returns null

        val updatedAddress = addressService.update(
            addressId,
            initAddress(addressLine1 = "Updated street"),
        )

        assertThat(updatedAddress).isNull()
        coVerify(exactly = 0) { addressRepositoryMockk.save(any()) }
    }

    @Test
    suspend fun `should find an address by id`() {
        val addressId = UUID.randomUUID()
        val addressDao = initAddressDao(id = addressId)
        coEvery { addressRepositoryMockk.findById(addressId) } returns addressDao

        val foundAddress = addressService.find(addressId)

        assertThat(foundAddress?.id).isEqualTo(addressId)
    }

    @Test
    suspend fun `should find addresses by postcode`() {
        val postcode = "1234"
        val addresses = listOf(initAddressDao(zipCode = postcode), initAddressDao(zipCode = postcode))
        coEvery { addressRepositoryMockk.findByZipCode(postcode) } returns addresses

        val foundAddresses = addressService.findByPostcode(postcode)

        assertThat(foundAddresses.size).isEqualTo(2)
    }

    @Test
    suspend fun `should clean unreferenced addresses`() {
        coEvery { addressRepositoryMockk.deleteUnused() } returns 3

        val deletedCount = addressService.cleanUnused()

        assertThat(deletedCount).isEqualTo(3)
        coVerify { addressRepositoryMockk.deleteUnused() }
    }
}
