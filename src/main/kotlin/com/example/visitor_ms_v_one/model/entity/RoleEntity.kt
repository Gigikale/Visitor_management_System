package com.example.visitor_ms_v_one.model.entity

data class RoleEntity(
    val id: Long = 0,
    val name: String,
    val description: String,
    val isActive: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

