package com.example.visitor_ms_v_one.repository

import com.example.visitor_ms_v_one.model.entity.VisitLog
import com.example.visitor_ms_v_one.model.enums.VisitStatus
import com.example.visitor_ms_v_one.repository.database.query.VisitLogQuery
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
interface VisitLogRepository {
    fun create(visitLog: VisitLog): Int
    fun findAll(): List<VisitLog>
    fun findById(id: Long): VisitLog?
    fun findByVisitorId(visitorId: Long): List<VisitLog>
    fun findByHostUserId(hostUserId: Long): List<VisitLog>
    fun findByDepartmentId(departmentId: Long): List<VisitLog>
    fun findByStatus(status: VisitStatus): List<VisitLog>
    fun findByVisitDate(visitDate: String): List<VisitLog>
    fun findTodayVisitLogs(): List<VisitLog>
    fun update(visitLog: VisitLog): Boolean
    fun deleteById(id: Long): Boolean
    fun updateStatus(id: Long, status: VisitStatus): Boolean
    fun approveVisit(id: Long, approvedBy: Long): Boolean
    fun checkInVisit(id: Long): Boolean
    fun checkOutVisit(id: Long): Boolean
    fun findByStatusAndHostUserId (status: VisitStatus, hostUserId: Long): List <VisitLog>

    // NEW: Time conflict detection
    fun hasTimeConflict(hostUserId: Long, visitDate: LocalDate, startTime: LocalDateTime, endTime: LocalDateTime, excludeVisitId: Long? = null): Boolean
}

@Repository
class VisitLogRepositoryImpl : VisitLogRepository {
    private val sql2o = com.example.visitor_ms_v_one.config.DatabaseConfig.sql2o

    override fun create(visitLog: VisitLog): Int {
        return sql2o?.open()?.createQuery(VisitLogQuery.INSERT)?.bind(visitLog)?.executeUpdate()?.getKey(Int::class.java) ?: 0
    }

    override fun findAll(): List<VisitLog> {
        return sql2o?.open()?.createQuery(VisitLogQuery.FIND_ALL)?.executeAndFetch(VisitLog::class.java) ?: emptyList()
    }

    override fun findById(id: Long): VisitLog? {
        return sql2o?.open()?.createQuery(VisitLogQuery.FIND_BY_ID)
            ?.addParameter("id", id)
            ?.executeAndFetchFirst(VisitLog::class.java)
    }

    override fun findByVisitorId(visitorId: Long): List<VisitLog> {
        return sql2o?.open()?.createQuery(VisitLogQuery.FIND_BY_VISITOR_ID)
            ?.addParameter("visitorId", visitorId)
            ?.executeAndFetch(VisitLog::class.java) ?: emptyList()
    }

    override fun findByHostUserId(hostUserId: Long): List<VisitLog> {
        return sql2o?.open()?.createQuery(VisitLogQuery.FIND_BY_HOST_USER_ID)
            ?.addParameter("hostUserId", hostUserId)
            ?.executeAndFetch(VisitLog::class.java) ?: emptyList()
    }

    override fun findByDepartmentId(departmentId: Long): List<VisitLog> {
        return sql2o?.open()?.createQuery(VisitLogQuery.FIND_BY_DEPARTMENT_ID)
            ?.addParameter("departmentId", departmentId)
            ?.executeAndFetch(VisitLog::class.java) ?: emptyList()
    }

    override fun findByStatus(status: VisitStatus): List<VisitLog> {
        return sql2o?.open()?.createQuery(VisitLogQuery.FIND_BY_STATUS)
            ?.addParameter("status", status.name)
            ?.executeAndFetch(VisitLog::class.java) ?: emptyList()
    }

    override fun findByStatusAndHostUserId(status: VisitStatus, hostUserId: Long): List<VisitLog> {
        return sql2o?.open()?.createQuery(VisitLogQuery.FIND_BY_STATUS_AND_HOST_ID)
            ?.addParameter("status", status.name)
            ?.addParameter("hostUserId", hostUserId)
            ?.executeAndFetch(VisitLog::class.java) ?: emptyList()
    }


    override fun findByVisitDate(visitDate: String): List<VisitLog> {
        return sql2o?.open()?.createQuery(VisitLogQuery.FIND_BY_VISIT_DATE)
            ?.addParameter("visitDate", visitDate)
            ?.executeAndFetch(VisitLog::class.java) ?: emptyList()
    }

    override fun findTodayVisitLogs(): List<VisitLog> {
        return sql2o?.open()?.createQuery(VisitLogQuery.FIND_TODAY_VISIT_LOGS)?.executeAndFetch(VisitLog::class.java) ?: emptyList()
    }

    override fun update(visitLog: VisitLog): Boolean {
        return sql2o?.open()
            ?.createQuery(VisitLogQuery.UPDATE)
            ?.bind(visitLog)
            ?.executeUpdate()
            ?.result
            ?.let { it > 0 } ?: false
    }

    override fun deleteById(id: Long): Boolean {
        return sql2o?.open()
            ?.createQuery(VisitLogQuery.DELETE_BY_ID)
            ?.addParameter("id", id)
            ?.executeUpdate()
            ?.result
            ?.let { it > 0 } ?: false
    }

    override fun updateStatus(id: Long, status: VisitStatus): Boolean {
        return sql2o?.open()
            ?.createQuery(VisitLogQuery.UPDATE_STATUS)
            ?.addParameter("id", id)
            ?.addParameter("status", status.name)
            ?.executeUpdate()
            ?.result
            ?.let { it > 0 } ?: false
    }

    override fun approveVisit(id: Long, approvedBy: Long): Boolean {
        return sql2o?.open()
            ?.createQuery(VisitLogQuery.APPROVE_VISIT)
            ?.addParameter("id", id)
            ?.addParameter("approvedBy", approvedBy)
            ?.executeUpdate()
            ?.result
            ?.let { it > 0 } ?: false
    }


    override fun checkInVisit(id: Long): Boolean {
        return sql2o?.open()
            ?.createQuery(VisitLogQuery.CHECK_IN_VISIT)
            ?.addParameter("id", id)
            ?.executeUpdate()
            ?.result
            ?.let { it > 0 } ?: false
    }

    override fun checkOutVisit(id: Long): Boolean {
        return sql2o?.open()
            ?.createQuery(VisitLogQuery.CHECK_OUT_VISIT)
            ?.addParameter("id", id)
            ?.executeUpdate()
            ?.result
            ?.let { it > 0 } ?: false
    }

    // NEW: Time conflict detection implementation
    override fun hasTimeConflict(hostUserId: Long, visitDate: LocalDate, startTime: LocalDateTime, endTime: LocalDateTime, excludeVisitId: Long?): Boolean {

        return try {
            val connection = sql2o?.open()
            val query = connection?.createQuery(VisitLogQuery.CHECK_TIME_CONFLICT)
                ?.addParameter("hostUserId", hostUserId)
                ?.addParameter("visitDate", visitDate)
                ?.addParameter("startTime", startTime)
                ?.addParameter("endTime", endTime)
                ?.addParameter("excludeVisitId", excludeVisitId)
            val conflictCount = query?.executeScalar(Int::class.java) ?: 0
            conflictCount > 0
        } catch (e: Exception) {
            e.printStackTrace()
            true // If there's an error, assume no conflict to avoid blocking legitimate requests
        }
    }
}