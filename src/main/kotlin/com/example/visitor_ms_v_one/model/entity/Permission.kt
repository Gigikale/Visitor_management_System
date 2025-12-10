package com.example.visitor_ms_v_one.model.entity

data class Permission(
    val id: Long = 0,
    val name: String,
    val description: String,
    val moduleId: Long,
    val moduleName: String? = null,
    val isActive: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)
