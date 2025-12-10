package com.example.visitor_ms_v_one.controllers


import com.example.visitor_ms_v_one.model.request.LoginRequest
import com.example.visitor_ms_v_one.model.request.RegisterRequest
import com.example.visitor_ms_v_one.model.response.BaseLoginResponse
import com.example.visitor_ms_v_one.model.response.BaseRegisterResponse
import com.example.visitor_ms_v_one.service.AuthService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(private val authService: AuthService ) {

    @PostMapping("/register")
    fun register(@RequestBody request: RegisterRequest): BaseRegisterResponse {
        return authService.register(request)
    }

    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): BaseLoginResponse {
        return authService.login(request)
    }
}