package com.example.visitor_ms_v_one.config

object AuthorizationUtil {

    fun hasRequiredRole(requiredRoles: Array<out String>, userRoles: List<String>): Boolean {
        return userRoles.any { it in requiredRoles }
    }
}