package com.example.visitor_ms_v_one.model.response

data class CheckHostResponse(
    val isAvailable: Boolean,
    val message: String,
    val nextAvailableTime: String? = null
)

data class HostBaseResponse (
    val code: Int,
    val message: String,
)

data class BaseDataResponse (
    val code: Int,
    val message: String,
    val data: Any?
)
