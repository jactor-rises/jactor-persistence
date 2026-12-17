package com.github.jactor.rises.persistence.admin

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFailure
import assertk.assertions.isNotNull
import assertk.assertions.isSuccess
import assertk.assertions.message
import com.github.jactor.rises.persistence.UsernameContext
import com.github.jactor.rises.persistence.user.UserRole
import com.github.jactor.rises.persistence.user.UserService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.reactor.mono
import org.junit.jupiter.api.Test

class UserRoleContextTest {
    private val userServiceMockk = mockk<UserService> {}
    private val userWithRoleCacheMockk = mockk<UserWithRoleCache> {}
    private val userRoleContext = UserRoleContext(
        userService = userServiceMockk,
        userWithRoleCache = userWithRoleCacheMockk,
    )

    @Test
    suspend fun `should fail when no username is in the context`() {
        val result = runCatching { userRoleContext.requireAdministrator() }

        assertThat(result).isFailure().message().isNotNull()
            .isEqualTo("No username in UsernameContext (!?)")
    }

    @Test
    fun `should fail when the user is not found`() {
        "jactor".let { username ->
            coEvery { userWithRoleCacheMockk.get(username = username, renewCache = any()) } returns null

            withUsernameContext(username = username) {
                coEvery { userServiceMockk.find(username = username) } returns null

                val result = runCatching { userRoleContext.requireAdministrator() }

                assertThat(result).isFailure().message().isNotNull()
                    .isEqualTo("No user found for username: $username")
            }
        }
    }

    @Test
    fun `should fail when the user is not an administrator`() {
        "jactor".let { username ->
            coEvery { userWithRoleCacheMockk.get(username = username, renewCache = any()) } returns UserWithRole(
                username = username,
                userRole = UserRole.MEMBER,
            )

            withUsernameContext(username = username) {
                val result = runCatching { userRoleContext.requireAdministrator() }

                assertThat(result).isFailure().message().isNotNull()
                    .isEqualTo("User ($username) lacks privilege!!!")
            }
        }
    }

    @Test
    fun `should verify (not fail) when the user is an administrator`() {
        "jactor".let { username ->
            coEvery { userWithRoleCacheMockk.get(username = username, renewCache = any()) } returns UserWithRole(
                username = username,
                userRole = UserRole.ADMIN,
            )

            withUsernameContext(username = username) {
                val result = runCatching { userRoleContext.requireAdministrator() }

                assertThat(result).isSuccess()
            }
        }
    }

    private fun withUsernameContext(username: String, block: suspend () -> Any) = mono { block() }
        .contextWrite { context -> UsernameContext.withUsername(context, username) }.block()!!
}
