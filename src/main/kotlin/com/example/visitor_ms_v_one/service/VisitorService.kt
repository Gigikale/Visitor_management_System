package com.example.visitor_ms_v_one.service

import com.example.visitor_ms_v_one.config.UserContext
import com.example.visitor_ms_v_one.model.entity.Visitor
import com.example.visitor_ms_v_one.model.entity.VisitorWithHost
import com.example.visitor_ms_v_one.model.enums.IdType
import com.example.visitor_ms_v_one.model.enums.VisitPurpose
import com.example.visitor_ms_v_one.model.request.CreateVisitorRequest
import com.example.visitor_ms_v_one.model.request.UpdateVisitorRequest
import com.example.visitor_ms_v_one.model.response.*
import com.example.visitor_ms_v_one.repository.UserRepository
import com.example.visitor_ms_v_one.repository.VisitorRepository
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class VisitorService(
    private val visitorRepository: VisitorRepository,
    private val userRepository: UserRepository
) {

    private val currentUserId: Long get() = UserContext.currentUserId()
    private val currentUserRoles: List<String> get() = UserContext.currentUserRoles()

    private fun hasRole(vararg roles: String): Boolean = roles.any { it in currentUserRoles }

    fun getAllVisitors(): BaseVisitorsResponse {
        val canViewAll = hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY")
        val visitors = if (canViewAll) {
            visitorRepository.findAll()
        } else {
            visitorRepository.findByHostId(currentUserId)
        }
        val data = visitors.map { toVisitorWithHostResponse(it) }
        return BaseVisitorsResponse(200, "Visitors retrieved successfully", data)
    }

    fun getVisitorById(id: Long): BaseVisitorResponse {
        val visitor = visitorRepository.findById(id)
            ?: return BaseVisitorResponse(404, "Visitor not found", null)

        val canViewAll = hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY")
        if (!canViewAll && visitor.hostId != currentUserId) {
            return BaseVisitorResponse(403, "Access denied to this visitor", null)
        }

        return BaseVisitorResponse(200, "Visitor found", toVisitorWithHostResponse(visitor))
    }

    fun getVisitorsByHostId(hostId: Long): BaseVisitorsResponse {
        val canViewAny = hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY")
        if (!canViewAny && currentUserId != hostId) {
            return BaseVisitorsResponse(403, "You can only view your own visitors", emptyList())
        }

        val visitors = visitorRepository.findByHostId(hostId)
        val data = visitors.map { toVisitorWithHostResponse(it) }
        return BaseVisitorsResponse(200, "Visitors retrieved successfully", data)
    }

    fun getCurrentVisitors(): BaseCurrentVisitorsResponse {
        val canViewAll = hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY")
        if (!canViewAll) {
            return BaseCurrentVisitorsResponse(403, "Access denied", emptyList())
        }

        val visitors = visitorRepository.findCurrentVisitors()
        val data = visitors.map { visitor ->
            val host = userRepository.findById(visitor.hostId)
            val hostName = host?.let { "${it.firstName} ${it.lastName}" }
            CurrentVisitorResponse(
                id = visitor.id,
                firstName = visitor.firstName,
                lastName = visitor.lastName,
                company = visitor.company,
                purpose = visitor.purpose,
                hostName = hostName,
                checkInTime = visitor.checkInTime ?: "",
                notes = visitor.notes
            )
        }
        return BaseCurrentVisitorsResponse(200, "Current visitors retrieved", data)
    }

    fun getTodayVisitors(): BaseVisitorsResponse {
        val canViewAll = hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY")
        if (!canViewAll) {
            return BaseVisitorsResponse(403, "Access denied", emptyList())
        }

        val visitors = visitorRepository.findTodayVisitors()
        val data = visitors.map { toVisitorWithHostResponse(it) }
        return BaseVisitorsResponse(200, "Today's visitors retrieved", data)
    }

    fun createVisitor(request: CreateVisitorRequest): BaseVisitorResponse {
        if (!hasRole("ROLE_RECEPTIONIST", "ROLE_ADMIN")) {
            return BaseVisitorResponse(403, "Not authorized to create visitor", null)
        }

        val visitor = Visitor(
            firstName = request.firstName,
            lastName = request.lastName,
            email = request.email,
            phone = request.phone,
            company = request.company,
            idNumber = request.idNumber,
            idType = IdType.valueOf(request.idType.uppercase()),
            purpose = request.purpose,
            hostId = request.hostId,
            status = "CHECKED_IN",
            notes = request.notes,
            checkInTime = LocalDateTime.now().toString(),
            checkOutTime = null,
        )

        val id = visitorRepository.create(visitor)
        val saved = visitor.copy(id = id.toLong())
        return BaseVisitorResponse(201, "Visitor created successfully", toVisitorWithHostResponse(saved))
    }

    fun updateVisitor(id: Long, request: UpdateVisitorRequest): BaseVisitorResponse {
        val existing = visitorRepository.findById(id)
            ?: return BaseVisitorResponse(404, "Visitor not found", null)

        val canUpdateAny = hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST")
        if (!canUpdateAny && existing.hostId != currentUserId) {
            return BaseVisitorResponse(403, "You can only update your own visitors", null)
        }

        val updated = existing.copy(
            firstName = request.firstName ?: existing.firstName,
            lastName = request.lastName ?: existing.lastName,
            email = request.email ?: existing.email,
            phone = request.phone ?: existing.phone,
            company = request.company ?: existing.company,
            idNumber = request.idNumber ?: existing.idNumber,
            idType = request.idType ?: existing.idType,
            purpose = request.purpose ?: existing.purpose,
            hostId = request.hostId ?: existing.hostId,
            notes = request.notes ?: existing.notes
        )

        val success = visitorRepository.update(updated)
        return if (success) {
            BaseVisitorResponse(200, "Visitor updated successfully", toVisitorWithHostResponse(updated))
        } else {
            BaseVisitorResponse(500, "Failed to update visitor", null)
        }
    }

    fun deleteVisitor(id: Long): BaseVisitorSimpleResponse {
        val visitor = visitorRepository.findById(id)
            ?: return BaseVisitorSimpleResponse(404, "Visitor not found")

        val canDeleteAny = hasRole("ROLE_ADMIN")
        if (!canDeleteAny && visitor.hostId != currentUserId) {
            return BaseVisitorSimpleResponse(403, "You can only delete your own visitors")
        }

        val success = visitorRepository.deleteById(id)
        return if (success) {
            BaseVisitorSimpleResponse(200, "Visitor deleted successfully")
        } else {
            BaseVisitorSimpleResponse(500, "Failed to delete visitor")
        }
    }

    fun checkOutVisitor(id: Long): BaseVisitorSimpleResponse {
        val visitor = visitorRepository.findById(id)
            ?: return BaseVisitorSimpleResponse(404, "Visitor not found")

        val canCheckOutAny = hasRole("ROLE_ADMIN", "ROLE_RECEPTIONIST", "ROLE_SECURITY")
        val isOwnVisitor = visitor.hostId == currentUserId

        if (!canCheckOutAny && !isOwnVisitor) {
            return BaseVisitorSimpleResponse(403, "Not authorized to check out this visitor")
        }

        val success = visitorRepository.checkOutVisitor(id)
        return if (success) {
            BaseVisitorSimpleResponse(200, "Visitor checked out successfully")
        } else {
            BaseVisitorSimpleResponse(500, "Failed to check out visitor")
        }
    }

    // Helper methods
    private fun toVisitorWithHostResponse(visitor: Visitor): VisitorWithHost {
        val host = userRepository.findById(visitor.hostId)
        return VisitorWithHost(
            id = visitor.id,
            firstName = visitor.firstName,
            lastName = visitor.lastName,
            email = visitor.email,
            phone = visitor.phone,
            company = visitor.company,
            idNumber = visitor.idNumber,
            idType = visitor.idType,
            purpose = visitor.purpose,
            hostId = visitor.hostId,
            checkInTime = visitor.checkInTime,
            checkOutTime = visitor.checkOutTime,
            status = visitor.status,
            notes = visitor.notes,
            createdAt = visitor.createdAt,
            updatedAt = visitor.updatedAt,
            hostFirstName = host?.firstName ?: "Unknown",
            hostLastName = host?.lastName ?: "Host"
        )
    }

    private fun mapToCurrentVisitorResponse(visitorMap: Map<String, Any>): CurrentVisitorResponse {
        val hostFirstName = visitorMap["hostFirstName"] as? String
        val hostLastName = visitorMap["hostLastName"] as? String
        val hostName = if (!hostFirstName.isNullOrEmpty() && !hostLastName.isNullOrEmpty()) {
            "$hostFirstName $hostLastName"
        } else null

        val purposeString = visitorMap["purpose"] as? String ?: "MEETING"
        val purpose = try {
            VisitPurpose.valueOf(purposeString)
        } catch (e: IllegalArgumentException) {
            VisitPurpose.MEETING
        }

        return CurrentVisitorResponse(
            id = (visitorMap["id"] as? Number)?.toLong() ?: 0L,
            firstName = visitorMap["firstName"] as? String ?: "",
            lastName = visitorMap["lastName"] as? String ?: "",
            company = visitorMap["company"] as? String,
            purpose = purpose,
            hostName = hostName,
            checkInTime = visitorMap["checkInTime"]?.toString() ?: "",
            notes = visitorMap["notes"] as? String
        )
    }
}