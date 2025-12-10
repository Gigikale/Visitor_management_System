package com.example.visitor_ms_v_one.repository

import com.example.visitor_ms_v_one.model.entity.RoleEntity
import com.example.visitor_ms_v_one.repository.database.query.RoleQuery
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
interface RoleRepository {
    fun findAll(): List<RoleEntity>
    fun findById(id: Long): RoleEntity?
    fun findByName(name: String): RoleEntity?
    fun create(role: RoleEntity): Long
    fun update(role: RoleEntity): Boolean
    fun deleteById(id: Long): Boolean
}

@Repository
class RoleRepositoryImpl : RoleRepository {
    private val sql2o = com.example.visitor_ms_v_one.config.DatabaseConfig.sql2o

    override fun findAll(): List<RoleEntity> {
        return sql2o?.open()?.createQuery(RoleQuery.FIND_ALL)?.executeAndFetch(RoleEntity::class.java) ?: emptyList()
    }

    override fun findById(id: Long): RoleEntity? {
        return sql2o?.open()?.createQuery(RoleQuery.FIND_BY_ID)
            ?.addParameter("id", id)
            ?.executeAndFetchFirst(RoleEntity::class.java)
    }

    override fun findByName(name: String): RoleEntity? {
        return sql2o?.open()?.createQuery(RoleQuery.FIND_BY_NAME)
            ?.addParameter("name", name)
            ?.executeAndFetchFirst(RoleEntity::class.java)
    }

    override fun create(role: RoleEntity): Long {
        return try {
            sql2o?.open()?.createQuery(RoleQuery.INSERT, true)
                ?.addParameter("name", role.name)
                ?.addParameter("description", role.description)
                ?.addParameter("isActive", role.isActive)
                ?.executeUpdate()?.getKey(Long::class.java) ?: 0
        } catch (e: Exception) {
            throw RuntimeException("Failed to create role: ${e.message}", e)
        }
    }

    override fun update(role: RoleEntity): Boolean {
        return try {
            sql2o?.open()
                ?.createQuery(RoleQuery.UPDATE)
                ?.addParameter("name", role.name)
                ?.addParameter("description", role.description)
                ?.addParameter("isActive", role.isActive)
                ?.addParameter("id", role.id)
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
                ?.createQuery(RoleQuery.SOFT_DELETE)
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