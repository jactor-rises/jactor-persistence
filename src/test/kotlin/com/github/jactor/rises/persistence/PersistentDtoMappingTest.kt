package com.github.jactor.rises.persistence

import assertk.assertAll
import assertk.assertThat
import assertk.assertions.hasMessage
import assertk.assertions.isEqualTo
import assertk.assertions.isFailure
import com.github.jactor.rises.persistence.util.toPersistent
import com.github.jactor.rises.shared.api.PersistentDto
import kotlinx.coroutines.reactor.mono
import org.junit.jupiter.api.Test

internal class PersistentDtoMappingTest {
    @Test
    fun `should use authenticated username for missing creator and modifier`() {
        (val createdBy, val modifiedBy) = withUsernameContext("jactor") {
            PersistentDto().toPersistent()
        }

        assertAll {
            assertThat(createdBy).isEqualTo("jactor")
            assertThat(modifiedBy).isEqualTo("jactor")
        }
    }

    @Test
    fun `should preserve supplied username and fill whichever field is missing`() {
        val persistentWithMissingModifier = withUsernameContext("jwt-user") {
            PersistentDto(createdBy = "original creator").toPersistent()
        }

        val persistentWithMissingCreator = withUsernameContext("jwt-user") {
            PersistentDto(modifiedBy = "original modifier").toPersistent()
        }

        assertAll {
            assertThat(persistentWithMissingModifier.createdBy).isEqualTo("original creator")
            assertThat(persistentWithMissingModifier.modifiedBy).isEqualTo("jwt-user")
            assertThat(persistentWithMissingCreator.createdBy).isEqualTo("jwt-user")
            assertThat(persistentWithMissingCreator.modifiedBy).isEqualTo("original modifier")
        }
    }

    @Test
    suspend fun `should not require username context when both fields are supplied`() {
        (val createdBy, val modifiedBy) = PersistentDto(createdBy = "creator", modifiedBy = "modifier").toPersistent()

        assertAll {
            assertThat(createdBy).isEqualTo("creator")
            assertThat(modifiedBy).isEqualTo("modifier")
        }
    }

    @Test
    suspend fun `should fail when a username is missing and username context is unavailable`() {
        val result = runCatching {
            PersistentDto().toPersistent()
        }

        assertThat(result).isFailure().hasMessage("No username in current reactor context!")
    }

    private fun <T : Any> withUsernameContext(username: String, block: suspend () -> T): T = mono { block() }
        .contextWrite { context -> UsernameContext.withUsername(context, username) }.block()!!
}
