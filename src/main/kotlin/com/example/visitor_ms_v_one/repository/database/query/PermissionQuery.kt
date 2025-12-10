package com.example.visitor_ms_v_one.repository.database.query

object PermissionQuery {
    const val FIND_ALL = """
        SELECT 
            p.id,
            p.name,
            p.description,
            p.module_id as moduleId,
            p.is_active as isActive,
            p.created_at as createdAt,
            p.updated_at as updatedAt,
            m.name as moduleName
        FROM permissions p
        JOIN modules m ON p.module_id = m.id
        WHERE p.is_active = true
        ORDER BY m.name, p.name
    """

    const val FIND_BY_ID = """
        SELECT 
            p.id,
            p.name,
            p.description,
            p.module_id as moduleId,
            p.is_active as isActive,
            p.created_at as createdAt,
            p.updated_at as updatedAt,
            m.name as moduleName
        FROM permissions p
        JOIN modules m ON p.module_id = m.id
        WHERE p.id = :id AND p.is_active = true
    """

    const val FIND_BY_NAME = """
        SELECT 
            p.id,
            p.name,
            p.description,
            p.module_id as moduleId,
            p.is_active as isActive,
            p.created_at as createdAt,
            p.updated_at as updatedAt,
            m.name as moduleName
        FROM permissions p
        JOIN modules m ON p.module_id = m.id
        WHERE p.name = :name AND p.is_active = true
    """

    const val FIND_BY_MODULE_ID = """
        SELECT 
            p.id,
            p.name,
            p.description,
            p.module_id as moduleId,
            p.is_active as isActive,
            p.created_at as createdAt,
            p.updated_at as updatedAt,
            m.name as moduleName
        FROM permissions p
        JOIN modules m ON p.module_id = m.id
        WHERE p.module_id = :moduleId AND p.is_active = true
        ORDER BY p.name
    """

    const val INSERT = """
        INSERT INTO permissions (name, description, module_id, is_active, created_at, updated_at) 
        VALUES (:name, :description, :moduleId, :isActive, NOW(), NOW())
    """

    const val UPDATE = """
        UPDATE permissions 
        SET name = :name,
            description = :description,
            module_id = :moduleId,
            updated_at = NOW()
        WHERE id = :id
    """

    const val SOFT_DELETE = """
        UPDATE permissions 
        SET is_active = false,
            updated_at = NOW()
        WHERE id = :id
    """
}