package com.example.visitor_ms_v_one.repository.database.query

object RolePermissionQuery {
    const val FIND_BY_ROLE_ID = """
        SELECT 
            rp.id,
            rp.role_id as roleId,
            rp.permission_id as permissionId,
            rp.created_at as createdAt,
            p.name as permissionName,
            p.description as permissionDescription,
            m.name as moduleName
        FROM role_permissions rp
        JOIN permissions p ON rp.permission_id = p.id
        LEFT JOIN modules m ON p.module_id = m.id
        WHERE rp.role_id = :roleId AND p.is_active = true
        ORDER BY m.name, p.name
    """

    const val FIND_BY_PERMISSION_ID = """
        SELECT 
            rp.id,
            rp.role_id as roleId,
            rp.permission_id as permissionId,
            rp.created_at as createdAt,
            r.name as roleName
        FROM role_permissions rp
        JOIN roles r ON rp.role_id = r.id
        WHERE rp.permission_id = :permissionId
        ORDER BY r.name
    """

    const val EXISTS_BY_ROLE_AND_PERMISSION = """
        SELECT COUNT(*) 
        FROM role_permissions 
        WHERE role_id = :roleId AND permission_id = :permissionId
    """

    const val INSERT = """
        INSERT INTO role_permissions (role_id, permission_id, created_at) 
        VALUES (:roleId, :permissionId, NOW())
    """

    const val DELETE_BY_ROLE_AND_PERMISSION = """
        DELETE FROM role_permissions 
        WHERE role_id = :roleId AND permission_id = :permissionId
    """

    const val DELETE_BY_ROLE = """
        DELETE FROM role_permissions 
        WHERE role_id = :roleId
    """

    // Additional useful queries
    const val FIND_BY_ROLE_AND_PERMISSION = """
        SELECT 
            rp.id,
            rp.role_id as roleId,
            rp.permission_id as permissionId,
            rp.created_at as createdAt,
            p.name as permissionName,
            m.name as moduleName
        FROM role_permissions rp
        JOIN permissions p ON rp.permission_id = p.id
        LEFT JOIN modules m ON p.module_id = m.id
        WHERE rp.role_id = :roleId AND rp.permission_id = :permissionId
    """

    const val FIND_ROLES_WITH_PERMISSION = """
        SELECT 
            r.id as roleId,
            r.name as roleName,
            r.description as roleDescription
        FROM roles r
        JOIN role_permissions rp ON r.id = rp.role_id
        WHERE rp.permission_id = :permissionId AND r.is_active = true
        ORDER BY r.name
    """
}