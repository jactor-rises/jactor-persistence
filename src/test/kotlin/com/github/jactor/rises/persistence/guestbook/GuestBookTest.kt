package com.github.jactor.rises.persistence.guestbook

import assertk.assertAll
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.UuidV7
import com.github.jactor.rises.persistence.test.extensions.withId
import com.github.jactor.rises.persistence.test.initGuestBook
import com.github.jactor.rises.persistence.test.initUser
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

internal class GuestBookTest {
    @Test
    fun `should have a dao with copy function (no copy of id)`() {
        val guestBook = initGuestBook(
            title = "title",
            user = initUser().withId(),
        ).withId().toGuestBookDao()

        val guestBookCopy = guestBook.copyWithoutId().also {
            assertThat(it.isNotPersisted, "isNotPersisted").isTrue()
        }.toGuestBook()

        assertAll {
            assertThat(guestBookCopy.title, "title").isEqualTo(guestBook.title)
            assertThat(guestBookCopy.userId, "userId").isEqualTo(guestBook.userId)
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

        val (id, createdBy, modifiedBy, timeOfCreation, timeOfModification) = GuestBook(
            persistent,
            guestBook = initGuestBook(),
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
