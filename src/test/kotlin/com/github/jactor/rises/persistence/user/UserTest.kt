package com.github.jactor.rises.persistence.user

import assertk.assertAll
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.UuidV7
import com.github.jactor.rises.persistence.test.extensions.withId
import com.github.jactor.rises.persistence.test.initPerson
import com.github.jactor.rises.persistence.test.initUser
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

        val userDto = user.copyWithoutId().also {
            assertThat(it.id, "id").isNull()
        }.toUser().toUserDto()

        assertAll {
            assertThat(userDto.emailAddress, "emailAddress").isEqualTo(user.emailAddress)
            assertThat(userDto.personId, "personId").isNull()
            assertThat(userDto.username, "username").isEqualTo(user.username)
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
