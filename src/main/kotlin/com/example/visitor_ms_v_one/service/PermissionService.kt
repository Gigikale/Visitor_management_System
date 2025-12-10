package com.example.visitor_ms_v_one.service

import com.example.visitor_ms_v_one.model.response.*
import com.example.visitor_ms_v_one.repository.PermissionRepository
import com.example.visitor_ms_v_one.repository.RolePermissionRepository
import com.example.visitor_ms_v_one.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class PermissionService(
    private val rolePermissionRepository: RolePermissionRepository,
    private val permissionRepository: PermissionRepository,
    private val userRepository: UserRepository
) {

    // Internal method for permission checking (not exposed via controller)
    fun hasPermission(roleId: Long, permissionName: String): Boolean {
        val permission = permissionRepository.findByName(permissionName) ?: return false
        return rolePermissionRepository.existsByRoleAndPermissionId(roleId, permission.id)
    }

    // Internal method for getting user permissions (not exposed via controller)
//    fun getUserPermissions(roleId: Long): List<String> {
//        val rolePermissions = rolePermissionRepository.findByRoleId(roleId)
//        return rolePermissions.mapNotNull { it.permissionName }.filter { it.isNotBlank() }
//    }

    // Internal method for module access checking (not exposed via controller)
    fun canAccessModule(roleId: Long, moduleName: String): Boolean {
        val permissions = permissionRepository.findAll()
        val modulePermissions = permissions.filter { it.moduleName == moduleName }
        return modulePermissions.any { permission ->
            rolePermissionRepository.existsByRoleAndPermissionId(roleId, permission.id)
        }
    }

    // Get all permissions - returns BasePermissionsResponse
    fun getAllPermissions(): BasePermissionsResponse {
        return try {
            val permissions = permissionRepository.findAll()
            val permissionResponses = permissions.map { toPermissionResponse(it) }
            BasePermissionsResponse(
                code = 200,
                message = "Permissions retrieved successfully",
                data = permissionResponses
            )
        } catch (e: Exception) {
            BasePermissionsResponse(500, "Failed to retrieve permissions: ${e.message}", null)
        }
    }

    // Get permissions by module - returns BasePermissionsResponse
    fun getPermissionsByModule(moduleId: Long): BasePermissionsResponse {
        return try {
            val permissions = permissionRepository.findByModuleId(moduleId)
            val permissionResponses = permissions.map { toPermissionResponse(it) }
            BasePermissionsResponse(
                code = 200,
                message = "Module permissions retrieved successfully",
                data = permissionResponses
            )
        } catch (e: Exception) {
            BasePermissionsResponse(500, "Failed to retrieve module permissions: ${e.message}", null)
        }
    }

    // Get user permissions - returns BaseUserPermissionsResponse
    fun getUserPermissions(userId: Long): BaseUserPermissionsResponse {
        return try {
            val user = userRepository.findById(userId) ?: return BaseUserPermissionsResponse(404, "User not found", null)

            val rolePermissions = rolePermissionRepository.findByRoleId(user.roleId)
            val userPermissionResponses = rolePermissions.map { rp ->
                UserPermissionResponse(
                    permissionName = rp.permissionName ?: "",
                    moduleName = rp.moduleName
                )
            }
            BaseUserPermissionsResponse(
                code = 200,
                message = "User permissions retrieved successfully",
                data = userPermissionResponses
            )
        } catch (e: Exception) {
            BaseUserPermissionsResponse(500, "Failed to retrieve user permissions: ${e.message}", null)
        }
    }

    // Check user permission - returns BasePermissionCheckResponse
    fun checkUserPermission(userId: Long, permissionName: String): BasePermissionCheckResponse {
        return try {
            val user = userRepository.findById(userId) ?: return BasePermissionCheckResponse(404, "User not found", null)

            val hasPermission = hasPermission(user.roleId, permissionName)
            val permissionCheckResponse = PermissionCheckResponse(
                hasPermission = hasPermission,
                permission = permissionName,
                userId = userId
            )
            BasePermissionCheckResponse(
                code = 200,
                message = "Permission check completed",
                data = permissionCheckResponse
            )
        } catch (e: Exception) {
            BasePermissionCheckResponse(500, "Failed to check permission: ${e.message}", null)
        }
    }

    // Get permission by ID - returns BasePermissionResponse
    fun getPermissionById(id: Long): BasePermissionResponse {
        return try {
            val permission = permissionRepository.findById(id)
            if (permission != null) {
                BasePermissionResponse(
                    code = 200,
                    message = "Permission retrieved successfully",
                    data = toPermissionResponse(permission)
                )
            } else {
                BasePermissionResponse(404, "Permission not found", null)
            }
        } catch (e: Exception) {
            BasePermissionResponse(500, "Failed to retrieve permission: ${e.message}", null)
        }
    }

    // Helper method to convert Permission entity to PermissionResponse
    private fun toPermissionResponse(permission: com.example.visitor_ms_v_one.model.entity.Permission): PermissionResponse {
        return PermissionResponse(
            id = permission.id,
            name = permission.name,
            description = permission.description,
            moduleId = permission.moduleId,
            moduleName = permission.moduleName,
            isActive = permission.isActive,
            createdAt = permission.createdAt,
            updatedAt = permission.updatedAt
        )
    }
}