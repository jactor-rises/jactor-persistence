package com.github.jactor.rises.persistence.blog

import assertk.assertAll
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isTrue
import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.UuidV7
import com.github.jactor.rises.persistence.test.extensions.withId
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

internal class BlogEntryTest {
    @Test
    fun `should have a dao with copy function (no copy of id)`() {
        val blogEntry = BlogEntry(
            blogId = UuidV7.generate(),
            creatorName = "someone",
            entry = "entry",
        ).withId().toBlogEntryDao()

        val (blogId, creatorName, entry) = blogEntry.copyWithoutId().also {
            assertThat(it.isNotPersisted, "isNotPersisted").isTrue()
        }.toBlogEntry()

        assertAll {
            assertThat(blogId, "blogId").isNotNull()
            assertThat(creatorName, "creatorName").isEqualTo(blogEntry.creatorName)
            assertThat(entry, "entry").isEqualTo(blogEntry.entry)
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

        val (id, createdBy, modifiedBy, timeOfCreation, timeOfModification) = BlogEntry(
            persistent = persistent,
            blogId = UuidV7.generate(),
            creatorName = persistent.createdBy,
            entry = "test",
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
