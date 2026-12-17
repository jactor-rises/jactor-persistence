package com.github.jactor.rises.persistence.admin

import assertk.assertAll
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import com.github.jactor.rises.persistence.test.initUser
import com.github.jactor.rises.persistence.user.UserRole
import kotlinx.coroutines.delay
import org.junit.jupiter.api.Test
import java.time.Duration
import kotlin.time.toKotlinDuration

class UserWithRoleCacheTest {
    private val userWithRoleCache = UserWithRoleCache(cacheDuration = Duration.ofMinutes(1))

    @Test
    suspend fun `should cache UserWithRole by username`() {
        "buttmuncher".let { username ->
            userWithRoleCache.cache(userWithRole = UserWithRole(username = username, userRole = UserRole.MEMBER))

            val userWithRole = userWithRoleCache.get(username = username)

            assertAll {
                assertThat(userWithRole?.username, "username").isEqualTo(username)
                assertThat(userWithRole?.userRole, "userRole").isEqualTo(UserRole.MEMBER)
            }
        }
    }

    @Test
    suspend fun `should remove cached item when cacheDuration is expired`() {
        val cacheDuration1ms = Duration.ofMillis(1)
        val userWithRoleCache = UserWithRoleCache(cacheDuration = cacheDuration1ms)

        "someone".let { username ->
            userWithRoleCache.cache(userWithRole = UserWithRole(username = username, userRole = UserRole.MEMBER))

            val uwrBeforeExpiration = userWithRoleCache.get(username = username)
            delay(Duration.ofMillis(2).toKotlinDuration())

            val uwrAfterExpiration = userWithRoleCache.get(username = username)

            assertAll {
                assertThat(uwrBeforeExpiration, "before").isNotNull()
                assertThat(uwrAfterExpiration, "after").isNull()
            }
        }
    }

    @Test
    suspend fun `should renew cache if cached value is expired`() {
        val cacheDuration1ms = Duration.ofMillis(1)
        val userWithRoleCache = UserWithRoleCache(cacheDuration = cacheDuration1ms)

        "deadpool".let { username ->
            val newWhenExpired = initUser(username = "new-instance-of-$username", userRole = UserRole.MEMBER)
            userWithRoleCache.cache(userWithRole = UserWithRole(username = username, userRole = UserRole.MEMBER))

            val uwrBeforeExpiration = userWithRoleCache.get(username = username) { newWhenExpired }

            delay(Duration.ofMillis(3).toKotlinDuration())

            val uwrAfterExpiration = userWithRoleCache.get(username = username) { newWhenExpired }

            assertThat(uwrBeforeExpiration?.username).isEqualTo(username) // cached value is not expired
            assertThat(uwrAfterExpiration?.username).isEqualTo(newWhenExpired.username) // cached value not expired
        }
    }
}
