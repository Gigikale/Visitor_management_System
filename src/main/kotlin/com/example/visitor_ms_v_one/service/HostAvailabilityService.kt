package com.example.visitor_ms_v_one.service

import com.example.visitor_ms_v_one.model.entity.VisitorWithHost
import com.example.visitor_ms_v_one.model.enums.CurrentStatus
import com.example.visitor_ms_v_one.model.response.CheckHostResponse
import com.example.visitor_ms_v_one.repository.UserRepository
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


@Service
class HostAvailabilityService(
    private val userRepository: UserRepository
) {

    fun checkHostAvailability(hostId: Long): CheckHostResponse {
        val host = userRepository.findById(hostId) ?:
        return CheckHostResponse(false, "Host not found")

        // Check if host has role_id = 3 (HOST)
        if (host.roleId != 3L) {
            return CheckHostResponse(false, "User is not a host")
        }

        return when {
            host.currentStatus == CurrentStatus.BUSY || host.currentStatus == CurrentStatus.IN_MEETING -> {
                val nextAvailable = host.nextAvailableTime ?: calculateNextAvailableTime()
                CheckHostResponse(
                    isAvailable = false,
                    message = "Host is currently ${host.currentStatus}. Next available: $nextAvailable",
                    nextAvailableTime = nextAvailable.toString()
                )
            }
            host.currentVisitorCount >= 1 -> {
                CheckHostResponse(
                    isAvailable = false,
                    message = "Host is currently with a visitor. Please wait until the visitor checks out."
                )
            }
            else -> {
                CheckHostResponse(
                    isAvailable = true,
                    message = "Host is available for a visit"
                )
            }
        }
    }

    fun updateHostStatus(hostId: Long, currentStatus: CurrentStatus, visitorCount: Int = 0) {
        val host = userRepository.findById(hostId) ?: return

        val updatedHost = host.copy(
            currentStatus = CurrentStatus.AVAILABLE,
            currentVisitorCount = visitorCount,
            nextAvailableTime = if ( currentStatus == CurrentStatus.AVAILABLE) null else calculateNextAvailableTime()
        )

        userRepository.update(updatedHost)
    }

    fun incrementVisitorCount(hostId: Long) {
        val host = userRepository.findById(hostId) ?: return
        val newCount = (host.currentVisitorCount ?: 0) + 1

        val updatedHost = host.copy(
            currentVisitorCount = newCount,
            currentStatus = CurrentStatus.BUSY
        )

        userRepository.update(updatedHost)
    }

    fun decrementVisitorCount(hostId: Long) {
        val host = userRepository.findById(hostId) ?: return
        val newCount = maxOf(0, (host.currentVisitorCount ?: 1) - 1)

        val updatedHost = host.copy(
            currentVisitorCount = newCount,
            currentStatus = CurrentStatus.AVAILABLE
        )

        userRepository.update(updatedHost)
    }

    private fun calculateNextAvailableTime(): String {
        return LocalDateTime.now().plusSeconds(3600)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).toString()
    }

    fun getAvailableHosts(): List<VisitorWithHost> {
        // This will use your host_availability view
        val sql = "SELECT * FROM host_availability WHERE availability_status = 'AVAILABLE'"

        return emptyList()
    }
}