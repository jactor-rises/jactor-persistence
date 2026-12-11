package com.github.jactor.rises.persistence.guestbook

import assertk.assertAll
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.UuidV7
import com.github.jactor.rises.persistence.test.extensions.withPersistedData
import com.github.jactor.rises.persistence.test.initGuestBook
import com.github.jactor.rises.persistence.test.initGuestBookEntry
import com.github.jactor.rises.shared.api.CreateGuestBookCommand
import com.github.jactor.rises.shared.api.CreateGuestBookEntryCommand
import com.github.jactor.rises.shared.api.GuestBookDto
import com.github.jactor.rises.shared.api.GuestBookEntryDto
import com.ninjasquad.springmockk.MockkBean
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.slot
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.reactive.server.expectBody

@WebFluxTest(GuestBookController::class)
internal class GuestBookControllerTest @Autowired constructor(
    private val webTestClient: WebTestClient,
    @MockkBean private val guestBookServiceMockk: GuestBookService,
) {
    @Test
    fun `should not get a guest book`() {
        val uuid = UuidV7.generate()
        coEvery { guestBookServiceMockk.findGuestBook(id = uuid) } returns null

        val guestBookExchangeBody = webTestClient
            .get()
            .uri("/guestBook/$uuid")
            .exchange()
            .expectStatus()
            .isNoContent
            .expectBody<GuestBook>()
            .returnResult()
            .responseBody

        assertThat(guestBookExchangeBody).isNull()
    }

    @Test
    fun `should get a guest book`() {
        val uuid = UuidV7.generate()
        coEvery { guestBookServiceMockk.findGuestBook(id = uuid) } returns initGuestBook()

        val guestBook = webTestClient
            .get()
            .uri("/guestBook/$uuid")
            .exchange()
            .expectStatus()
            .isOk
            .expectBody<GuestBookDto>()
            .returnResult()
            .responseBody

        assertThat(guestBook).isNotNull()
    }

    @Test
    fun `should not get a guest book entry`() {
        val uuid = UuidV7.generate()
        coEvery { guestBookServiceMockk.findEntry(id = uuid) } returns null

        val guestBookEntry = webTestClient
            .get()
            .uri("/guestBook/entry/$uuid")
            .exchange()
            .expectStatus()
            .isNoContent
            .expectBody<GuestBook>()
            .returnResult()
            .responseBody

        assertThat(guestBookEntry).isNull()
    }

    @Test
    fun `should get a guest book entry`() {
        val uuid = UuidV7.generate()
        coEvery { guestBookServiceMockk.findEntry(id = uuid) } returns
            initGuestBookEntry()
                .withPersistedData(id = uuid)

        val guestBookEntry = webTestClient
            .get()
            .uri("/guestBook/entry/$uuid")
            .exchange()
            .expectStatus()
            .isOk
            .expectBody<GuestBookEntryDto>()
            .returnResult()
            .responseBody

        assertThat(guestBookEntry).isNotNull()
    }

    @Test
    fun `should modify existing guest book`() {
        val uuid = UuidV7.generate()
        val guestBook = initGuestBook(persistent = Persistent(id = uuid))
        val guestBookSlot = slot<GuestBook>()

        coEvery { guestBookServiceMockk.saveOrUpdate(guestBook = capture(guestBookSlot)) } returns guestBook

        webTestClient
            .put()
            .uri("/guestBook/update")
            .bodyValue(guestBook.toDto())
            .exchange()
            .expectStatus()
            .isAccepted

        coVerify { guestBookServiceMockk.saveOrUpdate(guestBook = any()) }

        assertThat(guestBookSlot.captured.id).isEqualTo(uuid)
    }

    @Test
    fun `should create a guest book`() {
        val createdId = UuidV7.generate()
        val createGuestBookCommand = CreateGuestBookCommand(
            title = "A title",
            userId = UuidV7.generate(),
        )

        coEvery { guestBookServiceMockk.create(createGuestBook = any()) } returns
            initGuestBook(
                persistent = Persistent(id = createdId),
            )

        val guestbook = webTestClient
            .post()
            .uri("/guestBook")
            .bodyValue(createGuestBookCommand)
            .exchange()
            .expectStatus()
            .isCreated
            .expectBody<GuestBookDto>()
            .returnResult()
            .responseBody

        assertThat(guestbook?.persistentDto?.id).isEqualTo(createdId)

        coVerify { guestBookServiceMockk.create(createGuestBook = any()) }
    }

    @Test
    fun `should modify existing guest book entry`() {
        val uuid = UuidV7.generate()
        val guestBookEntry = initGuestBookEntry(persistent = Persistent(id = uuid))

        coEvery { guestBookServiceMockk.saveOrUpdate(guestBookEntry) } returns guestBookEntry

        val guestbookEntry = webTestClient
            .put()
            .uri("/guestBook/entry/update")
            .bodyValue(guestBookEntry.toGuestBookEntryDto())
            .exchange()
            .expectStatus()
            .isAccepted
            .expectBody<GuestBookEntryDto>()
            .returnResult()
            .responseBody

        assertAll {
            assertThat(guestbookEntry?.persistentDto?.id).isEqualTo(guestBookEntry.id)

            coVerify { guestBookServiceMockk.saveOrUpdate(guestBookEntry) }
        }
    }

    @Test
    fun `should create a guest book entry`() {
        val createdId = UuidV7.generate()
        val createGuestBookEntryCommand = CreateGuestBookEntryCommand(
            creatorName = "creator",
            entry = "an entry",
            guestBookId = UuidV7.generate(),
        )

        coEvery { guestBookServiceMockk.create(createGuestBookEntry = any()) } returns
            initGuestBookEntry()
                .withPersistedData(id = createdId)

        val guestbookEntry = webTestClient
            .post()
            .uri("/guestBook/entry")
            .bodyValue(createGuestBookEntryCommand)
            .exchange()
            .expectStatus()
            .isCreated
            .expectBody<GuestBookEntryDto>()
            .returnResult()
            .responseBody

        assertAll {
            assertThat(guestbookEntry?.persistentDto?.id).isEqualTo(createdId)

            coVerify { guestBookServiceMockk.create(createGuestBookEntry = any()) }
        }
    }
}
