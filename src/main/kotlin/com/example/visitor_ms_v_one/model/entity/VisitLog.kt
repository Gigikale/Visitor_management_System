package com.example.visitor_ms_v_one.model.entity

import com.example.visitor_ms_v_one.model.enums.VisitStatus

data class VisitLog(
    val id: Long = 0,
    val nameOfVisit: String,
    val purposeOfVisit: String,
    val visitorId: Long,
    val hostUserId: Long,
    val departmentId: Long,
    val checkedInTime: String? = null,
    val checkedOutTime: String? = null,
    val visitDate: String,
    val visitStartTime: String,
    val visitEndTime: String,
    val requiredApproval: Boolean = false,
    val approvedBy: Long? = null,
    val createdByUserId: Long,
    val createdByRole: String? = null,
    val status: VisitStatus = VisitStatus.SCHEDULED,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    // JOIN fields
    val visitorFirstName: String? = null,
    val visitorLastName: String? = null,
    val hostFirstName: String? = null,
    val hostLastName: String? = null,
    val departmentName: String? = null,
    val approvedByFirstName: String? = null,
    val approvedByLastName: String? = null,
    val createdByFirstName: String? = null,
    val createdByLastName: String? = null
)
