package com.github.jactor.rises.persistence.admin

import com.github.jactor.rises.persistence.UsernameContext
import com.github.jactor.rises.persistence.user.UserRole
import com.github.jactor.rises.persistence.user.UserRole.ADMIN
import com.github.jactor.rises.persistence.user.UserService
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.stereotype.Component

@Component
class UserRoleContext(private val userService: UserService) {
    suspend fun requireAdministrator() {
        get().verifyAdminPrivilege { username -> "User ($username) lacks privilege!!!" }
    }

    private suspend fun get(): UserWithRole = UsernameContext.currentUsername().awaitSingleOrNull()?.let { username ->
        userService.find(username = username)?.let { user ->
            UserWithRole(
                username = username,
                userRole = user.userRole,
            )
        } ?: error("No user found for username: $username")
    } ?: error("No username in UsernameContext (!?)")
}

data class UserWithRole(
    val username: String,
    val userRole: UserRole,
) {
    fun verifyAdminPrivilege(lazyMessage: (String) -> String) = check(userRole == ADMIN) {
        lazyMessage.invoke(username)
    }
}
