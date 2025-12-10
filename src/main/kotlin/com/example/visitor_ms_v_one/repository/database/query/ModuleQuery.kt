package com.example.visitor_ms_v_one.repository.database.query

object ModuleQuery {
    const val FIND_ALL = """
        SELECT 
            id,
            name,
            description,
            is_active as isActive,
            created_at as createdAt,
            updated_at as updatedAt
        FROM modules 
        WHERE is_active = true
        ORDER BY name ASC
    """

    const val FIND_BY_ID = """
        SELECT 
            id,
            name,
            description,
            is_active as isActive,
            created_at as createdAt,
            updated_at as updatedAt
        FROM modules 
        WHERE id = :id AND is_active = true
    """

    const val FIND_BY_NAME = """
        SELECT 
            id,
            name,
            description,
            is_active as isActive,
            created_at as createdAt,
            updated_at as updatedAt
        FROM modules 
        WHERE name = :name AND is_active = true
    """

    const val INSERT = """
        INSERT INTO modules (name, description, is_active, created_at, updated_at) 
        VALUES (:name, :description, :isActive, NOW(), NOW())
    """

    const val UPDATE = """
        UPDATE modules 
        SET name = :name,
            description = :description,
            updated_at = NOW()
        WHERE id = :id
    """

    const val SOFT_DELETE = """
        UPDATE modules 
        SET is_active = false,
            updated_at = NOW()
        WHERE id = :id
    """
}