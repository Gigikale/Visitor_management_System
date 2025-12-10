package com.example.visitor_ms_v_one.controllers

import com.example.visitor_ms_v_one.config.RequireRoles
import com.example.visitor_ms_v_one.config.UserContext
import com.example.visitor_ms_v_one.model.request.CreateVisitorRequest
import com.example.visitor_ms_v_one.model.request.UpdateVisitorRequest
import com.example.visitor_ms_v_one.model.response.*
import com.example.visitor_ms_v_one.service.VisitorService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/visitors")
class VisitorController(
    private val visitorService: VisitorService
) {

    private val currentUserId: Long get() = UserContext.currentUserId()
    private val currentUserRoles: List<String> get() = UserContext.currentUserRoles()

    private fun requireRole(vararg roles: String) {
        if (roles.none { it in currentUserRoles }) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied")
        }
    }

    private fun canViewHostVisitors(hostId: Long): Boolean {
        return currentUserId == hostId || "ROLE_ADMIN" in currentUserRoles || "ROLE_RECEPTIONIST" in currentUserRoles
    }

    @GetMapping("/read")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_ADMIN")
    fun getAllVisitors(): BaseVisitorsResponse {
        return visitorService.getAllVisitors()
    }

    @GetMapping("/read/{id}")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_ADMIN")
    fun getVisitorById(@PathVariable id: Long): BaseVisitorResponse {
        return visitorService.getVisitorById(id)
    }

    @GetMapping("/read/host/{hostId}")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_HOST", "ROLE_SECURITY", "ROLE_ADMIN")
    fun getVisitorsByHostId(@PathVariable hostId: Long): BaseVisitorsResponse {
        if (!canViewHostVisitors(hostId)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot view visitors for this host")
        }
        return visitorService.getVisitorsByHostId(hostId)
    }

    @GetMapping("/read/current")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_ADMIN")
    fun getCurrentVisitors(): BaseCurrentVisitorsResponse {
        return visitorService.getCurrentVisitors()
    }

    @GetMapping("/read/today")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_SECURITY", "ROLE_ADMIN")
    fun getTodayVisitors(): BaseVisitorsResponse {
        return visitorService.getTodayVisitors()
    }

    @PostMapping("/create")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_ADMIN")
    fun createVisitor(@RequestBody request: CreateVisitorRequest): BaseVisitorResponse {
        return visitorService.createVisitor(request)
    }

    @PutMapping("/update/{id}")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_ADMIN")
    fun updateVisitor(
        @PathVariable id: Long,
        @RequestBody request: UpdateVisitorRequest
    ): BaseVisitorResponse {
        return visitorService.updateVisitor(id, request)
    }

    @DeleteMapping("/delete/{id}")
    @RequireRoles("ROLE_ADMIN")
    fun deleteVisitor(@PathVariable id: Long): BaseVisitorSimpleResponse {
        requireRole("ROLE_ADMIN")
        return visitorService.deleteVisitor(id)
    }

    @PatchMapping("/update/checkout/{id}")
    @RequireRoles("ROLE_RECEPTIONIST", "ROLE_HOST", "ROLE_SECURITY", "ROLE_ADMIN")
    fun checkOutVisitor(@PathVariable id: Long): BaseVisitorSimpleResponse {
        return visitorService.checkOutVisitor(id)
    }
}