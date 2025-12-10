package com.example.visitor_ms_v_one.model.response

import com.example.visitor_ms_v_one.model.enums.VisitStatus
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


data class VisitLogResponse(
    val id: Long,
    val nameOfVisit: String,
    val purposeOfVisit: String,
    val visitorId: Long,
    val visitorName: String?,
    val hostUserId: Long,
    val hostName: String?,
    val departmentId: Long,
    val departmentName: String?,
    val checkedInTime: String?,
    val checkedOutTime: String?,
    val visitDate: String? = LocalDateTime.now()
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
    val visitStartTime: String,
    val visitEndTime: String,
    val requiredApproval: Boolean,
    val approvedBy: Long?,
    val approvedByName: String?,
    val createdByReceptionistId: Long,
    val createdByReceptionistName: String?,
    val status: VisitStatus,
    val createdAt: String? = null
)

data class VisitLogSummaryResponse(
    val id: Long,
    val nameOfVisit: String,
    val purposeOfVisit: String,
    val visitorName: String?,
    val hostName: String?,
    val departmentName: String?,
    val visitDate: String,
    val status: VisitStatus
)

// For single visit log responses
data class BaseVisitLogResponse(
    val code: Int,
    val message: String,
    val data: VisitLogResponse?
)

// For multiple visit logs responses
data class BaseVisitLogsResponse(
    val code: Int,
    val message: String,
    val data: List<VisitLogResponse>?
)

// For visit log summary responses
data class BaseVisitLogSummaryResponse(
    val code: Int,
    val message: String,
    val data: List<VisitLogSummaryResponse>?
)

// For simple success responses (no data needed)
data class BaseVisitLogSimpleResponse(
    val code: Int,
    val message: String
)
