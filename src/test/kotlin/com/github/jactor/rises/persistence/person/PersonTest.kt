package com.github.jactor.rises.persistence.person

import assertk.assertAll
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.test.extensions.withId
import com.github.jactor.rises.persistence.test.initAddress
import com.github.jactor.rises.persistence.test.initPerson
import com.github.jactor.rises.shared.UuidV7
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

internal class PersonTest {
    @Test
    fun `should have a dao with copy function (no copy of id)`() {
        val person = initPerson(
            address = initAddress().withId(),
            firstName = "first name",
            description = "description",
            locale = "no",
            surname = "surname",
        ).withId().toPersonDao()

        (val description, val firstName, val locale, val surname, val addressId) = person.copyWithoutId().also {
            assertThat(it.isNotPersisted, "isNotPersisted").isTrue()
        }

        assertAll {
            assertThat(addressId, "addressId").isEqualTo(person.addressId)
            assertThat(description, "description").isEqualTo(person.description)
            assertThat(firstName, "firstName").isEqualTo(person.firstName)
            assertThat(locale, "locale").isEqualTo(person.locale)
            assertThat(surname, "surname").isEqualTo(person.surname)
        }
    }

    @Test
    fun `should give values to PersistentDto`() {
        val persistent = Persistent(
            createdBy = "jactor",
            id = UuidV7.generate(),
            modifiedBy = "tip",
            timeOfModification = LocalDateTime.now(),
            timeOfCreation = LocalDateTime.now(),
        )

        val (id, createdBy, modifiedBy, timeOfCreation, timeOfModification) = initPerson(
            persistent = persistent,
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
