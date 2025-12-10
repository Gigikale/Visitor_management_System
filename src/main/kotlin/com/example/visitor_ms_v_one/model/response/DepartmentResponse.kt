package com.example.visitor_ms_v_one.model.response

data class DepartmentResponse(
    val id: Long,
    val deptName: String,
    val deptCode: String,
    val isActive: Boolean
)

data class BaseDepartmentResponse(
    val code: Int,
    val message: String,
    val data: DepartmentResponse?
)

// For multiple departments responses
data class BaseDepartmentsResponse(
    val code: Int,
    val message: String,
    val data: List<DepartmentResponse>?
)

// For simple success responses (no data needed)
data class BaseDepartmentSimpleResponse(
    val code: Int,
    val message: String
)
