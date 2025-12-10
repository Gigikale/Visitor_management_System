package com.example.visitor_ms_v_one.service

import com.example.visitor_ms_v_one.model.entity.User
import com.example.visitor_ms_v_one.model.enums.CurrentStatus
import com.example.visitor_ms_v_one.model.request.LoginRequest
import com.example.visitor_ms_v_one.model.request.RegisterRequest
import com.example.visitor_ms_v_one.model.response.*
import com.example.visitor_ms_v_one.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service


@Service
class AuthService(
    private val userRepository: UserRepository,
    private val jwtService: JwtService,
    private val passwordEncoder: PasswordEncoder
) {

    fun register(user: RegisterRequest): BaseRegisterResponse {
        val existingUser = userRepository.findByUsername(user.username)
        if (existingUser != null) {
            return BaseRegisterResponse(400, "Username already exists", null)
        }

        val existingEmail = userRepository.findByEmail(user.email)
        if (existingEmail != null) {
            return BaseRegisterResponse(400, "Email already exists", null)
        }

        val hashedPassword = passwordEncoder.encode(user.password)

        val newUser = User(
            firstName = user.firstName,
            lastName = user.lastName,
            email = user.email,
            passwordHash = hashedPassword,
            roleId = user.role,
            username = user.username,
            currentStatus = CurrentStatus.AVAILABLE,
            currentVisitorCount = 0,
            maxVisitors = 1
        )

        val userId = userRepository.create(newUser).toLong()

        val token = jwtService.generateToken(
            userId = userId,
            email = user.email,
            roleId = user.role,
            username = user.username
        )

        val registerResponse = RegisterResponse(
            id = userId.toInt(),
            firstName = user.firstName,
            lastName = user.lastName,
            username = user.username,
            email = user.email,
            role = user.role,
            token = token
        )

        return BaseRegisterResponse(201, "User registered successfully", registerResponse)
    }

    fun login(user: LoginRequest): BaseLoginResponse {
        val existingUser = userRepository.findByUsername(user.username)
            ?: return BaseLoginResponse(401, "Invalid username or password", null)

        val isPasswordValid = passwordEncoder.matches(user.password, existingUser.passwordHash)
        if (!isPasswordValid) {
            return BaseLoginResponse(401, "Invalid username or password", null)
        }

        val token = jwtService.generateToken(
            userId = existingUser.id,
            email = existingUser.email,
            roleId = existingUser.roleId,
            username = existingUser.username
        )

        return BaseLoginResponse(
            200,
            "Login successful",
            data = LoginResponse(
                token,
                LoginUserResponse(
                    existingUser.id.toInt(),
                    existingUser.username,
                    existingUser.email,
                    existingUser.roleId,
                    existingUser.firstName,
                    existingUser.lastName
                )
            )
        )
    }
}