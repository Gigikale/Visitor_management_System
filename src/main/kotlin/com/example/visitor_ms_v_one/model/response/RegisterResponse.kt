package com.example.visitor_ms_v_one.model.response

data class RegisterResponse (
    val id: Int,
    val firstName: String,
    val lastName: String,
    val username: String,
    val email: String,
    val role: Long,
    val token: String,
    )

//data class RegisterUserResponse (
//    val id: Int,
//    val username: String,
//    val email: String,
//    val role: String,
//    val firstName:String,
//    val lastName: String,
//)

data class BaseRegisterResponse (
    val code: Int,
    val message: String,
    val data: RegisterResponse?,
)
