package com.github.jactor.rises.persistence.util

import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.UsernameContext
import com.github.jactor.rises.persistence.address.Address
import com.github.jactor.rises.persistence.blog.Blog
import com.github.jactor.rises.persistence.blog.BlogEntry
import com.github.jactor.rises.persistence.blog.CreateBlogEntry
import com.github.jactor.rises.persistence.blog.UpdateBlogTitle
import com.github.jactor.rises.persistence.guestbook.CreateGuestBook
import com.github.jactor.rises.persistence.guestbook.CreateGuestBookEntry
import com.github.jactor.rises.persistence.guestbook.GuestBook
import com.github.jactor.rises.persistence.guestbook.GuestBookEntry
import com.github.jactor.rises.persistence.person.Person
import com.github.jactor.rises.persistence.user.CreateUser
import com.github.jactor.rises.persistence.user.User
import com.github.jactor.rises.persistence.user.UserRole
import com.github.jactor.rises.shared.api.AddressDto
import com.github.jactor.rises.shared.api.BlogDto
import com.github.jactor.rises.shared.api.BlogEntryDto
import com.github.jactor.rises.shared.api.ChangeAddressCommand
import com.github.jactor.rises.shared.api.CreateBlogEntryCommand
import com.github.jactor.rises.shared.api.CreateGuestBookCommand
import com.github.jactor.rises.shared.api.CreateGuestBookEntryCommand
import com.github.jactor.rises.shared.api.CreateUserCommand
import com.github.jactor.rises.shared.api.GuestBookDto
import com.github.jactor.rises.shared.api.GuestBookEntryDto
import com.github.jactor.rises.shared.api.PersistentDto
import com.github.jactor.rises.shared.api.PersonDto
import com.github.jactor.rises.shared.api.UpdateBlogTitleCommand
import com.github.jactor.rises.shared.api.UserDto
import com.github.jactor.rises.shared.whenTrue
import java.time.LocalDateTime

private object Constants {
    const val CREATOR_NAME_CANNOT_BE_NULL = "Creator name cannot be null!"
    const val ENTRY_CANNOT_BE_NULL = "Entry cannot be null!"
    const val TITLE_CANNOT_BE_NULL = "Title cannot be null!"
}

suspend fun AddressDto.toAddress() = Address(
    persistent = persistentDto.toPersistent(),
    addressLine1 = requireNotNull(addressLine1) { "Address line 1 cannot be null!" },
    addressLine2 = addressLine2,
    addressLine3 = addressLine3,
    city = requireNotNull(city) { "City cannot be null!" },
    country = country,
    zipCode = requireNotNull(zipCode) { "Zip code cannot be null!" },
)

fun ChangeAddressCommand.toAddress() = Address(
    persistent = Persistent(id = addressId),
    addressLine1 = requireNotNull(addressLine1) { "Address line 1 cannot be null!" },
    addressLine2 = addressLine2,
    addressLine3 = addressLine3,
    city = requireNotNull(city) { "City cannot be null!" },
    country = country,
    zipCode = requireNotNull(zipCode) { "Zip code cannot be null!" },
)

suspend fun BlogDto.toBlog() = Blog(
    persistent = persistentDto.toPersistent(),
    created = persistentDto.isWithId.whenTrue { persistentDto.timeOfCreation?.toLocalDate() },
    title = requireNotNull(title) { Constants.TITLE_CANNOT_BE_NULL },
    userId = userId,
)

private val PersistentDto.isWithId: Boolean get() = id != null

suspend fun BlogEntryDto.toBlogEntry() = BlogEntry(
    persistent = persistentDto.toPersistent(),
    blogId = blogId ?: error("A blog entry must belong to a blog!"),
    creatorName = creatorName ?: error("A blog entry must be created by someone!"),
    entry = entry ?: error("A blog entry must have an entry!"),
)

suspend fun GuestBookDto.toGuestBook() = GuestBook(
    persistent = persistentDto.toPersistent(),
    title = title,
    userId = userId,
)

fun CreateBlogEntryCommand.toCreateBlogEntry() = CreateBlogEntry(
    blogId = requireNotNull(blogId) { "Blog ID cannot be null!" },
    creatorName = requireNotNull(creatorName) { Constants.CREATOR_NAME_CANNOT_BE_NULL },
    entry = requireNotNull(entry) { Constants.ENTRY_CANNOT_BE_NULL },
)

fun CreateGuestBookCommand.toCreateGuestBook() = CreateGuestBook(
    title = requireNotNull(title) { Constants.TITLE_CANNOT_BE_NULL },
    userId = requireNotNull(userId) { "User ID cannot be null!" },
)

fun CreateGuestBookEntryCommand.toCreateGuestBook() = CreateGuestBookEntry(
    guestBookId = requireNotNull(guestBookId) { "Guest book ID cannot be null!" },
    creatorName = requireNotNull(creatorName) { Constants.CREATOR_NAME_CANNOT_BE_NULL },
    entry = requireNotNull(entry) { Constants.ENTRY_CANNOT_BE_NULL },
)

fun CreateUserCommand.toCreateUser() = CreateUser(
    addressId = addressId,
    personId = personId,
    username = username,
    surname = surname,
    emailAddress = emailAddress,
    description = description,
    firstName = firstName,
    language = language,
    addressLine1 = addressLine1,
    addressLine2 = addressLine2,
    addressLine3 = addressLine3,
    zipCode = zipCode,
    city = city,
    country = country,
)

suspend fun GuestBookEntryDto.toGuestBookEntry(parent: GuestBook? = null) = GuestBookEntry(
    persistent = persistentDto.toPersistent(),
    guestName = requireNotNull(creatorName) { Constants.CREATOR_NAME_CANNOT_BE_NULL },
    entry = requireNotNull(entry) { Constants.ENTRY_CANNOT_BE_NULL },
    guestBookId = parent?.persistent?.id ?: guestBookId,
)

suspend fun PersistentDto.toPersistent(): Persistent {
    val username = if (createdBy == null || modifiedBy == null) {
        UsernameContext.fetchUsername()
    } else {
        null
    }

    return Persistent(
        id = id,
        createdBy = createdBy ?: requireNotNull(username) { "Username is required to populate createdBy!" },
        timeOfCreation = timeOfCreation ?: LocalDateTime.now(),
        modifiedBy = modifiedBy ?: requireNotNull(username) { "Username is required to populate modifiedBy!" },
        timeOfModification = timeOfModification ?: LocalDateTime.now(),
    )
}

suspend fun PersonDto.toPerson() = Person(
    persistent = persistentDto.toPersistent(),
    addressId = addressId,
    locale = locale,
    firstName = firstName,
    surname = surname,
    description = description,
)

fun UpdateBlogTitleCommand.toUpdateBlogTitle() = UpdateBlogTitle(
    blogId = requireNotNull(blogId) { "Blog ID cannot be null!" },
    title = requireNotNull(title) { Constants.TITLE_CANNOT_BE_NULL },
)

suspend fun UserDto.toUser() = User(
    persistent = persistentDto.toPersistent(),
    personId = personId,
    emailAddress = emailAddress,
    username = username ?: error("a user must have a username"),
    userRole = UserRole.valueOf(userRole.name),
)
