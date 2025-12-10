package com.example.visitor_ms_v_one.repository.database.query

object UserQuery {
    const val INSERT = """
        INSERT INTO users (
            first_name, last_name, email, password_hash, role_id, username, 
            created_at, updated_at, current_status, current_visitor_count, 
            next_available_time, max_visitors
        ) 
        VALUES (
            :firstName, :lastName, :email, :passwordHash, :roleId, :username, 
            NOW(), NOW(), :currentStatus, :currentVisitorCount, 
            :nextAvailableTime, :maxVisitors
        )
    """

    const val READ = """
        SELECT 
            id,
            first_name as firstName,
            last_name as lastName, 
            email,
            password_hash as passwordHash,
            role_id as roleId,
            username,
            created_at as createdAt,
            updated_at as updatedAt,
            current_status as currentStatus,
            current_visitor_count as currentVisitorCount,
            next_available_time as nextAvailableTime,
            max_visitors as maxVisitors
        FROM users 
        ORDER BY id DESC
    """

    const val FIND_BY_USERNAME = """
        SELECT 
            id,
            first_name as firstName,
            last_name as lastName,
            email,
            password_hash as passwordHash,
            role_id as roleId,
            username,
            created_at as createdAt,
            updated_at as updatedAt,
            current_status as currentStatus,
            current_visitor_count as currentVisitorCount,
            next_available_time as nextAvailableTime,
            max_visitors as maxVisitors
        FROM users 
        WHERE username = :username
    """

    const val FIND_BY_EMAIL = """
        SELECT 
            id,
            first_name as firstName,
            last_name as lastName,
            email,
            password_hash as passwordHash,
            role_id as roleId,
            username,
            created_at as createdAt,
            updated_at as updatedAt,
            current_status as currentStatus,
            current_visitor_count as currentVisitorCount,
            next_available_time as nextAvailableTime,
            max_visitors as maxVisitors
        FROM users 
        WHERE email = :email
    """

    const val FIND_ALL = """
        SELECT 
            id,
            first_name as firstName,
            last_name as lastName,
            email,
            password_hash as passwordHash,
            role_id as roleId,
            username,
            created_at as createdAt,
            updated_at as updatedAt,
            current_status as currentStatus,
            current_visitor_count as currentVisitorCount,
            next_available_time as nextAvailableTime,
            max_visitors as maxVisitors
        FROM users 
        ORDER BY id DESC
    """

    const val FIND_BY_ID = """
        SELECT 
            id,
            first_name as firstName,
            last_name as lastName,
            email,
            password_hash as passwordHash,
            role_id as roleId,
            username,
            created_at as createdAt,
            updated_at as updatedAt,
            current_status as currentStatus,
            current_visitor_count as currentVisitorCount,
            next_available_time as nextAvailableTime,
            max_visitors as maxVisitors
        FROM users 
        WHERE id = :id
    """

    const val UPDATE = """
        UPDATE users 
        SET 
            first_name = :firstName,
            last_name = :lastName,
            email = :email,
            password_hash = :passwordHash,
            role_id = :roleId,
            username = :username,
            updated_at = NOW(),
            current_status = :currentStatus,
            current_visitor_count = :currentVisitorCount,
            next_available_time = :nextAvailableTime,
            max_visitors = :maxVisitors
        WHERE id = :id
    """

    const val DELETE_BY_ID = """
        DELETE FROM users WHERE id = :id
    """

    // Additional queries for user status management
    const val UPDATE_USER_STATUS = """
        UPDATE users 
        SET 
            current_status = :currentStatus,
            updated_at = NOW()
        WHERE id = :id
    """

    const val UPDATE_VISITOR_COUNT = """
        UPDATE users 
        SET 
            current_visitor_count = :currentVisitorCount,
            updated_at = NOW()
        WHERE id = :id
    """

    const val UPDATE_NEXT_AVAILABLE_TIME = """
        UPDATE users 
        SET 
            next_available_time = :nextAvailableTime,
            updated_at = NOW()
        WHERE id = :id
    """

    const val FIND_BY_ROLE_ID = """
        SELECT 
            id,
            first_name as firstName,
            last_name as lastName,
            email,
            password_hash as passwordHash,
            role_id as roleId,
            username,
            created_at as createdAt,
            updated_at as updatedAt,
            current_status as currentStatus,
            current_visitor_count as currentVisitorCount,
            next_available_time as nextAvailableTime,
            max_visitors as maxVisitors
        FROM users 
        WHERE role_id = :roleId
        ORDER BY id DESC
    """

    const val FIND_ACTIVE_HOSTS = """
        SELECT 
            id,
            first_name as firstName,
            last_name as lastName,
            email,
            password_hash as passwordHash,
            role_id as roleId,
            username,
            created_at as createdAt,
            updated_at as updatedAt,
            current_status as currentStatus,
            current_visitor_count as currentVisitorCount,
            next_available_time as nextAvailableTime,
            max_visitors as maxVisitors
        FROM users 
        WHERE current_status = 'AVAILABLE' 
        AND current_visitor_count < max_visitors
        ORDER BY next_available_time ASC, id DESC
    """
}