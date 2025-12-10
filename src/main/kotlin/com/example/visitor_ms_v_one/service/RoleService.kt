package com.example.visitor_ms_v_one.service

import com.example.visitor_ms_v_one.model.entity.RoleEntity
import com.example.visitor_ms_v_one.model.request.CreateRoleRequest
import com.example.visitor_ms_v_one.model.request.UpdateRoleRequest
import com.example.visitor_ms_v_one.model.response.*
import com.example.visitor_ms_v_one.repository.RolePermissionRepository
import com.example.visitor_ms_v_one.repository.RoleRepository
import org.springframework.stereotype.Service


@Service
class RoleService(
    private val roleRepository: RoleRepository,
    private val rolePermissionRepository: RolePermissionRepository
) {

    fun getAllRoles(): BaseRolesResponse {
        println("Here")
        return try {
            val roles = roleRepository.findAll()
            val roleResponses = roles.map { role -> toRoleResponse(role) }

            BaseRolesResponse(
                code = 200,
                message = "Roles retrieved successfully",
                data = roleResponses
            )
        } catch (e: Exception) {
            BaseRolesResponse(500, "Failed to retrieve roles: ${e.message}", null)
        }
    }

    fun getRoleById(id: Long): BaseRoleResponse {
        return try {
            val role = roleRepository.findById(id)
            if (role != null) {
                BaseRoleResponse(
                    code = 200,
                    message = "Role retrieved successfully",
                    data = toRoleResponse(role)
                )
            } else {
                BaseRoleResponse(404, "Role not found", null)
            }
        } catch (e: Exception) {
            BaseRoleResponse(500, "Failed to retrieve role: ${e.message}", null)
        }
    }

    fun createRole(request: CreateRoleRequest): BaseRoleResponse {
        return try {

            roleRepository.findByName(request.name)?.let {
                return BaseRoleResponse(409, "Role name already exists", null)
            }

            val role = RoleEntity(
                name = request.name.trim(),
                description = request.description.trim(),
                isActive = true,
            )

            val roleId = roleRepository.create(role)
            val createdRole = roleRepository.findById(roleId)
            if (createdRole != null) {
                BaseRoleResponse(
                    code = 201,
                    message = "Role created successfully",
                    data = toRoleResponse(createdRole)
                )
            } else {
                BaseRoleResponse(201, "Role created successfully", null)
            }
        } catch (e: Exception) {
            BaseRoleResponse(500, "Failed to create role: ${e.message}", null)
        }
    }

    // Update role - returns BaseRoleResponse
    fun updateRole(id: Long, request: UpdateRoleRequest): BaseRoleResponse {
        return try {
            val existingRole = roleRepository.findById(id)
                ?: return BaseRoleResponse(404, "Role not found", null)

            // Check if new role name is taken by another role
            if (request.name != existingRole.name) {
                roleRepository.findByName(request.name)?.let {
                    return BaseRoleResponse(409, "Role name already taken", null)
                }
            }

            val updatedRole = existingRole.copy(
                name = request.name.trim(),
                description = request.description.trim()
            )

            val success = roleRepository.update(updatedRole)
            if (success) {
                // Get the updated role to return in response
                val role = roleRepository.findById(id)
                BaseRoleResponse(
                    code = 200,
                    message = "Role updated successfully",
                    data = role?.let { toRoleResponse(it) }
                )
            } else {
                BaseRoleResponse(500, "Failed to update role", null)
            }
        } catch (e: Exception) {
            BaseRoleResponse(500, "Failed to update role: ${e.message}", null)
        }
    }

    // Delete role - returns BaseRoleSimpleResponse
    fun deleteRole(id: Long): BaseRoleSimpleResponse {
        return try {
            val success = roleRepository.deleteById(id)
            if (success) {
                BaseRoleSimpleResponse(200, "Role deleted successfully")
            } else {
                BaseRoleSimpleResponse(404, "Role not found")
            }
        } catch (e: Exception) {
            BaseRoleSimpleResponse(500, "Failed to delete role: ${e.message}")
        }
    }

    // Get role permissions - returns BaseRolePermissionsResponse
    fun getRolePermissions(roleId: Long): BaseRolePermissionsResponse {
        return try {
            val rolePermissions = rolePermissionRepository.findByRoleId(roleId)
            val rolePermissionResponses = rolePermissions.map { rp ->
                RolePermissionResponse(
                    id = rp.id,
                    roleId = rp.roleId,
                    permissionName = rp.permissionName,
                    permissionId = rp.permissionId,
                )
            }

            BaseRolePermissionsResponse(
                code = 200,
                message = "Role permissions retrieved successfully",
                data = rolePermissionResponses
            )
        } catch (e: Exception) {
            BaseRolePermissionsResponse(500, "Failed to retrieve role permissions: ${e.message}", null)
        }
    }

    // Assign permission to role - returns BaseRoleSimpleResponse
    fun assignPermissionToRole(roleId: Long, permissionId: Long): BaseRoleSimpleResponse {
        return try {
            val exists = rolePermissionRepository.existsByRoleAndPermissionId(roleId, permissionId)
            if (exists) {
                return BaseRoleSimpleResponse(409, "Permission already assigned to role")
            }

            val rolePermission = com.example.visitor_ms_v_one.model.entity.RolePermission(
                roleId = roleId,
                permissionId = permissionId,
            )

            val id = rolePermissionRepository.create(rolePermission)
            BaseRoleSimpleResponse(201, "Permission assigned to role successfully")
        } catch (e: Exception) {
            BaseRoleSimpleResponse(500, "Failed to assign permission: ${e.message}")
        }
    }

    // Remove permission from role - returns BaseRoleSimpleResponse
    fun removePermissionFromRole(roleId: Long, permissionId: Long): BaseRoleSimpleResponse {
        return try {
            val success = rolePermissionRepository.deleteByRoleAndPermissionId(roleId, permissionId)
            if (success) {
                BaseRoleSimpleResponse(200, "Permission removed from role successfully")
            } else {
                BaseRoleSimpleResponse(404, "Permission assignment not found")
            }
        } catch (e: Exception) {
            BaseRoleSimpleResponse(500, "Failed to remove permission: ${e.message}")
        }
    }

    // Helper method to convert RoleEntity to RoleResponse
    private fun toRoleResponse(role: RoleEntity): RoleResponse {
        return RoleResponse(
            id = role.id,
            name = role.name,
            description = role.description,
            isActive = role.isActive,
        )
    }
}
