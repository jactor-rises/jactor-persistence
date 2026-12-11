package com.github.jactor.rises.persistence.guestbook

import assertk.assertAll
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.UuidV7
import com.github.jactor.rises.persistence.test.extensions.withId
import com.github.jactor.rises.persistence.test.initGuestBook
import com.github.jactor.rises.persistence.test.initGuestBookEntry
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

internal class GuestBookEntryTest {
    @Test
    fun `should have a dao with copy function (no copy of id)`() {
        val guestBookEntry = initGuestBookEntry(
            creatorName = "me",
            entry = "entry",
            guestBook = initGuestBook().withId(),
        ).withId().toGuestBookEntryDao()

        val guestBookEntryDao = guestBookEntry.copyWithoutId().also {
            assertThat(it.isNotPersisted, "isNotPersisted").isTrue()
        }

        assertAll {
            assertThat(guestBookEntryDao.creatorName, "creatorName").isEqualTo(guestBookEntry.guestName)
            assertThat(guestBookEntryDao.entry, "entry").isEqualTo(guestBookEntry.entry)
            assertThat(guestBookEntryDao.guestBookId, "guestBookId").isEqualTo(guestBookEntry.guestBookId)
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

        val (id, createdBy, modifiedBy, timeOfCreation, timeOfModification) = GuestBookEntry(
            guestName = persistent.createdBy,
            entry = "entry",
            persistent = persistent,
            guestBookId = null,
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
