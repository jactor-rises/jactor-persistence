package com.github.jactor.rises.persistence.address

import assertk.assertAll
import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isIn
import assertk.assertions.isNotNull
import com.github.jactor.rises.persistence.UsernameContext
import com.github.jactor.rises.persistence.person.PersonRepository
import com.github.jactor.rises.persistence.test.AbstractSpringBootNoDirtyContextTest
import com.github.jactor.rises.persistence.test.initAddress
import com.github.jactor.rises.persistence.test.initPersonDao
import kotlinx.coroutines.reactor.mono
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

internal class AddressRepositoryTest @Autowired constructor(
    private val addressRepository: AddressRepository,
    private val personRepository: PersonRepository,
) : AbstractSpringBootNoDirtyContextTest() {
    @Test
    suspend fun `should fetch address entities by zip code`() {
        addressRepository.save(
            initAddress(
                addressLine1 = "somewhere out there",
                city = "Rud",
                zipCode = "1234",
            ).toAddressDao(),
        )

        addressRepository.save(
            initAddress(
                addressLine1 = "somewhere in there",
                city = "Rud",
                zipCode = "1234",
            ).toAddressDao(),
        )

        addressRepository.save(
            initAddress(
                addressLine1 = "on the road",
                city = "Out There",
                zipCode = "1001",
            ).toAddressDao(),
        )

        val addresses = addressRepository.findByZipCode(zipCode = "1234")

        assertAll {
            assertThat(addresses).hasSize(2)
            addresses.forEach { (val addressLine1, val city) ->
                assertThat(addressLine1).isIn("somewhere out there", "somewhere in there")
                assertThat(city).isEqualTo("Rud")
            }
        }
    }

    @Test
    suspend fun `should write then read an address dao by id`() {
        val addressToPersist = initAddress(
            addressLine1 = "somewhere out there",
            addressLine2 = "where the streets have no name",
            addressLine3 = "in the middle of it",
            city = "Rud",
            country = "NO",
            zipCode = "1234",
        ).toAddressDao()

        addressRepository.save(addressToPersist)

        val possibleAddressById = addressRepository.findById(addressToPersist.id!!)

        assertThat(possibleAddressById).isNotNull().given {
            (
                val addressLine1, val addressLine2,
                val addressLine3, val city, val country, val zipCode,
            ): AddressDao,
            ->

            assertAll {
                assertThat(addressLine1).isEqualTo("somewhere out there")
                assertThat(addressLine2).isEqualTo("where the streets have no name")
                assertThat(addressLine3).isEqualTo("in the middle of it")
                assertThat(zipCode).isEqualTo("1234")
                assertThat(country).isEqualTo("NO")
                assertThat(city).isEqualTo("Rud")
            }
        }
    }

    @Test
    suspend fun `should write then update and read an address dao`() {
        val addressToPersist = initAddress(
            addressLine1 = "somewhere out there",
            addressLine2 = "where the streets have no name",
            addressLine3 = "in the middle of it",
            city = "Rud",
            country = "NO",
            zipCode = "1234",
        ).toAddressDao()

        addressRepository.save(addressToPersist)

        val addressSaved = addressRepository.findById(id = addressToPersist.id!!) ?: addressNotFound()

        addressSaved.addressLine1 = "the truth is out there"
        addressSaved.addressLine2 = "among the stars"
        addressSaved.addressLine3 = "there will be life"
        addressSaved.zipCode = "666"
        addressSaved.city = "Cloud city"
        addressSaved.country = "XX"

        addressRepository.save(addressSaved)

        val possibleAddressById = addressRepository.findById(addressToPersist.id!!) ?: addressNotFound()

        assertThat(possibleAddressById).given {
            (
                val addressLine1, val addressLine2, val addressLine3,
                val city, val country, val zipCode,
            ): AddressDao,
            ->

            assertAll {
                assertThat(addressLine1).isEqualTo("the truth is out there")
                assertThat(addressLine2).isEqualTo("among the stars")
                assertThat(addressLine3).isEqualTo("there will be life")
                assertThat(zipCode).isEqualTo("666")
                assertThat(country).isEqualTo("XX")
                assertThat(city).isEqualTo("Cloud city")
            }
        }
    }

    @Test
    suspend fun `should delete addresses not referenced by any person`() {
        val unusedAddress = addressRepository.save(
            initAddress(addressLine1 = "unused").toAddressDao(),
        )

        val usedAddress = addressRepository.save(
            initAddress(addressLine1 = "used").toAddressDao(),
        )

        personRepository.save(initPersonDao(addressId = usedAddress.id))

        val deletedCount = withUsernameContext(username = "jactor") { addressRepository.deleteUnused() }

        assertThat(deletedCount).isEqualTo(1)
        assertThat(addressRepository.findById(unusedAddress.id!!)).isEqualTo(null)
        assertThat(addressRepository.findById(usedAddress.id!!)).isNotNull()
    }

    private fun addressNotFound(): Nothing = throw AssertionError("address not found")
    private fun withUsernameContext(username: String, block: suspend () -> Int): Int = mono { block() }
        .contextWrite { context -> UsernameContext.withUsername(context, username) }.block()!!
}
