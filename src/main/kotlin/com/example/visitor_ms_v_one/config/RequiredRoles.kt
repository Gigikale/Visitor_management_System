package com.example.visitor_ms_v_one.config

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class RequireRoles(vararg val roles: String)