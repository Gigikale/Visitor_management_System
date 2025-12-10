package com.example.visitor_ms_v_one.model.response

data class LoginResponse(
    val token: String,
    val user: LoginUserResponse
)
data class LoginUserResponse (
    val id: Int,
    val username: String,
    val email: String,
    val role: Long,
    val firstName:String,
    val lastName: String,
)
data class BaseLoginResponse (
    val code: Int,
    val message: String,
    val data: LoginResponse?,
)