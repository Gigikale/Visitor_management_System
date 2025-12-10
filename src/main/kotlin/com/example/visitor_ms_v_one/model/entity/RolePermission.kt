package com.example.visitor_ms_v_one.model.entity


data class RolePermission(
    val id: Long = 0,
    val roleId: Long,
    val permissionId: Long,
    val createdAt: String? = null
)

 data class PermissionDetails (
     val id: Long = 0,
     val roleId: Long,
     val permissionId: Long,
     val moduleName: String,
     val permissionName: String,
     val permissionDescription: String,
     val createdAt: String? = null

 )
