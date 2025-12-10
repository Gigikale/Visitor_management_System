package com.example.visitor_ms_v_one.controllers

import com.example.visitor_ms_v_one.config.RequireRoles
import com.example.visitor_ms_v_one.config.UserContext
import com.example.visitor_ms_v_one.model.request.UpdateHostStatusRequest
import com.example.visitor_ms_v_one.model.response.*
import com.example.visitor_ms_v_one.service.HostAvailabilityService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/hosts")
class HostAvailabilityController(
    private val hostAvailabilityService: HostAvailabilityService
) {

    private val currentUserId: Long get() = UserContext.currentUserId()
    private val currentUserRoles: List<String> get() = UserContext.currentUserRoles()

    private fun canManageHost(hostId: Long): Boolean {
        if ("ROLE_ADMIN" in currentUserRoles || "ROLE_SECURITY" in currentUserRoles) return true
        return currentUserId == hostId && "ROLE_HOST" in currentUserRoles
    }

    @GetMapping("/read/{hostId}/availability")
    @RequireRoles("ROLE_ADMIN", "ROLE_RECEPTIONIST")
    fun checkHostAvailability(@PathVariable hostId: Long): CheckHostResponse {
        return hostAvailabilityService.checkHostAvailability(hostId)
    }

    @GetMapping("/read/available")
    @RequireRoles("ROLE_ADMIN", "ROLE_RECEPTIONIST")
    fun getAvailableHosts(): BaseVisitorsResponse {
        val hosts = hostAvailabilityService.getAvailableHosts()
        return BaseVisitorsResponse(
            code = 200,
            message = "Available hosts retrieved successfully",
            data = hosts
        )
    }

    @PatchMapping("/update/{hostId}/status")
    @RequireRoles("ROLE_HOST")
    fun updateHostStatus(
        @PathVariable hostId: Long,
        @RequestBody request: UpdateHostStatusRequest
    ): HostBaseResponse {

        if (!canManageHost(hostId)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "You can only update your own status")
        }

        hostAvailabilityService.updateHostStatus(
            hostId = hostId,
            currentStatus = request.status,
            visitorCount = request.visitorCount ?: 0
        )

        return HostBaseResponse(200, "Host status updated successfully")
    }

    @PatchMapping("/update/{hostId}/visitor/increment")
    @RequireRoles("ROLE_HOST")
    fun incrementVisitorCount(@PathVariable hostId: Long): HostBaseResponse {

        if (!canManageHost(hostId)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "You can only manage your own visitors")
        }

        hostAvailabilityService.incrementVisitorCount(hostId)
        return HostBaseResponse(200, "Visitor count incremented")
    }

    @PatchMapping("/update/{hostId}/visitor/decrement")
    @RequireRoles("ROLE_HOST")
    fun decrementVisitorCount(@PathVariable hostId: Long): HostBaseResponse {

        if (!canManageHost(hostId)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "You can only manage your own visitors")
        }

        hostAvailabilityService.decrementVisitorCount(hostId)
        return HostBaseResponse(200, "Visitor count decremented")
    }
}