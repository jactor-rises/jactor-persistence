package com.github.jactor.rises.persistence.user

import assertk.assertAll
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.test.extensions.withId
import com.github.jactor.rises.persistence.test.initPerson
import com.github.jactor.rises.persistence.test.initUser
import com.github.jactor.rises.shared.UuidV7
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

internal class UserTest {
    @Test
    fun `should have a dao with copy function (no copy of id)`() {
        val user = initUser(
            emailAddress = "somewhere@time",
            person = initPerson().withId(),
            username = "me",
        ).toUserDao().also { it.id = UuidV7.generate() }

        (val emailAddress, val personId, val username) = user.copyWithoutId().also {
            assertThat(it.id, "id").isNull()
        }.toUser().toUserDto()

        assertAll {
            assertThat(emailAddress, "emailAddress").isEqualTo(user.emailAddress)
            assertThat(personId, "personId").isNull()
            assertThat(username, "username").isEqualTo(user.username)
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

        val (id, createdBy, modifiedBy, timeOfCreation, timeOfModification) = initUser(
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
