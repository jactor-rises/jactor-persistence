package com.github.jactor.rises.persistence.address

import assertk.assertAll
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.UuidV7
import com.github.jactor.rises.persistence.test.extensions.withId
import com.github.jactor.rises.persistence.test.initAddress
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

internal class AddressTest {
    @Test
    fun `should have a dao with copy function (no copy of id)`() {
        val address = initAddress(
            addressLine1 = "address line one",
            addressLine2 = "address line two",
            addressLine3 = "address line three",
            city = "oslo",
            country = "NO",
            zipCode = "1234",
        ).withId().toAddressDao()

        val (_, addressLine1, addressLine2, addressLine3, city, country, zipCode) = address.copyWithoutId().also {
            assertThat(it.isNotPersisted, "isNotPersisted").isTrue()
        }.toAddress()

        assertAll {
            assertThat(addressLine1, "addressLine1").isEqualTo(address.addressLine1)
            assertThat(addressLine2, "addressLine2").isEqualTo(address.addressLine2)
            assertThat(addressLine3, "addressLine3").isEqualTo(address.addressLine3)
            assertThat(city, "city").isEqualTo(address.city)
            assertThat(country, "country").isEqualTo(address.country)
            assertThat(zipCode, "zipCode").isEqualTo(address.zipCode)
        }
    }

    @Test
    fun `should give values to PersistentDto`() {
        val persistent = Persistent(
            createdBy = "jactor",
            id = UuidV7.generate(),
            modifiedBy = "tip",
            timeOfCreation = LocalDateTime.now(),
            timeOfModification = LocalDateTime.now(),
        )

        val (id, createdBy, modifiedBy, timeOfCreation, timeOfModification) = Address(
            persistent = persistent,
            addressLine1 = "address line one",
            addressLine2 = "address line two",
            addressLine3 = "address line three",
            city = "oslo",
            country = "NO",
            zipCode = "1234",
        ).persistent

        assertAll {
            assertThat(createdBy).isEqualTo(persistent.createdBy)
            assertThat(timeOfCreation).isEqualTo(persistent.timeOfCreation)
            assertThat(id).isEqualTo(persistent.id)
            assertThat(modifiedBy).isEqualTo(persistent.modifiedBy)
            assertThat(timeOfModification).isEqualTo(persistent.timeOfModification)
        }
    }
}
