package com.example.visitor_ms_v_one.controllers

import com.example.visitor_ms_v_one.config.RequireRoles
import com.example.visitor_ms_v_one.model.request.DepartmentRequest
import com.example.visitor_ms_v_one.model.response.BaseDepartmentResponse
import com.example.visitor_ms_v_one.model.response.BaseDepartmentSimpleResponse
import com.example.visitor_ms_v_one.model.response.BaseDepartmentsResponse
import com.example.visitor_ms_v_one.service.DepartmentService
import jakarta.servlet.http.HttpServletRequest
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/departments/")
@RequireRoles("ROLE_ADMIN", "ROLE_SECURITY")
class DepartmentController(private val departmentService: DepartmentService) {

    @GetMapping("/read")
    fun getAllDepartments(request: HttpServletRequest): BaseDepartmentsResponse {
        return departmentService.getAllDepartments()
    }

    @GetMapping("/read/active")
    fun getActiveDepartments(request: HttpServletRequest): BaseDepartmentsResponse {
        return departmentService.getActiveDepartments()
    }

    @GetMapping("/read/{id}")
    fun getDepartmentById(@PathVariable id: Long, request: HttpServletRequest): BaseDepartmentResponse {
        return departmentService.getDepartmentById(id)
    }

    @PostMapping("/create")
    fun createDepartment(@RequestBody request: DepartmentRequest, requestHttp: HttpServletRequest): BaseDepartmentResponse {
        return departmentService.createDepartment(request)
    }

    @PutMapping("/update/{id}")
    fun updateDepartment(@PathVariable id: Long, @RequestBody request: DepartmentRequest, requestHttp: HttpServletRequest): BaseDepartmentResponse {
        return departmentService.updateDepartment(id, request)
    }

    @DeleteMapping("/delete/{id}")
    fun deleteDepartment(@PathVariable id: Long, requestHttp: HttpServletRequest): BaseDepartmentSimpleResponse {
        return departmentService.deleteDepartment(id)
    }

    @PatchMapping("/update/{id}/activate")
    fun activateDepartment(@PathVariable id: Long, requestHttp: HttpServletRequest): BaseDepartmentResponse {
        return departmentService.activateDepartment(id)
    }

    @PatchMapping("/update/{id}/deactivate")
    fun deactivateDepartment(@PathVariable id: Long, requestHttp: HttpServletRequest): BaseDepartmentResponse {
        return departmentService.deactivateDepartment(id)
    }
}