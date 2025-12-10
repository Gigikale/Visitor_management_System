package com.example.visitor_ms_v_one.model.entity

import com.example.visitor_ms_v_one.model.enums.IdType
import com.example.visitor_ms_v_one.model.enums.VisitPurpose



data class Visitor (
    val id: Long = 0,
    var firstName: String,
    var lastName: String,
    var email: String,
    var phone: String,
    var company: String? = null,
    var idNumber: String,
    var idType: IdType,
    var purpose: VisitPurpose,
    var hostId: Long,
    val checkInTime: String? = null,
    val checkOutTime: String? = null,
    val status: String,
    var notes: String? = null,
    val createdAt: String? = null,
    var updatedAt: String? = null,
)

data class VisitorWithHost (
    val id: Long = 0,
    var firstName: String,
    var lastName: String,
    var email: String,
    var phone: String,
    var company: String? = null,
    var idNumber: String,
    var idType: IdType,
    var purpose: VisitPurpose,
    var hostId: Long,
    val checkInTime: String? = null,
    val checkOutTime: String? = null,
    val status: String,
    var notes: String? = null,
    val createdAt: String? = null,
    var updatedAt: String? = null,
    var hostFirstName: String,
    var hostLastName: String
)
