//package com.example.visitor_ms_v_one.controllers
//import com.example.visitor_ms_v_one.config.JwtGuard
//import com.example.visitor_ms_v_one.config.JwtPermissionFilter
//import com.example.visitor_ms_v_one.model.request.CreateRoleRequest
//import com.example.visitor_ms_v_one.model.request.UpdateRoleRequest
//import com.example.visitor_ms_v_one.model.response.*
//import com.example.visitor_ms_v_one.service.RoleService
//import jakarta.servlet.http.HttpServletRequest
//import org.springframework.web.bind.annotation.*
//
//@RestController
//@RequestMapping("/api/admin/roles")
//@JwtGuard(requiredPermission = "MANAGE_ROLES")
//class RoleManagementController(
//    private val roleService: RoleService
//) {
//
//    @GetMapping("/read")
//    fun getAllRoles(request: HttpServletRequest): BaseRolesResponse {
//        val currentUserId = request.getAttribute(JwtPermissionFilter.CURRENT_USER_ID) as Long
//        return roleService.getAllRoles()
//    }
//
//    @GetMapping("/read/{id}")
//    fun getRoleById(@PathVariable id: Long, request: HttpServletRequest): BaseRoleResponse {
//        val currentUserId = request.getAttribute(JwtPermissionFilter.CURRENT_USER_ID) as Long
//        return roleService.getRoleById(id)
//    }
//
//    @PostMapping("/create")
//    fun createRole(@RequestBody request: CreateRoleRequest, requestHttp: HttpServletRequest): BaseRoleResponse {
//        val currentUserId = requestHttp.getAttribute(JwtPermissionFilter.CURRENT_USER_ID) as Long
//        return roleService.createRole(request)
//    }
//
//    @PutMapping("/update/{id}")
//    fun updateRole(@PathVariable id: Long, @RequestBody request: UpdateRoleRequest, requestHttp: HttpServletRequest): BaseRoleResponse {
//        val currentUserId = requestHttp.getAttribute(JwtPermissionFilter.CURRENT_USER_ID) as Long
//        return roleService.updateRole(id, request)
//    }
//
//    @DeleteMapping("/update/{id}")
//    fun deleteRole(@PathVariable id: Long, requestHttp: HttpServletRequest): BaseRoleSimpleResponse {
//        val currentUserId = requestHttp.getAttribute(JwtPermissionFilter.CURRENT_USER_ID) as Long
//        return roleService.deleteRole(id)
//    }
//
//    @GetMapping("/read/{id}/permissions")
//    fun getRolePermissions(@PathVariable id: Long, requestHttp: HttpServletRequest): BaseRolePermissionsResponse {
//        val currentUserId = requestHttp.getAttribute(JwtPermissionFilter.CURRENT_USER_ID) as Long
//        return roleService.getRolePermissions(id)
//    }
//
//    @PostMapping("/{id}/permissions/{permissionId}")
//    fun assignPermissionToRole(
//        @PathVariable id: Long,
//        @PathVariable permissionId: Long,
//        requestHttp: HttpServletRequest
//    ): BaseRoleSimpleResponse {
//        val currentUserId = requestHttp.getAttribute(JwtPermissionFilter.CURRENT_USER_ID) as Long
//        return roleService.assignPermissionToRole(id, permissionId)
//    }
//
//    @DeleteMapping("/delete/{id}/permissions/{permissionId}")
//    fun removePermissionFromRole(
//        @PathVariable id: Long,
//        @PathVariable permissionId: Long,
//        requestHttp: HttpServletRequest
//    ): BaseRoleSimpleResponse {
//        val currentUserId = requestHttp.getAttribute(JwtPermissionFilter.CURRENT_USER_ID) as Long
//        return roleService.removePermissionFromRole(id, permissionId)
//    }
//}