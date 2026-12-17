package com.github.jactor.rises.persistence.admin

import com.github.jactor.rises.persistence.UsernameContext
import com.github.jactor.rises.persistence.user.User
import com.github.jactor.rises.persistence.user.UserRole
import com.github.jactor.rises.persistence.user.UserRole.ADMIN
import com.github.jactor.rises.persistence.user.UserService
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.stereotype.Component
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.ConcurrentHashMap

@Component
class UserRoleContext(
    private val userService: UserService,
    private val userWithRoleCache: UserWithRoleCache,
) {
    suspend fun requireAdministrator() {
        get().verifyAdminPrivilege { username -> "User ($username) lacks privilege!!!" }
    }

    private suspend fun get(): UserWithRole = UsernameContext.currentUsername().awaitSingleOrNull()?.let { username ->
        userWithRoleCache.get(username = username) { userService.find(username = username) }
            ?: error("No user found for username: $username")
    } ?: error("No username in UsernameContext (!?)")
}

typealias Username = String

@Component
class UserWithRoleCache(private val cacheDuration: Duration = Duration.ofMinutes(30)) {
    private val userWithRoleByUsername = ConcurrentHashMap<Username, Pair<LocalDateTime, UserWithRole>>()

    suspend fun get(username: Username, renewCache: suspend () -> User? = { null }): UserWithRole? {
        return userWithRoleByUsername[username]?.let { (val cacheTime = first, val userWithRole = second) ->
            when (cacheTime.isNotExpired()) {
                true -> {
                    userWithRole
                }

                false -> {
                    userWithRoleByUsername.remove(username)
                    null
                }
            }
        } ?: renewCache.invoke().let { user ->
            user?.let { user ->
                UserWithRole(username = user.username, userRole = user.userRole).also { cache(userWithRole = it) }
            }
        }
    }

    private fun LocalDateTime.isNotExpired(): Boolean = this.isAfter(LocalDateTime.now().minus(cacheDuration))

    internal fun cache(userWithRole: UserWithRole) {
        userWithRoleByUsername[userWithRole.username] = LocalDateTime.now() to userWithRole
    }
}

data class UserWithRole(
    val username: Username,
    val userRole: UserRole,
) {
    fun verifyAdminPrivilege(lazyMessage: (String) -> String) = check(userRole == ADMIN) {
        lazyMessage.invoke(username)
    }
}
