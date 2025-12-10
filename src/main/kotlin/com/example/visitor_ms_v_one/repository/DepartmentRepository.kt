package com.example.visitor_ms_v_one.repository

import com.example.visitor_ms_v_one.model.entity.Department
import com.example.visitor_ms_v_one.repository.database.query.DepartmentQuery
import org.springframework.stereotype.Repository

@Repository
interface DepartmentRepository {
    fun create(department: Department): Long
    fun findAll(): List<Department>
    fun findById(id: Long): Department?
    fun findByDeptCode(deptCode: String): Department?
    fun findByDeptName(deptName: String): Department?
    fun update(department: Department): Boolean
    fun deleteById(id: Long): Boolean
    fun findAllActive(): List<Department>
}

@Repository
class DepartmentRepositoryImpl : DepartmentRepository {
    private val sql2o = com.example.visitor_ms_v_one.config.DatabaseConfig.sql2o

    override fun create(department: Department): Long {
        return try {
            println("=== DEPARTMENT CREATE DEBUG ===")
            println("Department: $department")

            sql2o?.open()?.createQuery(DepartmentQuery.INSERT, true)
                ?.addParameter("deptName", department.deptName)
                ?.addParameter("deptCode", department.deptCode)
                ?.addParameter("isActive", department.isActive)
                ?.executeUpdate()?.getKey(Long::class.java) ?: 0
        } catch (e: Exception) {
            println("=== DEPARTMENT CREATE ERROR ===")
            println("Error: ${e.message}")
            e.printStackTrace()
            throw RuntimeException("Failed to create department: ${e.message}", e)
        }
    }

    override fun findAll(): List<Department> {
        return sql2o?.open()?.createQuery(DepartmentQuery.FIND_ALL)?.executeAndFetch(Department::class.java) ?: emptyList()
    }

    override fun findById(id: Long): Department? {
        return sql2o?.open()?.createQuery(DepartmentQuery.FIND_BY_ID)
            ?.addParameter("id", id)
            ?.executeAndFetchFirst(Department::class.java)
    }

    override fun findByDeptCode(deptCode: String): Department? {
        return sql2o?.open()?.createQuery(DepartmentQuery.FIND_BY_DEPT_CODE)
            ?.addParameter("deptCode", deptCode)
            ?.executeAndFetchFirst(Department::class.java)
    }

    override fun findByDeptName(deptName: String): Department? {
        return sql2o?.open()?.createQuery(DepartmentQuery.FIND_BY_DEPT_NAME)
            ?.addParameter("deptName", deptName)
            ?.executeAndFetchFirst(Department::class.java)
    }

    override fun update(department: Department): Boolean {
        return try {
            sql2o?.open()
                ?.createQuery(DepartmentQuery.UPDATE)
                ?.addParameter("deptName", department.deptName)
                ?.addParameter("deptCode", department.deptCode)
                ?.addParameter("isActive", department.isActive)
                ?.addParameter("id", department.id)
                ?.executeUpdate()
                ?.result
                ?.let { it > 0 } ?: false
        } catch (e: Exception) {
            println("=== DEPARTMENT UPDATE ERROR ===")
            println("Error: ${e.message}")
            false
        }
    }

    override fun deleteById(id: Long): Boolean {
        return sql2o?.open()
            ?.createQuery(DepartmentQuery.DELETE_BY_ID)
            ?.addParameter("id", id)
            ?.executeUpdate()
            ?.result
            ?.let { it > 0 } ?: false
    }

    override fun findAllActive(): List<Department> {
        return sql2o?.open()?.createQuery(DepartmentQuery.FIND_ALL_ACTIVE)?.executeAndFetch(Department::class.java) ?: emptyList()
    }
}
