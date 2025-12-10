package com.example.visitor_ms_v_one.model.response

data class PermissionResponse(
    val id: Long,
    val name: String,
    val description: String,
    val moduleId: Long,
    val moduleName: String?,
    val isActive: Boolean,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class UserPermissionResponse(
    val permissionName: String,
    val moduleName: String?
)

data class PermissionCheckResponse(
    val hasPermission: Boolean,
    val permission: String,
    val userId: Long
)

// For single permission responses
data class BasePermissionResponse(
    val code: Int,
    val message: String,
    val data: PermissionResponse?
)

// For multiple permissions responses
data class BasePermissionsResponse(
    val code: Int,
    val message: String,
    val data: List<PermissionResponse>?
)

// For user permissions responses
data class BaseUserPermissionsResponse(
    val code: Int,
    val message: String,
    val data: List<UserPermissionResponse>?
)

// For permission check responses
data class BasePermissionCheckResponse(
    val code: Int,
    val message: String,
    val data: PermissionCheckResponse?
)

// For simple success responses (no data needed)
data class BasePermissionSimpleResponse(
    val code: Int,
    val message: String
)