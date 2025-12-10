package com.example.visitor_ms_v_one.repository.database.query

object DepartmentQuery {
    const val INSERT = """
        INSERT INTO departments (dept_name, dept_code, is_active, created_at, updated_at) 
        VALUES (:deptName, :deptCode, :isActive, NOW(), NOW())
    """

    const val FIND_ALL = """
        SELECT 
            id,
            dept_name as deptName,
            dept_code as deptCode,
            is_active as isActive,
            created_at as createdAt,
            updated_at as updatedAt
        FROM departments 
        ORDER BY dept_name ASC
    """

    const val FIND_ALL_ACTIVE = """
        SELECT 
            id,
            dept_name as deptName,
            dept_code as deptCode,
            is_active as isActive,
            created_at as createdAt,
            updated_at as updatedAt
        FROM departments 
        WHERE is_active = true
        ORDER BY dept_name ASC
    """

    const val FIND_BY_ID = """
        SELECT 
            id,
            dept_name as deptName,
            dept_code as deptCode,
            is_active as isActive,
            created_at as createdAt,
            updated_at as updatedAt
        FROM departments 
        WHERE id = :id
    """

    const val FIND_BY_DEPT_CODE = """
        SELECT 
            id,
            dept_name as deptName,
            dept_code as deptCode,
            is_active as isActive,
            created_at as createdAt,
            updated_at as updatedAt
        FROM departments 
        WHERE dept_code = :deptCode
    """

    const val FIND_BY_DEPT_NAME = """
        SELECT 
            id,
            dept_name as deptName,
            dept_code as deptCode,
            is_active as isActive,
            created_at as createdAt,
            updated_at as updatedAt
        FROM departments 
        WHERE dept_name = :deptName
    """

    const val UPDATE = """
        UPDATE departments 
        SET dept_name = :deptName,
            dept_code = :deptCode,
            is_active = :isActive,
            updated_at = NOW()
        WHERE id = :id
    """

    const val DELETE_BY_ID = """
        DELETE FROM departments WHERE id = :id
    """
}
