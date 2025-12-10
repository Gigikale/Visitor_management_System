package com.example.visitor_ms_v_one.model.request

import jakarta.validation.constraints.NotEmpty

data class RegisterRequest(
    val firstName: String,
    val lastName:String,
    val username: String,
    val password: String,
    val email: String,
    val role: Long,
)

data class LoginRequest(
    @get: NotEmpty (message = "Username is required")
    val username: String,
    @get: NotEmpty (message = "Password is required")
    val password: String
)

data class CreateUserRequest (
    val firstName: String,
    val lastName: String,
    val email: String,
    val password: String,
    val role: Long,
    val username: String
)

data class UpdateUserRequest (
    val firstName: String,
    val lastName: String,
    val email: String,
    val password: String,
    val role: Long,
    val username: String
)
