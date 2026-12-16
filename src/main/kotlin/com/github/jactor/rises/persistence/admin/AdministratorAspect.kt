package com.github.jactor.rises.persistence.admin

import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.springframework.stereotype.Component
import reactor.core.publisher.Mono
import kotlin.coroutines.Continuation
import kotlin.coroutines.intrinsics.COROUTINE_SUSPENDED
import kotlin.coroutines.startCoroutine

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class Administrator

@Aspect
@Component
class AdministratorAspect(private val userRoleContext: UserRoleContext) {
    @Around("@annotation(Administrator)")
    fun doAccessCheck(joinPoint: ProceedingJoinPoint): Any? {
        @Suppress("UNCHECKED_CAST") val continuation = joinPoint.args.lastOrNull() as? Continuation<Any?>
            ?: error("Administrator advice can only intercept suspend functions")

        suspend {
            userRoleContext.requireAdministrator()
            when (val result = joinPoint.proceed()) {
                is Mono<*> -> result.awaitSingleOrNull()
                else -> result
            }
        }.startCoroutine(
            object : Continuation<Any?> {
                override val context = continuation.context

                override fun resumeWith(result: Result<Any?>) {
                    result.fold(
                        onSuccess = { value ->
                            if (value !== COROUTINE_SUSPENDED) {
                                continuation.resumeWith(Result.success(value))
                            }
                        },
                        onFailure = { error ->
                            continuation.resumeWith(Result.failure(error))
                        },
                    )
                }
            },
        )

        return COROUTINE_SUSPENDED
    }
}
