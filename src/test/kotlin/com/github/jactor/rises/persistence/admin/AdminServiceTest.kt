package com.github.jactor.rises.persistence.admin

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.github.jactor.rises.persistence.UsernameContext
import com.github.jactor.rises.persistence.address.AddressRepository
import com.github.jactor.rises.persistence.admin.inactiveuser.InactiveUsers
import com.github.jactor.rises.persistence.test.AbstractSpringBootNoDirtyContextTest
import com.github.jactor.rises.persistence.user.UserRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.singleOrNull
import kotlinx.coroutines.reactor.mono
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.r2dbc.selectAll
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

internal class AdminServiceTest {
    internal class AdminServiceTest @Autowired constructor(
        private val adminService: AdminService,
        private val userRepository: UserRepository,
    ) : AbstractSpringBootNoDirtyContextTest() {
        @Test
        suspend fun `should move user from users to inactive users`() {
            "deadbeat".let { username ->
                createUser(username = username)

                assertThat(
                    userRepository.findByUsername(username = username)?.let { true } ?: false,
                    "before",
                ).isTrue()

                val movedToInactive = withUsernameContext("jactor") {
                    adminService.setUserInactive(username = username)
                }

                assertThat(userRepository.contains(username = username), "after").isFalse()
                assertThat(movedToInactive, "moved").isTrue()

                val inactiveUser = suspendTransaction {
                    InactiveUsers
                        .selectAll()
                        .where { InactiveUsers.username eq username }
                        .orderBy(
                            InactiveUsers.timeOfModification to SortOrder.DESC,
                            InactiveUsers.id to SortOrder.DESC,
                        )
                        .limit(1)
                        .singleOrNull()
                        ?.get(InactiveUsers.username)
                }

                assertThat(inactiveUser, "inactive user").isEqualTo(username)
            }
        }

        private fun withUsernameContext(username: String, block: suspend () -> Boolean) = mono { block() }
            .contextWrite { context -> UsernameContext.withUsername(context, username) }.block()!!
    }

    @Nested
    inner class AdminServiceJUnitTest {
        private val addressRepositoryMoxkk: AddressRepository = mockk {
        }

        private val adminService = AdminServiceBean(
            adminRepository = mockk {},
            addressRepository = addressRepositoryMoxkk,
        )

        @Test
        suspend fun `should clean unreferenced addresses`() {
            coEvery { addressRepositoryMoxkk.deleteUnused() } returns 3

            val deletedCount = adminService.cleanUnusedAddresses()

            assertThat(deletedCount).isEqualTo(3)
            coVerify { addressRepositoryMoxkk.deleteUnused() }
        }
    }
}
