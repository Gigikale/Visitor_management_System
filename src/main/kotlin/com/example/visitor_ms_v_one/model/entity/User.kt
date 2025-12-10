package com.example.visitor_ms_v_one.model.entity
import com.example.visitor_ms_v_one.model.enums.CurrentStatus
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class User(
    val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val email: String,
    val passwordHash: String,
    val roleId: Long,
    val username: String,
    val currentStatus: CurrentStatus = CurrentStatus.AVAILABLE,
    val currentVisitorCount: Int = 0,
    val maxVisitors: Int = 1,
    val nextAvailableTime: String? = LocalDateTime.now()
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
    val createdAt: String? = null,
    val updatedAt: String? = null,
)