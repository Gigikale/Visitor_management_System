package com.example.visitor_ms_v_one.config

data class AuthenticatedUser(
    val id: Long,
    val email: String,
    val roles: List<String>
)