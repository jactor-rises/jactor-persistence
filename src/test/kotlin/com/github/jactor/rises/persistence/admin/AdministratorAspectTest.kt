package com.github.jactor.rises.persistence.admin

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFailure
import assertk.assertions.isNotNull
import assertk.assertions.isSuccess
import assertk.assertions.message
import com.github.jactor.rises.persistence.UsernameContext
import com.github.jactor.rises.persistence.test.AbstractSpringBootNoDirtyContextTest
import com.github.jactor.rises.persistence.user.UserRole
import com.github.jactor.rises.persistence.user.UserService
import kotlinx.coroutines.reactor.mono
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class AdministratorAspectTest @Autowired constructor(
    private val adminService: AdminService,
    private val userService: UserService,
) : AbstractSpringBootNoDirtyContextTest() {
    @Test
    suspend fun `should fail when invoking function which needs administrator privileges`() {
        "tip".let { username ->
            withUsernameContext(username) {
                val resultForAllRoles = runCatching { userService.findUsernames(userRole = UserRole.MEMBER) }
                val resultForAdmin = runCatching { adminService.cleanUnusedAddresses() }

                assertThat(resultForAllRoles, "all roles").isSuccess()
                assertThat(resultForAdmin, "admin role").isFailure().message().isNotNull()
                    .isEqualTo("User ($username) lacks privilege!!!")
            }
        }
    }

    @Test
    suspend fun `should proceed when invoking function with administrator privileges`() {
        "jactor".let { username ->
            withUsernameContext(username = username) {
                val resultForAdmin = runCatching { adminService.cleanUnusedAddresses() }

                assertThat(resultForAdmin).isSuccess()
            }
        }
    }

    private fun withUsernameContext(username: String, block: suspend () -> Any) = mono { block() }
        .contextWrite { context -> UsernameContext.withUsername(context, username) }.block()!!
}
