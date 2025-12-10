package com.example.visitor_ms_v_one.config

object UserContext {
    private val threadLocal = ThreadLocal<AuthenticatedUser>()

    fun set(user: AuthenticatedUser) = threadLocal.set(user)
    fun get(): AuthenticatedUser = threadLocal.get()
        ?: throw IllegalStateException("No authenticated user in context")
    fun clear() = threadLocal.remove()

    fun currentUserId(): Long = get().id
    fun currentUserRoles(): List<String> = get().roles
}