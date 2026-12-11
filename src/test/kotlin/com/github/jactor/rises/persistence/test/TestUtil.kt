package com.github.jactor.rises.persistence.test

import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.UuidV7
import com.github.jactor.rises.persistence.address.Address
import com.github.jactor.rises.persistence.address.AddressDao
import com.github.jactor.rises.persistence.blog.Blog
import com.github.jactor.rises.persistence.blog.BlogDao
import com.github.jactor.rises.persistence.blog.BlogEntry
import com.github.jactor.rises.persistence.blog.BlogEntryDao
import com.github.jactor.rises.persistence.guestbook.GuestBook
import com.github.jactor.rises.persistence.guestbook.GuestBookDao
import com.github.jactor.rises.persistence.guestbook.GuestBookEntry
import com.github.jactor.rises.persistence.guestbook.GuestBookEntryDao
import com.github.jactor.rises.persistence.person.Person
import com.github.jactor.rises.persistence.person.PersonDao
import com.github.jactor.rises.persistence.test.extensions.withId
import com.github.jactor.rises.persistence.user.CreateUser
import com.github.jactor.rises.persistence.user.User
import com.github.jactor.rises.persistence.user.UserDao
import com.github.jactor.rises.persistence.user.UserRole
import com.github.jactor.rises.shared.api.CreateUserCommand
import org.junit.jupiter.api.fail
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

fun initAddress(
    persistent: Persistent = Persistent(),
    addressLine1: String = "na",
    addressLine2: String? = null,
    addressLine3: String? = null,
    city: String = "na",
    country: String? = null,
    zipCode: String = "na",
) = Address(
    persistent = persistent,
    addressLine1 = addressLine1,
    addressLine2 = addressLine2,
    addressLine3 = addressLine3,
    city = city,
    country = country,
    zipCode = zipCode,
)

fun initAddressDao(
    id: UUID? = null,
    createdBy: String = "unit test",
    timeOfCreation: LocalDateTime = LocalDateTime.now(),
    modifiedBy: String = "unit test",
    timeOfModification: LocalDateTime = LocalDateTime.now(),
    addressLine1: String = "na",
    addressLine2: String? = null,
    addressLine3: String? = null,
    city: String = "na",
    country: String? = null,
    zipCode: String = "na",
) = AddressDao(
    id = id,
    createdBy = createdBy,
    timeOfCreation = timeOfCreation,
    modifiedBy = modifiedBy,
    timeOfModification = timeOfModification,
    addressLine1 = addressLine1,
    addressLine2 = addressLine2,
    addressLine3 = addressLine3,
    city = city,
    country = country,
    zipCode = zipCode,
)

fun initBlog(
    created: LocalDate? = null,
    persistent: Persistent = Persistent(),
    title: String = "na",
    userId: UUID? = null,
) = Blog(
    created = created,
    persistent = persistent,
    title = title,
    userId = userId,
)

fun initBlogDao(
    id: UUID? = null,
    timeOfCreation: LocalDateTime = LocalDateTime.now(),
    timeOfModification: LocalDateTime = LocalDateTime.now(),
    created: LocalDate = LocalDate.now(),
    title: String = "title",
    userId: UUID? = null,
) = BlogDao(
    id = id,
    created = created,
    createdBy = "unit test",
    modifiedBy = "unit test",
    timeOfCreation = timeOfCreation,
    timeOfModification = timeOfModification,
    title = title,
    userId = userId,
)

fun initBlogEntry(
    blog: Blog = initBlog().withId(),
    creatorName: String = "na",
    entry: String = "na",
    persistent: Persistent = Persistent(),
) = BlogEntry(
    blogId = blog.id ?: fail { "The blog must be persisted!" },
    persistent = persistent,
    creatorName = creatorName,
    entry = entry,
)

fun initBlogEntryDao(
    id: UUID? = null,
    blogId: UUID = UuidV7.generate(),
    creatorName: String = "unit test",
    entry: String = "unit test",
    timeOfCreation: LocalDateTime = LocalDateTime.now(),
    timeOfModification: LocalDateTime = LocalDateTime.now(),
) = BlogEntryDao(
    id = id,
    createdBy = "unit test",
    creatorName = creatorName,
    entry = entry,
    modifiedBy = "unit test",
    timeOfCreation = timeOfCreation,
    timeOfModification = timeOfModification,
    blogId = blogId,
)

fun initCreateUser(
    addressId: UUID? = null,
    addressLine1: String? = null,
    addressLine2: String? = null,
    addressLine3: String? = null,
    city: String? = null,
    country: String? = null,
    description: String? = null,
    emailAddress: String? = null,
    firstName: String? = null,
    language: String? = null,
    personId: UUID? = null,
    surname: String = "Someone",
    username: String = "allway",
    zipCode: String? = null,
) = CreateUser(
    addressId = addressId,
    addressLine1 = addressLine1,
    addressLine2 = addressLine2,
    addressLine3 = addressLine3,
    city = city,
    country = country,
    description = description,
    emailAddress = emailAddress,
    firstName = firstName,
    language = language,
    personId = personId,
    surname = surname,
    username = username,
    zipCode = zipCode,
)

fun initCreateUserCommand(
    personId: UUID? = null,
    username: String = "noway",
    surname: String = "dracula",
) = CreateUserCommand(
    personId = personId,
    username = username,
    surname = surname,
)

fun initGuestBook(
    persistent: Persistent = Persistent(),
    title: String? = null,
    user: User? = null,
) = GuestBook(
    persistent = persistent,
    title = title,
    userId = user?.id,
)

fun initGuestBookDao(
    id: UUID? = null,
    createdBy: String = "todo",
    modifiedBy: String = "todo",
    timeOfCreation: LocalDateTime = LocalDateTime.now(),
    timeOfModification: LocalDateTime = LocalDateTime.now(),
    title: String = "no-name",
    userId: UUID? = null,
) = GuestBookDao(
    id = id,
    createdBy = createdBy,
    modifiedBy = modifiedBy,
    timeOfCreation = timeOfCreation,
    timeOfModification = timeOfModification,
    title = title,
    userId = userId,
)

fun initGuestBookEntry(
    creatorName: String = "na",
    entry: String = "na",
    guestBook: GuestBook? = null,
    persistent: Persistent = Persistent(),
) = GuestBookEntry(
    guestName = creatorName,
    entry = entry,
    guestBookId = guestBook?.id,
    persistent = persistent,
)

fun initGuestBookEntryDao(
    id: UUID? = null,
    timeOfCreation: LocalDateTime = LocalDateTime.now(),
    timeOfModification: LocalDateTime = LocalDateTime.now(),
) = GuestBookEntryDao(
    id = id,
    createdBy = "unit test",
    guestName = "unit test",
    entry = "unit test",
    guestBookId = null,
    modifiedBy = "unit test",
    timeOfCreation = timeOfCreation,
    timeOfModification = timeOfModification,
)

fun initUserDao(
    id: UUID? = UuidV7.generate(),
    personId: UUID? = null,
    timeOfCreation: LocalDateTime = LocalDateTime.now(),
    timeOfModification: LocalDateTime = LocalDateTime.now(),
    username: String = "whoami",
): UserDao = UserDao(
    id = id,
    createdBy = "unit test",
    emailAddress = null,
    modifiedBy = "unit test",
    personId = personId,
    timeOfCreation = timeOfCreation,
    timeOfModification = timeOfModification,
    username = username,
    userRole = UserRole.MEMBER,
)

fun initUserDao(createUserCommand: CreateUserCommand) = UserDao(
    id = UuidV7.generate(),
    createdBy = createUserCommand.username,
    emailAddress = null,
    modifiedBy = createUserCommand.username,
    personId = createUserCommand.personId,
    username = createUserCommand.username,
    userRole = UserRole.MEMBER,
    timeOfCreation = LocalDateTime.now(),
    timeOfModification = LocalDateTime.now(),
)

fun initPerson(
    id: UUID? = null,
    persistent: Persistent = Persistent(),
    address: Address? = null,
    description: String? = null,
    firstName: String? = null,
    locale: String? = null,
    surname: String = "Doe",
) = Person(
    persistent = id?.let { persistent.copy(id = id) } ?: persistent,
    addressId = address?.id,
    firstName = firstName,
    description = description,
    locale = locale,
    surname = surname,
)

fun initPersonDao(
    id: UUID? = null,
    addressId: UUID? = null,
    createdBy: String = "todo",
    modifiedBy: String = "todo",
    description: String? = null,
    firstName: String? = null,
    locale: String? = null,
    surname: String = "",
    timeOfCreation: LocalDateTime = LocalDateTime.now(),
    timeOfModification: LocalDateTime = LocalDateTime.now(),
) = PersonDao(
    id = id,
    addressId = addressId,
    createdBy = createdBy,
    description = description,
    firstName = firstName,
    locale = locale,
    modifiedBy = modifiedBy,
    surname = surname,
    timeOfCreation = timeOfCreation,
    timeOfModification = timeOfModification,
)

fun initUser(
    persistent: Persistent = Persistent(),
    emailAddress: String? = null,
    person: Person? = null,
    username: String? = null,
    userRole: UserRole = UserRole.MEMBER,
) = User(
    persistent = persistent,
    personId = person?.id,
    emailAddress = emailAddress,
    username = username,
    userRole = userRole,
)

fun timestamped(username: String): String = "$username@${java.lang.Long.toHexString(System.currentTimeMillis())}"
