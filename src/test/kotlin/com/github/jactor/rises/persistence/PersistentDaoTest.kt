package com.github.jactor.rises.persistence

import assertk.assertAll
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNotSameInstanceAs
import assertk.assertions.isNull
import com.github.jactor.rises.persistence.blog.BlogEntry
import com.github.jactor.rises.persistence.test.extensions.withId
import com.github.jactor.rises.persistence.test.initAddressDao
import com.github.jactor.rises.persistence.test.initBlog
import com.github.jactor.rises.persistence.test.initGuestBook
import com.github.jactor.rises.persistence.test.initGuestBookEntryDao
import com.github.jactor.rises.persistence.test.initPersonDao
import com.github.jactor.rises.persistence.test.initUser
import com.github.jactor.rises.shared.UuidV7
import org.junit.jupiter.api.Test

internal class PersistentDaoTest {
    private lateinit var persistentDaoToTest: PersistentDao<*>

    @Test
    fun `should be able to copy an address without the id`() {
        persistentDaoToTest = initAddressDao(id = UuidV7.generate())

        val copy = persistentDaoToTest.copyWithoutId() as PersistentDao<*>

        assertAll {
            assertThat(persistentDaoToTest.id).isNotNull()
            assertThat(copy.id).isNull()
            assertThat(persistentDaoToTest.timeOfCreation).isEqualTo(copy.timeOfCreation)
            assertThat(persistentDaoToTest).isNotSameInstanceAs(copy)
        }
    }

    @Test
    fun `should be able to copy a person without the id`() {
        persistentDaoToTest = initPersonDao(id = UuidV7.generate())

        val copy = persistentDaoToTest.copyWithoutId() as PersistentDao<*>

        assertAll {
            assertThat(persistentDaoToTest.id).isNotNull()
            assertThat(copy.id).isNull()
            assertThat(persistentDaoToTest.timeOfCreation).isEqualTo(copy.timeOfCreation)
            assertThat(persistentDaoToTest).isNotSameInstanceAs(copy)
        }
    }

    @Test
    fun `should be able to copy a user without the id`() {
        persistentDaoToTest = initUser(
            persistent = Persistent(id = UuidV7.generate()),
            emailAddress = "i.am@home",
            username = "jactor",
        ).withId().toUserDao()

        val copy = persistentDaoToTest.copyWithoutId() as PersistentDao<*>

        assertAll {
            assertThat(persistentDaoToTest.id).isNotNull()
            assertThat(copy.id).isNull()
            assertThat(persistentDaoToTest.timeOfCreation).isEqualTo(copy.timeOfCreation)
            assertThat(persistentDaoToTest).isNotSameInstanceAs(copy)
        }
    }

    @Test
    fun `should be able to copy a blog without the id`() {
        persistentDaoToTest = initBlog(
            title = "general ignorance",
            userId = UuidV7.generate(),
        ).withId().toBlogDao()

        val copy = persistentDaoToTest.copyWithoutId() as PersistentDao<*>

        assertAll {
            assertThat(persistentDaoToTest.id).isNotNull()
            assertThat(copy.id).isNull()
            assertThat(persistentDaoToTest.timeOfCreation).isEqualTo(copy.timeOfCreation)
            assertThat(persistentDaoToTest).isNotSameInstanceAs(copy)
        }
    }

    @Test
    fun `should be able to copy a blog entry without the id`() {
        val blogEntry = BlogEntry(
            blogId = UuidV7.generate(),
            creatorName = "jactor",
            entry = "the one",
        ).withId()

        persistentDaoToTest = blogEntry.toBlogEntryDao()
        val copy = persistentDaoToTest.copyWithoutId() as PersistentDao<*>

        assertAll {
            assertThat(persistentDaoToTest.id).isNotNull()
            assertThat(copy.id).isNull()
            assertThat(persistentDaoToTest.timeOfCreation).isEqualTo(copy.timeOfCreation)
            assertThat(persistentDaoToTest).isNotSameInstanceAs(copy)
        }
    }

    @Test
    fun `should be able to copy a guest book without the id`() {
        persistentDaoToTest = initGuestBook(
            title = "enter when applied",
            user = initUser(persistent = Persistent(id = UuidV7.generate())),
        ).withId().toGuestBookDao()

        val copy = persistentDaoToTest.copyWithoutId() as PersistentDao<*>

        assertAll {
            assertThat(persistentDaoToTest.id).isNotNull()
            assertThat(copy.id).isNull()
            assertThat(persistentDaoToTest.timeOfCreation).isEqualTo(copy.timeOfCreation)
            assertThat(persistentDaoToTest).isNotSameInstanceAs(copy)
        }
    }

    @Test
    fun `should be able to copy a guest book entry without the id`() {
        persistentDaoToTest = initGuestBookEntryDao(id = UuidV7.generate())

        val copy = persistentDaoToTest.copyWithoutId() as PersistentDao<*>

        assertAll {
            assertThat(persistentDaoToTest.id).isNotNull()
            assertThat(copy.id).isNull()
            assertThat(persistentDaoToTest.timeOfCreation).isEqualTo(copy.timeOfCreation)
            assertThat(persistentDaoToTest).isNotSameInstanceAs(copy)
        }
    }
}
