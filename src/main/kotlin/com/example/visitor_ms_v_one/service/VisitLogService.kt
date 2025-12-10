package com.example.visitor_ms_v_one.service
import com.example.visitor_ms_v_one.config.UserContext
import com.example.visitor_ms_v_one.model.entity.VisitLog
import com.example.visitor_ms_v_one.model.enums.VisitStatus
import com.example.visitor_ms_v_one.model.request.*
import com.example.visitor_ms_v_one.model.response.*
import com.example.visitor_ms_v_one.repository.*
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class VisitLogService(
    private val visitLogRepository: VisitLogRepository,
    private val visitorRepository: VisitorRepository,
    private val userRepository: UserRepository,
    private val departmentRepository: DepartmentRepository
) {

    // Get current user from JWT via UserContext
    private val currentUserId: Long get() = UserContext.currentUserId()
    private val currentUserRoles: List<String> get() = UserContext.currentUserRoles()

    private fun hasRole(vararg roles: String) = roles.any { it in currentUserRoles }


    fun getAllVisitLogs(): BaseVisitLogsResponse {
        val logs = if (hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY")) {
            visitLogRepository.findAll()
        } else {
            visitLogRepository.findByHostUserId(currentUserId)
        }
        return BaseVisitLogsResponse(200, "Success", logs.map { toVisitLogResponse(it) })
    }

    fun getVisitLogById(id: Long): BaseVisitLogResponse {
        val log = visitLogRepository.findById(id)
            ?: return BaseVisitLogResponse(404, "Visit log not found", null)

        if (log.hostUserId != currentUserId && !hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST")) {
            return BaseVisitLogResponse(403, "Access denied", null)
        }
        return BaseVisitLogResponse(200, "Success", toVisitLogResponse(log))
    }

    fun getVisitLogsByHostUserId(hostUserId: Long): BaseVisitLogsResponse {
        if (hostUserId != currentUserId && !hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY")) {
            return BaseVisitLogsResponse(403, "Access denied", emptyList())
        }
        val logs = visitLogRepository.findByHostUserId(hostUserId)
        return BaseVisitLogsResponse(200, "Success", logs.map { toVisitLogResponse(it) })
    }

    fun getTodayVisitLogs(): BaseVisitLogsResponse {
        val logs = if (hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY")) {
            visitLogRepository.findTodayVisitLogs()
        } else {
            visitLogRepository.findByHostUserId(currentUserId)
        }
        return BaseVisitLogsResponse(200, "Today's visits retrieved", logs.map { toVisitLogResponse(it) })
    }

    fun createVisitLog(request: CreateVisitLogRequest): BaseVisitLogResponse {
        if (!hasRole("ROLE_RECEPTIONIST", "ROLE_ADMIN")) {
            return BaseVisitLogResponse(403, "Only receptionists can create visit logs", null)
        }

        // Validate foreign keys
        if (visitorRepository.findById(request.visitorId) == null) return BaseVisitLogResponse(404, "Visitor not found", null)
        if (userRepository.findById(request.hostUserId) == null) return BaseVisitLogResponse(404, "Host not found", null)
        if (departmentRepository.findById(request.departmentId) == null) return BaseVisitLogResponse(404, "Department not found", null)
        if (userRepository.findById(request.createdByUserId) == null) return BaseVisitLogResponse(404, "Creator not found", null)

        val now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))

        val visitLog = VisitLog(
            nameOfVisit = request.nameOfVisit.trim(),
            purposeOfVisit = request.purposeOfVisit.trim(),
            visitorId = request.visitorId,
            hostUserId = request.hostUserId,
            departmentId = request.departmentId,
            visitDate = request.visitDate,
            visitStartTime = request.visitStartTime,
            visitEndTime = request.visitEndTime,
            requiredApproval = request.requiredApproval,
            approvedBy = null,
            createdByUserId = request.createdByUserId,
            createdByRole = request.createdByRole,
            status = if (request.requiredApproval) VisitStatus.PENDING else VisitStatus.SCHEDULED,
            createdAt = now,
            updatedAt = now
        )

        val id = visitLogRepository.create(visitLog)
        val created = visitLogRepository.findById(id.toLong())!!

        return BaseVisitLogResponse(201, "Visit log created successfully", toVisitLogResponse(created))
    }

    fun updateVisitLog(id: Long, request: UpdateVisitLogRequest): BaseVisitLogResponse {
        val existing = visitLogRepository.findById(id)
            ?: return BaseVisitLogResponse(404, "Visit log not found", null)

        if (!hasRole("ROLE_RECEPTIONIST", "ROLE_ADMIN")) {
            return BaseVisitLogResponse(403, "Only receptionists can update visit logs", null)
        }

        // Validate foreign keys again
        if (visitorRepository.findById(request.visitorId) == null) return BaseVisitLogResponse(404, "Visitor not found", null)
        if (userRepository.findById(request.hostUserId) == null) return BaseVisitLogResponse(404, "Host not found", null)
        if (departmentRepository.findById(request.departmentId) == null) return BaseVisitLogResponse(404, "Department not found", null)

        val updated = existing.copy(
            nameOfVisit = request.nameOfVisit.trim(),
            purposeOfVisit = request.purposeOfVisit.trim(),
            visitorId = request.visitorId,
            hostUserId = request.hostUserId,
            departmentId = request.departmentId,
            visitDate = request.visitDate,
            visitStartTime = request.visitStartTime,
            visitEndTime = request.visitEndTime,
            requiredApproval = request.requiredApproval,
            updatedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        )

        val success = visitLogRepository.update(updated)
        return if (success) {
            BaseVisitLogResponse(200, "Visit log updated", toVisitLogResponse(updated))
        } else {
            BaseVisitLogResponse(500, "Update failed", null)
        }
    }

    fun deleteVisitLog(id: Long): BaseVisitLogSimpleResponse {
        if (!hasRole("ROLE_ADMIN")) {
            return BaseVisitLogSimpleResponse(403, "Only admins can delete visit logs")
        }
        val success = visitLogRepository.deleteById(id)
        return if (success) BaseVisitLogSimpleResponse(200, "Deleted")
        else BaseVisitLogSimpleResponse(404, "Not found")
    }

    fun updateVisitStatus(id: Long, request: UpdateVisitStatusRequest): BaseVisitLogSimpleResponse {
        val log = visitLogRepository.findById(id)
            ?: return BaseVisitLogSimpleResponse(404, "Not found")

        if (log.hostUserId != currentUserId && !hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST")) {
            return BaseVisitLogSimpleResponse(403, "Not authorized")
        }

        val success = visitLogRepository.updateStatus(id, request.status)
        return if (success) BaseVisitLogSimpleResponse(200, "Status updated")
        else BaseVisitLogSimpleResponse(500, "Update failed")
    }

    fun approveVisit(id: Long, request: ApproveVisitRequest): BaseVisitLogSimpleResponse {
        val log = visitLogRepository.findById(id)
            ?: return BaseVisitLogSimpleResponse(404, "Not found")

        // Only host or admin can approve
        if (log.hostUserId != currentUserId && !hasRole("ROLE_ADMIN")) {
            return BaseVisitLogSimpleResponse(403, "Not authorized to approve")
        }

        val success = visitLogRepository.approveVisit(id, request.approvedBy)
        return if (success) BaseVisitLogSimpleResponse(200, "Visit approved")
        else BaseVisitLogSimpleResponse(400, "Cannot approve")
    }

    fun checkInVisit(id: Long): BaseVisitLogSimpleResponse {
        val success = visitLogRepository.checkInVisit(id)
        return if (success) BaseVisitLogSimpleResponse(200, "Checked in")
        else BaseVisitLogSimpleResponse(400, "Cannot check in")
    }

    fun checkOutVisit(id: Long): BaseVisitLogSimpleResponse {
        val success = visitLogRepository.checkOutVisit(id)
        return if (success) BaseVisitLogSimpleResponse(200, "Checked out")
        else BaseVisitLogSimpleResponse(400, "Cannot check out")
    }

    // === HELPER ===
    private fun toVisitLogResponse(visitLog: VisitLog) = VisitLogResponse(
        id = visitLog.id,
        nameOfVisit = visitLog.nameOfVisit,
        purposeOfVisit = visitLog.purposeOfVisit,
        visitorId = visitLog.visitorId,
        visitorName = buildFullName(visitLog.visitorFirstName, visitLog.visitorLastName),
        hostUserId = visitLog.hostUserId,
        hostName = buildFullName(visitLog.hostFirstName, visitLog.hostLastName),
        departmentId = visitLog.departmentId,
        departmentName = visitLog.departmentName,
        checkedInTime = visitLog.checkedInTime,
        checkedOutTime = visitLog.checkedOutTime,
        visitDate = visitLog.visitDate,
        visitStartTime = visitLog.visitStartTime,
        visitEndTime = visitLog.visitEndTime,
        requiredApproval = visitLog.requiredApproval,
        approvedBy = visitLog.approvedBy,
        approvedByName = buildFullName(visitLog.approvedByFirstName, visitLog.approvedByLastName),
        createdByReceptionistId = visitLog.createdByUserId,
        createdByReceptionistName = buildFullName(visitLog.createdByFirstName, visitLog.createdByLastName),
        status = visitLog.status,
        createdAt = visitLog.createdAt
    )

    fun getVisitLogsByVisitorId(visitorId: Long): BaseVisitLogsResponse {
        // Optional: validate visitor exists
        if (visitorRepository.findById(visitorId) == null) {
            return BaseVisitLogsResponse(404, "Visitor not found", emptyList())
        }

        // Only admin/receptionist/security can see any visitor's logs
        if (!hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY")) {
            return BaseVisitLogsResponse(403, "Access denied", emptyList())
        }

        val logs = visitLogRepository.findByVisitorId(visitorId)
        return BaseVisitLogsResponse(200, "Success", logs.map { toVisitLogResponse(it) })
    }

    fun getVisitLogsByDepartmentId(departmentId: Long): BaseVisitLogsResponse {
        if (departmentRepository.findById(departmentId) == null) {
            return BaseVisitLogsResponse(404, "Department not found", emptyList())
        }

        if (!hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY")) {
            return BaseVisitLogsResponse(403, "Access denied", emptyList())
        }

        val logs = visitLogRepository.findByDepartmentId(departmentId)
        return BaseVisitLogsResponse(200, "Success", logs.map { toVisitLogResponse(it) })
    }

    fun getVisitLogsByStatus(status: VisitStatus): BaseVisitLogsResponse {
        val allowedRoles = setOf("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_HOST")
        if (currentUserRoles.none { it in allowedRoles }) {
            return BaseVisitLogsResponse(403, "Access denied", emptyList())
        }

        val logs = if (hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY")) {
            visitLogRepository.findByStatus(status)
        } else {
            // Hosts can only see their own visits with this status
            visitLogRepository.findByStatusAndHostUserId(status, currentUserId)
        }

        return BaseVisitLogsResponse(200, "Success", logs.map { toVisitLogResponse(it) })
    }

    fun getVisitLogsByVisitDate(visitDate: String): BaseVisitLogsResponse {
        // Validate date format (yyyy-MM-dd)
        val date = try {
            java.time.LocalDate.parse(visitDate) // throws if invalid
        } catch (e: Exception) {
            return BaseVisitLogsResponse(400, "Invalid date format. Use yyyy-MM-dd", emptyList())
        }

        val allowedRoles = setOf("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_HOST")
        if (currentUserRoles.none { it in allowedRoles }) {
            return BaseVisitLogsResponse(403, "Access denied", emptyList())
        }

        val logs = if (hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY")) {
            visitLogRepository.findByVisitDate(date.toString())
        } else {
            // Hosts only see their own visits on that date
            visitLogRepository.findByHostUserId(currentUserId)
        }

        return BaseVisitLogsResponse(200, "Success", logs.map { toVisitLogResponse(it) })
    }

    private fun buildFullName(first: String?, last: String?) =
        if (!first.isNullOrBlank() && !last.isNullOrBlank()) "$first $last" else null
}