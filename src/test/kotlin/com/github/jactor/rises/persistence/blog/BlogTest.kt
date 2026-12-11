package com.github.jactor.rises.persistence.blog

import assertk.assertAll
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.UuidV7
import com.github.jactor.rises.persistence.test.extensions.withId
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalDateTime

internal class BlogTest {
    @Test
    fun `should have a dao with copy function (no copy of id)`() {
        val blog = Blog(
            created = LocalDate.now(),
            title = "title",
            userId = UuidV7.generate(),
        ).withId().toBlogDao()

        val blogDto = blog.copyWithoutId().also {
            assertThat(it.isNotPersisted, "isNotPersisted").isTrue()
        }.toBlog().toBlogDao()

        assertAll {
            assertThat(blogDto.created, "created").isEqualTo(blog.created)
            assertThat(blogDto.title, "title").isEqualTo(blog.title)
            assertThat(blogDto.userId, "userId").isEqualTo(blog.userId)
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

        val (id, createdBy, modifiedBy, timeOfCreation, timeOfModification) = Blog(
            persistent = persistent,
            created = LocalDate.now(),
            title = "title",
            userId = null,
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
