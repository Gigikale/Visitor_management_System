package com.example.visitor_ms_v_one.model.request

import com.example.visitor_ms_v_one.model.enums.CurrentStatus
import com.example.visitor_ms_v_one.model.enums.VisitStatus


data class CreateVisitLogRequest (
    val nameOfVisit: String,
    val purposeOfVisit: String,
    val visitorId: Long,
    val hostUserId: Long,
    val departmentId: Long,
    val visitDate: String,
    val visitStartTime: String,
    val visitEndTime: String,
    val requiredApproval: Boolean = false,
    val createdByUserId: Long,
    val createdByRole: String? = null
)

data class UpdateVisitLogRequest (
    val nameOfVisit: String,
    val purposeOfVisit: String,
    val visitorId: Long,
    val hostUserId: Long,
    val departmentId: Long,
    val visitDate: String,
    val visitStartTime: String,
    val visitEndTime: String,
    val requiredApproval: Boolean = false
)

data class UpdateVisitStatusRequest (
    val status: VisitStatus
)

data class ApproveVisitRequest (
    val approvedBy: Long
)

data class UpdateHostStatusRequest(
    val status: CurrentStatus,
    val visitorCount: Int? = null
)