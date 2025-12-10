package com.example.visitor_ms_v_one.controllers

import com.example.visitor_ms_v_one.config.RequireRoles
import com.example.visitor_ms_v_one.config.UserContext
import com.example.visitor_ms_v_one.model.request.CreateUserRequest
import com.example.visitor_ms_v_one.model.request.UpdateUserRequest
import com.example.visitor_ms_v_one.model.response.BaseUserResponse
import com.example.visitor_ms_v_one.model.response.BaseUsersResponse
import com.example.visitor_ms_v_one.service.UserService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/users")
@RequireRoles("ROLE_ADMIN") // ← Interceptor will enforce this
class UserController(private val userService: UserService) {

    private val currentUserRoles: List<String> get() = UserContext.currentUserRoles()

    @GetMapping("/read")
    fun getAllUsers(): BaseUsersResponse {
        return userService.getAllUsers()
    }

    @GetMapping("/read/{id}")
    fun getUserById(@PathVariable id: Long): BaseUserResponse {
        return userService.getUserById(id)
    }

    @PostMapping("/create")
    fun createUser(@RequestBody request: CreateUserRequest): BaseUserResponse {
        return userService.createUser(request)
    }

    @PutMapping("/update/{id}")
    fun updateUser(
        @PathVariable id: Long,
        @RequestBody request: UpdateUserRequest
    ): BaseUserResponse {
        return userService.updateUser(id, request)
    }

    @DeleteMapping("/delete/{id}")
    @RequireRoles("ROLE_ADMIN") // ← Only admins can delete
    fun deleteUser(@PathVariable id: Long): BaseUserResponse {
        if ("ROLE_ADMIN" !in currentUserRoles) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Only admins can delete users")
        }
        return userService.deleteUser(id)
    }
}