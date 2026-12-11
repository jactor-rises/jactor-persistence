package com.github.jactor.rises.persistence.test.extensions

import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.UuidV7
import com.github.jactor.rises.persistence.address.Address
import com.github.jactor.rises.persistence.blog.Blog
import com.github.jactor.rises.persistence.blog.BlogEntry
import com.github.jactor.rises.persistence.guestbook.GuestBook
import com.github.jactor.rises.persistence.guestbook.GuestBookEntry
import com.github.jactor.rises.persistence.person.Person
import com.github.jactor.rises.persistence.user.User
import com.github.jactor.rises.shared.api.PersistentDto
import com.github.jactor.rises.shared.api.UserDto
import java.util.UUID

fun Address.withId() = copy(persistent = persistent.copy(id = UuidV7.generate()))
fun Blog.withId() = copy(persistent = persistent.copy(id = UuidV7.generate()))
fun BlogEntry.withId() = copy(persistent = persistent.copy(id = UuidV7.generate()))
fun GuestBook.withId() = copy(persistent = persistent.copy(id = UuidV7.generate()))
fun GuestBookEntry.withId() = copy(persistent = persistent.copy(id = UuidV7.generate()))
fun Person.withId() = copy(persistent = persistent.copy(id = UuidV7.generate()))
fun User.withId() = copy(persistent = persistent.copy(id = UuidV7.generate()))

fun GuestBookEntry.withPersistedData(id: UUID): GuestBookEntry = copy(
    persistent = Persistent().withPersistedData(id = id),
)

fun Persistent.withPersistedData(id: UUID? = UuidV7.generate()) = copy(
    id = id,
    createdBy = "unit test",
    modifiedBy = "user test",
)

fun PersistentDto.withPersistedData(id: UUID? = UuidV7.generate()) = copy(
    id = id,
    createdBy = "unit test",
    modifiedBy = "user test",
)

fun UserDto.withPersistedData(id: UUID = UuidV7.generate()): UserDto = copy(
    persistentDto = persistentDto.withPersistedData(id = id),
)
