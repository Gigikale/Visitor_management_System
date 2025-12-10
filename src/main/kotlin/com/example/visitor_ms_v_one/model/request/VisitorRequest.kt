package com.example.visitor_ms_v_one.model.request

import com.example.visitor_ms_v_one.model.enums.IdType
import com.example.visitor_ms_v_one.model.enums.VisitPurpose

data class CreateVisitorRequest (
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String,
    val company: String,
    val idNumber: String,
    val idType: String,
    val purpose: VisitPurpose,
    val hostId: Long,
    val notes: String,
)

data class UpdateVisitorRequest (
    val firstName: String,
    val lastName: String,
    val email: String? = null,
    val phone: String? = null,
    val company: String? = null,
    val idNumber: String? = null,
    val idType: IdType = IdType.NATIONAL_ID,
    val purpose: VisitPurpose,
    val hostId: Long,
    val notes: String? = null
)

data class CheckOutRequest (
    val id: Long
)