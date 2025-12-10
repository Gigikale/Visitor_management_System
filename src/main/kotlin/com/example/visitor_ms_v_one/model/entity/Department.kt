package com.example.visitor_ms_v_one.model.entity

data class Department(
    val id: Long = 0,
    val deptName: String,
    val deptCode: String,
    val isActive: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)
