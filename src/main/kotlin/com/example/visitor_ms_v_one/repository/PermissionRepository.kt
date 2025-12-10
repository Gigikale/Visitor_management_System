package com.example.visitor_ms_v_one.repository

import com.example.visitor_ms_v_one.model.entity.Permission
import com.example.visitor_ms_v_one.repository.database.query.PermissionQuery
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
interface PermissionRepository {
    fun findAll(): List<Permission>
    fun findById(id: Long): Permission?
    fun findByName(name: String): Permission?
    fun findByModuleId(moduleId: Long): List<Permission>
    fun create(permission: Permission): Long
    fun update(permission: Permission): Boolean
    fun deleteById(id: Long): Boolean
}

@Repository
class PermissionRepositoryImpl : PermissionRepository {
    private val sql2o = com.example.visitor_ms_v_one.config.DatabaseConfig.sql2o

    override fun findAll(): List<Permission> {
        return sql2o?.open()?.createQuery(PermissionQuery.FIND_ALL)?.executeAndFetch(Permission::class.java) ?: emptyList()
    }

    override fun findById(id: Long): Permission? {
        return sql2o?.open()?.createQuery(PermissionQuery.FIND_BY_ID)
            ?.addParameter("id", id)
            ?.executeAndFetchFirst(Permission::class.java)
    }

    override fun findByName(name: String): Permission? {
        return sql2o?.open()?.createQuery(PermissionQuery.FIND_BY_NAME)
            ?.addParameter("name", name)
            ?.executeAndFetchFirst(Permission::class.java)
    }

    override fun findByModuleId(moduleId: Long): List<Permission> {
        return sql2o?.open()?.createQuery(PermissionQuery.FIND_BY_MODULE_ID)
            ?.addParameter("moduleId", moduleId)
            ?.executeAndFetch(Permission::class.java) ?: emptyList()
    }

    override fun create(permission: Permission): Long {
        return try {
            sql2o?.open()?.createQuery(PermissionQuery.INSERT, true)
                ?.addParameter("name", permission.name)
                ?.addParameter("description", permission.description)
                ?.addParameter("moduleId", permission.moduleId)
                ?.addParameter("isActive", permission.isActive)
                ?.executeUpdate()?.getKey(Long::class.java) ?: 0
        } catch (e: Exception) {
            throw RuntimeException("Failed to create permission: ${e.message}", e)
        }
    }

    override fun update(permission: Permission): Boolean {
        return try {
            sql2o?.open()
                ?.createQuery(PermissionQuery.UPDATE)
                ?.addParameter("name", permission.name)
                ?.addParameter("description", permission.description)
                ?.addParameter("moduleId", permission.moduleId)
                ?.addParameter("id", permission.id)
                ?.executeUpdate()
                ?.result
                ?.let { it > 0 } ?: false
        } catch (e: Exception) {
            false
        }
    }

    override fun deleteById(id: Long): Boolean {
        return try {
            sql2o?.open()
                ?.createQuery(PermissionQuery.SOFT_DELETE)
                ?.addParameter("id", id)
                ?.addParameter("updatedAt", Instant.now())
                ?.executeUpdate()
                ?.result
                ?.let { it > 0 } ?: false
        } catch (e: Exception) {
            false
        }
    }
}
