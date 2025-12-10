package com.example.visitor_ms_v_one.repository

import com.example.visitor_ms_v_one.model.entity.PermissionDetails
import com.example.visitor_ms_v_one.model.entity.RolePermission
import com.example.visitor_ms_v_one.repository.database.query.RolePermissionQuery
import org.springframework.stereotype.Repository

@Repository
interface RolePermissionRepository {
    fun findByRoleId(roleId: Long): List<PermissionDetails>
    fun findByPermissionId(permissionId: Long): List<RolePermission>
    fun existsByRoleAndPermissionId(roleId: Long, permissionId: Long): Boolean
    fun create(rolePermission: RolePermission): Long
    fun deleteByRoleAndPermissionId(roleId: Long, permissionId: Long): Boolean
    fun deleteByRole(roleId: Long): Boolean
}

@Repository
class RolePermissionRepositoryImpl : RolePermissionRepository {
    private val sql2o = com.example.visitor_ms_v_one.config.DatabaseConfig.sql2o

    override fun findByRoleId(roleId: Long): List<PermissionDetails> {
        return sql2o?.open()?.createQuery(RolePermissionQuery.FIND_BY_ROLE_ID)
            ?.addParameter("roleId", roleId)
            ?.executeAndFetch(PermissionDetails::class.java) ?: emptyList()
    }

    override fun findByPermissionId(permissionId: Long): List<RolePermission> {
        return sql2o?.open()?.createQuery(RolePermissionQuery.FIND_BY_PERMISSION_ID)
            ?.addParameter("permissionId", permissionId)
            ?.executeAndFetch(RolePermission::class.java) ?: emptyList()
    }

    override fun existsByRoleAndPermissionId(roleId: Long, permissionId: Long): Boolean {
        return sql2o?.open()?.createQuery(RolePermissionQuery.EXISTS_BY_ROLE_AND_PERMISSION)
            ?.addParameter("roleId", roleId)
            ?.addParameter("permissionId", permissionId)
            ?.executeScalar(Long::class.java)
            ?.let { it > 0 } ?: false
    }

    override fun create(rolePermission: RolePermission): Long {
        return try {
            sql2o?.open()?.createQuery(RolePermissionQuery.INSERT, true)
                ?.addParameter("roleId", rolePermission.roleId)
                ?.addParameter("permissionId", rolePermission.permissionId)
                ?.executeUpdate()?.getKey(Long::class.java) ?: 0
        } catch (e: Exception) {
            throw RuntimeException("Failed to create role permission: ${e.message}", e)
        }
    }

    override fun deleteByRoleAndPermissionId(roleId: Long, permissionId: Long): Boolean {
        return try {
            sql2o?.open()
                ?.createQuery(RolePermissionQuery.DELETE_BY_ROLE_AND_PERMISSION)
                ?.addParameter("roleId", roleId)
                ?.addParameter("permissionId", permissionId)
                ?.executeUpdate()
                ?.result
                ?.let { it > 0 } ?: false
        } catch (e: Exception) {
            false
        }
    }

    override fun deleteByRole(roleId: Long): Boolean {
        return try {
            sql2o?.open()
                ?.createQuery(RolePermissionQuery.DELETE_BY_ROLE)
                ?.addParameter("roleId", roleId)
                ?.executeUpdate()
                ?.result
                ?.let { it > 0 } ?: false
        } catch (e: Exception) {
            false
        }
    }
}