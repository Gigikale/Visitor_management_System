//package com.example.visitor_ms_v_one.controllers
//
//import com.example.visitor_ms_v_one.model.response.BasePermissionCheckResponse
//import com.example.visitor_ms_v_one.model.response.BasePermissionResponse
//import com.example.visitor_ms_v_one.model.response.BasePermissionsResponse
//import com.example.visitor_ms_v_one.model.response.BaseUserPermissionsResponse
//import com.example.visitor_ms_v_one.service.PermissionService
//import jakarta.servlet.http.HttpServletRequest
//import org.springframework.web.bind.annotation.*
//
//@RestController
//@RequestMapping("/api/admin/permissions")
//// @JwtGuard(requiredPermission = "MANAGE_PERMISSIONS")
//class PermissionManagementController(
//    private val permissionService: PermissionService
//) {
//
//    @GetMapping("/read")
//    fun getAllPermissions(request: HttpServletRequest): BasePermissionsResponse {
//     //   val currentUserId = request.getAttribute(JwtPermissionFilter.CURRENT_USER_ID) as Long
//        return permissionService.getAllPermissions()
//    }
//
//    @GetMapping("/read/{moduleId}")
//    fun getPermissionsByModule(@PathVariable moduleId: Long, request: HttpServletRequest): BasePermissionsResponse {
//      //  val currentUserId = request.getAttribute(JwtPermissionFilter.CURRENT_USER_ID) as Long
//        return permissionService.getPermissionsByModule(moduleId)
//    }
//
//    @GetMapping("/read/user/{userId}")
//    fun getUserPermissions(@PathVariable userId: Long, request: HttpServletRequest): BaseUserPermissionsResponse {
//     //   val currentUserId = request.getAttribute(JwtPermissionFilter.CURRENT_USER_ID) as Long
//        return permissionService.getUserPermissions(userId)
//    }
//
//    @GetMapping("/read/check")
//    fun checkPermission(
//        @RequestParam userId: Long,
//        @RequestParam permissionName: String,
//        request: HttpServletRequest
//    ): BasePermissionCheckResponse {
//     //   val currentUserId = request.getAttribute(JwtPermissionFilter.CURRENT_USER_ID) as Long
//        return permissionService.checkUserPermission(userId, permissionName)
//    }
//
//    @GetMapping("/read/{id}")
//    fun getPermissionById(@PathVariable id: Long, request: HttpServletRequest): BasePermissionResponse {
//     //   val currentUserId = request.getAttribute(JwtPermissionFilter.CURRENT_USER_ID) as Long
//        return permissionService.getPermissionById(id)
//    }
//}