package com.example.visitor_ms_v_one.repository.database.query

object VisitorQuery {
    const val INSERT = """
    INSERT INTO visitors (
    first_name, last_name, email, phone, company, id_number,
    id_type, purpose, host_id, check_in_time, check_out_time,
    status, notes, created_at, updated_at
    ) VALUES (
    :firstName, :lastName, :email, :phone, :company, :idNumber,
    :idType, :purpose, :hostId, :checkInTime, :checkOutTime,
    :status, :notes, NOW(), NOW()
    )
    """

    const val UPDATE = """
    UPDATE visitors
    SET first_name = :firstName,
    last_name = :lastName,
    email = :email,
    phone = :phone,
    company = :company,
    id_number = :idNumber,
    id_type = :idType,
    purpose = :purpose,
    host_id = :hostId,
    notes = :notes,
    updated_at = NOW()
    WHERE id = :id
    """

    const val DELETE_BY_ID = """
    DELETE FROM visitors WHERE id = :id
    """

    // =============================================
    // FIND QUERIES (BASIC - NO JOINS)
    // =============================================

    const val FIND_ALL = """
    SELECT
    id,
    first_name as firstName,
    last_name as lastName,
    email,
    phone,
    company,
    id_number as idNumber,
    id_type as idType,
    purpose,
    host_id as hostId,
    check_in_time as checkInTime,
    check_out_time as checkOutTime,
    status,
    notes,
    created_at as createdAt,
    updated_at as updatedAt
    FROM visitors
    ORDER BY check_in_time DESC
    """

    const val FIND_BY_ID = """
    SELECT
    id,
    first_name as firstName,
    last_name as lastName,
    email,
    phone,
    company,
    id_number as idNumber,
    id_type as idType,
    purpose,
    host_id as hostId,
    check_in_time as checkInTime,
    check_out_time as checkOutTime,
    status,
    notes,
    created_at as createdAt,
    updated_at as updatedAt
    FROM visitors
    WHERE id = :id
    """

    const val FIND_BY_HOST_ID = """
    SELECT
    id,
    first_name as firstName,
    last_name as lastName,
    email,
    phone,
    company,
    id_number as idNumber,
    id_type as idType,
    purpose,
    host_id as hostId,
    check_in_time as checkInTime,
    check_out_time as checkOutTime,
    status,
    notes,
    created_at as createdAt,
    updated_at as updatedAt
    FROM visitors
    WHERE host_id = :hostId
    ORDER BY check_in_time DESC
    """

    // =============================================
    // FIND QUERIES WITH HOST JOINS (FOR RESPONSES)
    // =============================================

    const val FIND_ALL_WITH_HOST = """
    SELECT
    v.id,
    v.first_name as firstName,
    v.last_name as lastName,
    v.email,
    v.phone,
    v.company,
    v.id_number as idNumber,
    v.id_type as idType,
    v.purpose,
    v.host_id as hostId,
    v.check_in_time as checkInTime,
    v.check_out_time as checkOutTime,
    v.status,
    v.notes,
    v.created_at as createdAt,
    v.updated_at as updatedAt,
    u.first_name as hostFirstName,
    u.last_name as hostLastName
    FROM visitors v
    LEFT JOIN users u ON v.host_id = u.id
    ORDER BY v.check_in_time DESC
    """

    const val FIND_BY_ID_WITH_HOST = """
    SELECT
    v.id,
    v.first_name as firstName,
    v.last_name as lastName,
    v.email,
    v.phone,
    v.company,
    v.id_number as idNumber,
    v.id_type as idType,
    v.purpose,
    v.host_id as hostId,
    v.check_in_time as checkInTime,
    v.check_out_time as checkOutTime,
    v.status,
    v.notes,
    v.created_at as createdAt,
    v.updated_at as updatedAt,
    u.first_name as hostFirstName,
    u.last_name as hostLastName
    FROM visitors v
    LEFT JOIN users u ON v.host_id = u.id
    WHERE v.id = :id
    """

    const val FIND_BY_HOST_ID_WITH_HOST = """
    SELECT
    v.id,
    v.first_name as firstName,
    v.last_name as lastName,
    v.email,
    v.phone,
    v.company,
    v.id_number as idNumber,
    v.id_type as idType,
    v.purpose,
    v.host_id as hostId,
    v.check_in_time as checkInTime,
    v.check_out_time as checkOutTime,
    v.status,
    v.notes,
    v.created_at as createdAt,
    v.updated_at as updatedAt,
    u.first_name as hostFirstName,
    u.last_name as hostLastName
    FROM visitors v
    LEFT JOIN users u ON v.host_id = u.id
    WHERE v.host_id = :hostId
    ORDER BY v.check_in_time DESC
    """

    // =============================================
    // SPECIALIZED QUERIES
    // =============================================

    const val FIND_CURRENT_VISITORS = """
    SELECT
    id,
    first_name as firstName,
    last_name as lastName,
    email,
    phone,
    company,
    id_number as idNumber,
    id_type as idType,
    purpose,
    host_id as hostId,
    check_in_time as checkInTime,
    check_out_time as checkOutTime,
    status,
    notes,
    created_at as createdAt,
    updated_at as updatedAt
    FROM visitors
    WHERE status = 'CHECKED_IN'
    ORDER BY check_in_time DESC
    """

    const val FIND_CURRENT_VISITORS_WITH_HOST = """
    SELECT
    v.id,
    v.first_name as firstName,
    v.last_name as lastName,
    v.email,
    v.phone,
    v.company,
    v.id_number as idNumber,
    v.id_type as idType,
    v.purpose,
    v.host_id as hostId,
    v.check_in_time as checkInTime,
    v.check_out_time as checkOutTime,
    v.status,
    v.notes,
    v.created_at as createdAt,
    v.updated_at as updatedAt,
    u.first_name as hostFirstName,
    u.last_name as hostLastName
    FROM visitors v
    LEFT JOIN users u ON v.host_id = u.id
    WHERE v.status = 'CHECKED_IN'
    ORDER BY v.check_in_time DESC
    """

    const val FIND_TODAY_VISITORS = """
    SELECT
    id,
    first_name as firstName,
    last_name as lastName,
    email,
    phone,
    company,
    id_number as idNumber,
    id_type as idType,
    purpose,
    host_id as hostId,
    check_in_time as checkInTime,
    check_out_time as checkOutTime,
    status,
    notes,
    created_at as createdAt,
    updated_at as updatedAt
    FROM visitors
    WHERE DATE(check_in_time) = CURDATE()
    ORDER BY check_in_time DESC
    """

    const val FIND_TODAY_VISITORS_WITH_HOST = """
   SELECT
    v.id,
    v.first_name as firstName,
    v.last_name as lastName,
    v.email,
    v.phone,
    v.company,
    v.id_number as idNumber,
    v.id_type as idType,
    v.purpose,
    v.host_id as hostId,
    v.check_in_time as checkInTime,
    v.check_out_time as checkOutTime,
    v.status,
    v.notes,
    v.created_at as createdAt,
    v.updated_at as updatedAt,
    u.first_name as hostFirstName,
    u.last_name as hostLastName
    FROM visitors v
    LEFT JOIN users u ON v.host_id = u.id
    WHERE DATE(v.check_in_time) = CURDATE()
    ORDER BY v.check_in_time DESC
    """

    // =============================================
    // BUSINESS OPERATIONS
    // =============================================

    const val CHECK_OUT = """
    UPDATE visitors
    SET check_out_time = NOW(),
    status = 'CHECKED_OUT',
    updated_at = NOW()
    WHERE id = :id AND status = 'CHECKED_IN'
    """
}