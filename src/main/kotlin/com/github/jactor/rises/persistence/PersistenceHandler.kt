package com.github.jactor.rises.persistence

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction
import org.springframework.stereotype.Component

typealias Persist<T> = suspend (T) -> T

interface PersistenceHandler {
    suspend fun <T> read(fetch: suspend () -> T): T = fetch.invoke()
    suspend fun <T> write(operation: suspend () -> T): T = operation.invoke()
    suspend fun <T : PersistentDao<*>> save(dao: T, persist: Persist<T>): T = persist.saveOrUpdate(
        dao,
        usernameProvider = DefaultUsernameProvider.usernameProvider,
    )
}

object DefaultUsernameProvider {
    var usernameProvider: UsernameProvider = object : UsernameProvider {
        override suspend fun fetchUsername(): String = "anonymous"
    }
}

suspend fun <T : PersistentDao<*>> Persist<T>.saveOrUpdate(
    dao: T,
    usernameProvider: UsernameProvider = ContextUsernameProvider(),
): T = usernameProvider.fetchUsername().let { username ->
    dao.persist(username = username)
    invoke(dao)
}

@Component
class PersistenceHandlerBean(private val usernameProvider: UsernameProvider) : PersistenceHandler {
    override suspend fun <T> read(fetch: suspend () -> T): T = suspendIoTransaction(readOnly = true) { fetch.invoke() }
    override suspend fun <T> write(operation: suspend () -> T): T = suspendIoTransaction {
        operation.invoke()
    }

    override suspend fun <T : PersistentDao<*>> save(dao: T, persist: Persist<T>): T = suspendIoTransaction {
        persist.saveOrUpdate(dao, usernameProvider)
    }

    private suspend fun <T> suspendIoTransaction(
        readOnly: Boolean? = null,
        runInTransaction: suspend () -> T,
    ): T = withContext(Dispatchers.IO) {
        readOnly?.let {
            suspendTransaction(readOnly = it) { runInTransaction.invoke() }
        } ?: suspendTransaction { runInTransaction.invoke() }
    }
}
