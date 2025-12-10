package com.example.visitor_ms_v_one.repository.database.query

object VisitLogQuery {
    const val INSERT = """
 INSERT INTO visit_logs (
            name_of_visit, purpose_of_visit, visitor_id, host_user_id, 
            department_id, checked_in_time, checked_out_time, visit_date,
            visit_start_time, visit_end_time, required_approval, approved_by, 
            created_by_user_id, created_by_role, status, created_at, updated_at
        ) VALUES (
            :nameOfVisit, :purposeOfVisit, :visitorId, :hostUserId,
            :departmentId, :checkedInTime, :checkedOutTime, :visitDate,
            :visitStartTime, :visitEndTime, :requiredApproval, :approvedBy, 
            :createdByUserId, :createdByRole, :status, NOW(), NOW()
        )
    """

    const val UPDATE = """
        UPDATE visit_logs 
        SET name_of_visit = :nameOfVisit,
            purpose_of_visit = :purposeOfVisit,
            visitor_id = :visitorId,
            host_user_id = :hostUserId,
            department_id = :departmentId,
            checked_in_time = :checkedInTime,
            checked_out_time = :checkedOutTime,
            visit_date = :visitDate,
            visit_start_time = :visitStartTime,
            visit_end_time = :visitEndTime,
            required_approval = :requiredApproval,
            approved_by = :approvedBy,
            status = :status,
            updated_at = NOW()
        WHERE id = :id
    """

    const val DELETE_BY_ID = """
        DELETE FROM visit_logs WHERE id = :id
    """

    // =============================================
    // BASE SELECT QUERY (USED IN ALL FIND QUERIES)
    // =============================================

    private const val BASE_SELECT = """
        SELECT 
            vl.id,
            vl.name_of_visit as nameOfVisit,
            vl.purpose_of_visit as purposeOfVisit,
            vl.visitor_id as visitorId,
            vl.host_user_id as hostUserId,
            vl.department_id as departmentId,
            vl.checked_in_time as checkedInTime,
            vl.checked_out_time as checkedOutTime,
            vl.visit_date as visitDate,
            vl.visit_start_time as visitStartTime,
            vl.visit_end_time as visitEndTime,
            vl.required_approval as requiredApproval,
            vl.approved_by as approvedBy,
            vl.created_by_user_id as createdByUserId,
            vl.created_by_role as createdByRole,
            vl.status,
            vl.created_at as createdAt,
            vl.updated_at as updatedAt,
            v.first_name as visitorFirstName,
            v.last_name as visitorLastName,
            hu.first_name as hostFirstName,
            hu.last_name as hostLastName,
            d.dept_name as departmentName,
            ab.first_name as approvedByFirstName,
            ab.last_name as approvedByLastName,
            cr.first_name as createdByFirstName,
            cr.last_name as createdByLastName
        FROM visit_logs vl
        LEFT JOIN visitors v ON vl.visitor_id = v.id
        LEFT JOIN users hu ON vl.host_user_id = hu.id
        LEFT JOIN departments d ON vl.department_id = d.id
        LEFT JOIN users ab ON vl.approved_by = ab.id
        LEFT JOIN users cr ON vl.created_by_user_id = cr.id
    """

    // =============================================
    // FIND QUERIES (ALL WITH JOINS FOR RESPONSES)
    // =============================================

    const val FIND_ALL = """
        $BASE_SELECT
        ORDER BY vl.visit_date DESC, vl.visit_start_time DESC
    """

    const val FIND_BY_ID = """
        $BASE_SELECT
        WHERE vl.id = :id
    """

    const val FIND_BY_VISITOR_ID = """
        $BASE_SELECT
        WHERE vl.visitor_id = :visitorId
        ORDER BY vl.visit_date DESC, vl.visit_start_time DESC
    """

    const val FIND_BY_HOST_USER_ID = """
        $BASE_SELECT
        WHERE vl.host_user_id = :hostUserId
        ORDER BY vl.visit_date DESC, vl.visit_start_time DESC
    """

    const val FIND_BY_DEPARTMENT_ID = """
        $BASE_SELECT
        WHERE vl.department_id = :departmentId
        ORDER BY vl.visit_date DESC, vl.visit_start_time DESC
    """

    const val FIND_BY_STATUS = """
        $BASE_SELECT
        WHERE vl.status = :status
        ORDER BY vl.visit_date DESC, vl.visit_start_time DESC
    """

    const val FIND_BY_STATUS_AND_HOST_ID = """
        $BASE_SELECT
        WHERE vl.status = :status
        AND vl.host_user_id = :hostUserId
        ORDER BY vl.visit_date DESC, vl.visit_start_time DESC
    """

    const val FIND_BY_VISIT_DATE = """
        $BASE_SELECT
        WHERE vl.visit_date = :visitDate
        ORDER BY vl.visit_start_time ASC
    """

    const val FIND_TODAY_VISIT_LOGS = """
        $BASE_SELECT
        WHERE vl.visit_date = CURDATE()
        ORDER BY vl.visit_start_time ASC
    """

    // =============================================
    // BUSINESS OPERATIONS
    // =============================================

    const val UPDATE_STATUS = """
        UPDATE visit_logs 
        SET status = :status,
            updated_at = NOW()
        WHERE id = :id
    """

    const val APPROVE_VISIT = """
        UPDATE visit_logs 
        SET approved_by = :approvedBy,
            status = 'SCHEDULED',
            updated_at = NOW()
        WHERE id = :id AND required_approval = true
    """

    const val CHECK_IN_VISIT = """
        UPDATE visit_logs 
        SET checked_in_time = NOW(),
            status = 'CHECKED_IN',
            updated_at = NOW()
        WHERE id = :id AND status = 'SCHEDULED'
    """

    const val CHECK_OUT_VISIT = """
        UPDATE visit_logs 
        SET checked_out_time = NOW(),
            status = 'CHECKED_OUT',
            updated_at = NOW()
        WHERE id = :id AND status = 'CHECKED_IN'
    """

    // =============================================
    // TIME CONFLICT DETECTION (NEW FEATURE)
    // =============================================

    const val CHECK_TIME_CONFLICT = """
        SELECT COUNT(*) as conflict_count
        FROM visit_logs 
        WHERE host_user_id = :hostUserId 
        AND visit_date = :visitDate 
        AND status IN ('SCHEDULED', 'CHECKED_IN', 'PENDING')
        AND (
            (:startTime BETWEEN visit_start_time AND visit_end_time) OR
            (:endTime BETWEEN visit_start_time AND visit_end_time) OR
            (visit_start_time BETWEEN :startTime AND :endTime)
        )
        AND id != COALESCE(:excludeVisitId, -1)
    """

}
