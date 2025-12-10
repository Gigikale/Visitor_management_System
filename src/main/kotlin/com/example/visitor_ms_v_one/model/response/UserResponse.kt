package com.example.visitor_ms_v_one.model.response

data class UserResponse(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val email: String,
    val role: Long,
    val username: String
)

data class AuthUserResponse (
    val id: Long,
    val firstName: String,
    val lastName: String,
    val email: String,
    val role: Long,
    val username: String
)

data class BaseUserResponse(
    val code: Int,
    val message: String,
    val data: UserResponse?
)

data class BaseUsersResponse(
    val code: Int,
    val message: String,
    val data: List<UserResponse>?
)
