package com.example.visitor_ms_v_one.config

import com.example.visitor_ms_v_one.service.JwtService
import com.example.visitor_ms_v_one.service.UserService
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.web.method.HandlerMethod

@Component
class CustomAuthInterceptor(
    private val jwtService: JwtService,
    private val userService: UserService
) : HandlerInterceptor {

    override fun preHandle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any
    ): Boolean {

        val header = request.getHeader("Authorization")

        if (header == null || !header.startsWith("Bearer ")) {
            response.status = HttpServletResponse.SC_UNAUTHORIZED
            response.writer.write("Missing or invalid Authorization header")
            return false
        }

        val token = header.substring(7)

        try {
            // Validate token
            if (!jwtService.validateToken(token)) {
                response.status = HttpServletResponse.SC_UNAUTHORIZED
                response.writer.write("Invalid or expired token")
                return false
            }

            // Extract fields
            val email = jwtService.extractEmail(token)
            val roles: List<String> = jwtService.extractRoles(token) ?: emptyList()

            if (email.isNullOrBlank()) {
                response.status = HttpServletResponse.SC_UNAUTHORIZED
                response.writer.write("Invalid token payload (missing email)")
                return false
            }

            // Load user
            val user = userService.loadUserByEmail(email)
                ?: throw Exception("User not found")

            val authenticatedUser = AuthenticatedUser(
                id = user.id,
                email = user.email,
                roles = roles
            )

            // Store in ThreadLocal
            UserContext.set(authenticatedUser)

            val method = (handler as? HandlerMethod) ?: return true

            // Method-level @RequireRoles
            val methodAnnotation = method.getMethodAnnotation(RequireRoles::class.java)
            if (methodAnnotation != null) {
                val requiredRoles = methodAnnotation.roles
                if (!authenticatedUser.roles.any { it in requiredRoles }) {
                    response.status = HttpServletResponse.SC_FORBIDDEN
                    response.writer.write("Forbidden: insufficient privileges")
                    return false
                }
                return true
            }

            // Controller-level @RequireRoles
            val classAnnotation = method.beanType.getAnnotation(RequireRoles::class.java)
            if (classAnnotation != null) {
                val requiredRoles = classAnnotation.roles
                if (!authenticatedUser.roles.any { it in requiredRoles }) {
                    response.status = HttpServletResponse.SC_FORBIDDEN
                    response.writer.write("Forbidden: insufficient privileges")
                    return false
                }
            }

            return true
        }
        catch (e: Exception) {
            e.printStackTrace()
            response.status = HttpServletResponse.SC_UNAUTHORIZED
            response.writer.write("Authentication error: ${e.message}")
            return false
        }
    }

    // Clean ThreadLocal after request completes
    override fun afterCompletion(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any,
        ex: Exception?
    ) {
        UserContext.clear()
    }
}