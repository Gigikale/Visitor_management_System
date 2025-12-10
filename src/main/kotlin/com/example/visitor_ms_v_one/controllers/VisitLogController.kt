package com.example.visitor_ms_v_one.controllers

import com.example.visitor_ms_v_one.config.RequireRoles
import com.example.visitor_ms_v_one.config.UserContext
import com.example.visitor_ms_v_one.model.enums.VisitStatus
import com.example.visitor_ms_v_one.model.request.*
import com.example.visitor_ms_v_one.model.response.*
import com.example.visitor_ms_v_one.service.VisitLogService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/visit-logs")
class VisitLogController(
    private val visitLogService: VisitLogService
) {

    private fun currentUserId(): Long = UserContext.currentUserId()
    private fun currentUserRoles(): List<String> = UserContext.currentUserRoles()

    @GetMapping("/read")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_ADMIN")
    fun getAllVisitLogs() = visitLogService.getAllVisitLogs()

    @GetMapping("/read/{id}")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_ADMIN")
    fun getVisitLogById(@PathVariable id: Long) = visitLogService.getVisitLogById(id)

    @GetMapping("/read/visitor/{visitorId}")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_ADMIN", "ROLE_SECURITY")
    fun getVisitLogsByVisitorId(@PathVariable visitorId: Long) =
        visitLogService.getVisitLogsByVisitorId(visitorId)

    @GetMapping("/read/host/{hostUserId}")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_ADMIN", "ROLE_HOST")
    fun getVisitLogsByHostUserId(@PathVariable hostUserId: Long): BaseVisitLogsResponse {
        val currentUserId = currentUserId()
        val roles = currentUserRoles()


        if (currentUserId != hostUserId && "ROLE_HOST" in roles &&
            !setOf("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY").any { it in roles }) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot view logs for this host")
        }

        return visitLogService.getVisitLogsByHostUserId(hostUserId)
    }

    @GetMapping("/read/department/{departmentId}")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_ADMIN")
    fun getVisitLogsByDepartmentId(@PathVariable departmentId: Long) =
        visitLogService.getVisitLogsByDepartmentId(departmentId)

    @GetMapping("/read/status/{status}")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_ADMIN", "ROLE_HOST")
    fun getVisitLogsByStatus(@PathVariable status: VisitStatus) =
        visitLogService.getVisitLogsByStatus(status)

    @GetMapping("/read/date/{visitDate}")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_ADMIN", "ROLE_HOST")
    fun getVisitLogsByVisitDate(@PathVariable visitDate: String) =
        visitLogService.getVisitLogsByVisitDate(visitDate)

    @GetMapping("/read/today")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_ADMIN", "ROLE_HOST")
    fun getTodayVisitLogs() = visitLogService.getTodayVisitLogs()

    @PostMapping("/create")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_ADMIN")
    fun createVisitLog(@RequestBody request: CreateVisitLogRequest) =
        visitLogService.createVisitLog(request)

    @PutMapping("/update/{id}")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_ADMIN")
    fun updateVisitLog(@PathVariable id: Long, @RequestBody request: UpdateVisitLogRequest) =
        visitLogService.updateVisitLog(id, request)

    @DeleteMapping("/delete/{id}")
    @RequireRoles("ROLE_ADMIN")
    fun deleteVisitLog(@PathVariable id: Long) = visitLogService.deleteVisitLog(id)

    @PatchMapping("/update/{id}/status")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_ADMIN")
    fun updateVisitStatus(
        @PathVariable id: Long,
        @RequestBody request: UpdateVisitStatusRequest
    ) = visitLogService.updateVisitStatus(id, request)

    @PatchMapping("/update/{id}/approve")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_ADMIN")
    fun approveVisit(
        @PathVariable id: Long,
        @RequestBody request: ApproveVisitRequest
    ) = visitLogService.approveVisit(id, request)

    @PatchMapping("/update/{id}/checkin")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_ADMIN")
    fun checkInVisit(@PathVariable id: Long) = visitLogService.checkInVisit(id)

    @PatchMapping("/update/{id}/checkout")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_ADMIN", "ROLE_HOST")
    fun checkOutVisit(@PathVariable id: Long) = visitLogService.checkOutVisit(id)
}