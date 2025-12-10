package com.example.visitor_ms_v_one.model.response

import com.example.visitor_ms_v_one.model.entity.VisitorWithHost
import com.example.visitor_ms_v_one.model.enums.IdType
import com.example.visitor_ms_v_one.model.enums.VisitPurpose
import com.example.visitor_ms_v_one.model.enums.VisitStatus


data class VisitorResponse (
    val id: Long,
    val firstName: String,
    val lastName: String,
    val email: String?,
    val phone: String?,
    val company: String?,
    val idNumber: String?,
    val idType: IdType,
    val purpose: VisitPurpose,
    val hostId: Long,
    val hostName: String?,
    val checkInTime: String,
    val checkOutTime: String,
    val status: VisitStatus,
    val notes: String?,
    val createdAt: String? = null
)

data class CurrentVisitorResponse (
    val id: Long,
    val firstName: String,
    val lastName: String,
    val company: String?,
    val purpose: VisitPurpose,
    val hostName: String?,
    val checkInTime: String,
    val notes: String?

)

data class BaseVisitorResponse(
    val code: Int,
    val message: String,
    val data: VisitorWithHost?
)

// For multiple visitors responses
data class BaseVisitorsResponse(
    val code: Int,
    val message: String,
    val data: List<VisitorWithHost>?
)

// For current visitors responses
data class BaseCurrentVisitorsResponse(
    val code: Int,
    val message: String,
    val data: List<CurrentVisitorResponse>? = null
)

// For simple success responses (no data needed)
data class BaseVisitorSimpleResponse(
    val code: Int,
    val message: String
)
