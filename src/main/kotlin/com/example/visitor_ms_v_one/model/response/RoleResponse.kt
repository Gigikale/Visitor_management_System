package com.example.visitor_ms_v_one.model.response

data class RoleResponse(
    val id: Long,
    val name: String,
    val description: String,
    val isActive: Boolean,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

// For single role responses
data class BaseRoleResponse(
    val code: Int,
    val message: String,
    val data: RoleResponse?
)

// For multiple roles responses
data class BaseRolesResponse(
    val code: Int,
    val message: String,
    val data: List<RoleResponse>?
)

// For role permissions responses
data class RolePermissionResponse(
    val id: Long,
    val roleId: Long,
    val permissionId: Long,
    val permissionName: String?,
    val createdAt: String? = null
)

data class BaseRolePermissionsResponse(
    val code: Int,
    val message: String,
    val data: List<RolePermissionResponse>?
)

// For simple success responses (no data needed)
data class BaseRoleSimpleResponse(
    val code: Int,
    val message: String
)