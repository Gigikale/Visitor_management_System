package com.example.visitor_ms_v_one.repository

import com.example.visitor_ms_v_one.model.entity.Module
import com.example.visitor_ms_v_one.repository.database.query.ModuleQuery
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
interface ModuleRepository {
    fun findAll(): List<Module>
    fun findById(id: Long): Module?
    fun findByName(name: String): Module?
    fun create(module: Module): Long
    fun update(module: Module): Boolean
    fun deleteById(id: Long): Boolean
}

@Repository
class ModuleRepositoryImpl : ModuleRepository {
    private val sql2o = com.example.visitor_ms_v_one.config.DatabaseConfig.sql2o

    override fun findAll(): List<Module> {
        return sql2o?.open()?.createQuery(ModuleQuery.FIND_ALL)?.executeAndFetch(Module::class.java) ?: emptyList()
    }

    override fun findById(id: Long): Module? {
        return sql2o?.open()?.createQuery(ModuleQuery.FIND_BY_ID)
            ?.addParameter("id", id)
            ?.executeAndFetchFirst(Module::class.java)
    }

    override fun findByName(name: String): Module? {
        return sql2o?.open()?.createQuery(ModuleQuery.FIND_BY_NAME)
            ?.addParameter("name", name)
            ?.executeAndFetchFirst(Module::class.java)
    }

    override fun create(module: Module): Long {
        return try {
            sql2o?.open()?.createQuery(ModuleQuery.INSERT, true)
                ?.addParameter("name", module.name)
                ?.addParameter("description", module.description)
                ?.addParameter("isActive", module.isActive)
                ?.executeUpdate()?.getKey(Long::class.java) ?: 0
        } catch (e: Exception) {
            throw RuntimeException("Failed to create module: ${e.message}", e)
        }
    }

    override fun update(module: Module): Boolean {
        return try {
            sql2o?.open()
                ?.createQuery(ModuleQuery.UPDATE)
                ?.bind(module)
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
                ?.createQuery(ModuleQuery.SOFT_DELETE)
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