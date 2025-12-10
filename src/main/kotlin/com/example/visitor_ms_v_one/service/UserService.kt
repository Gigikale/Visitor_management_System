package com.example.visitor_ms_v_one.service

import com.example.visitor_ms_v_one.model.entity.User
import com.example.visitor_ms_v_one.model.enums.CurrentStatus
import com.example.visitor_ms_v_one.model.request.CreateUserRequest
import com.example.visitor_ms_v_one.model.request.UpdateUserRequest
import com.example.visitor_ms_v_one.model.response.AuthUserResponse
import com.example.visitor_ms_v_one.model.response.BaseUserResponse
import com.example.visitor_ms_v_one.model.response.BaseUsersResponse
import com.example.visitor_ms_v_one.model.response.UserResponse
import com.example.visitor_ms_v_one.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) {

    // Get all users - now returns BaseUsersResponse
    fun getAllUsers(): BaseUsersResponse {
        return try {
            val users = userRepository.findAll()
            val userResponses = users.map { user -> toUserResponse(user) }

            BaseUsersResponse(
                code = 200,
                message = "Users retrieved successfully",
                data = userResponses
            )
        } catch (e: Exception) {
            BaseUsersResponse(500, "Failed to retrieve users: ${e.message}", null)
        }
    }

    // Get user by ID - returns BaseUserResponse (single user)
    fun getUserById(id: Long): BaseUserResponse {
        return try {
            val user = userRepository.findById(id)
            if (user != null) {
                BaseUserResponse(
                    code = 200,
                    message = "User retrieved successfully",
                    data = toUserResponse(user)
                )
            } else {
                BaseUserResponse(404, "User not found", null)
            }
        } catch (e: Exception) {
            BaseUserResponse(500, "Failed to retrieve user: ${e.message}", null)
        }
    }

    // Create new user - returns BaseUserResponse (single user)
    fun createUser(request: CreateUserRequest): BaseUserResponse {
        return try {
            // Check if username exists
            userRepository.findByUsername(request.username)?.let {
                return BaseUserResponse(409, "Username already exists", null)
            }

            // Check if email exists
            userRepository.findByEmail(request.email)?.let {
                return BaseUserResponse(409, "Email already exists", null)
            }


            val hashedPassword = passwordEncoder.encode(request.password)

            // Create user entity - FIXED currentStatus
            val user = User(
                firstName = request.firstName.trim(),
                lastName = request.lastName.trim(),
                email = request.email.trim().lowercase(),
                passwordHash = hashedPassword,
                roleId = request.role,
                username = request.username.trim().lowercase(),
                currentStatus = CurrentStatus.AVAILABLE,
                currentVisitorCount = 0,
                maxVisitors = 1,
                nextAvailableTime = Instant.now().toString(),
            )

            // Save user
            val userId = userRepository.create(user)

            // Get the created user to return in response
            val createdUser = userRepository.findById(userId.toLong())
            if (createdUser != null) {
                BaseUserResponse(
                    code = 201,
                    message = "User created successfully",
                    data = toUserResponse(createdUser)
                )
            } else {
                BaseUserResponse(201, "User created successfully", null)
            }
        } catch (e: Exception) {
            BaseUserResponse(500, "Failed to create user: ${e.message}", null)
        }
    }

    // Update user - returns BaseUserResponse (single user)
    fun updateUser(id: Long, request: UpdateUserRequest): BaseUserResponse {
        return try {
            val existingUser = userRepository.findById(id)
                ?: return BaseUserResponse(404, "User not found", null)

            // Check if new username is taken by another user
            if (request.username != existingUser.username) {
                userRepository.findByUsername(request.username)?.let {
                    return BaseUserResponse(409, "Username already taken", null)
                }
            }

            // Check if new email is taken by another user
            if (request.email != existingUser.email) {
                userRepository.findByEmail(request.email)?.let {
                    return BaseUserResponse(409, "Email already taken", null)
                }
            }


            // Update user
            val updatedUser = existingUser.copy(
                firstName = request.firstName.trim(),
                lastName = request.lastName.trim(),
                email = request.email.trim().lowercase(),
                username = request.username.trim().lowercase(),
                roleId = request.role,
            )

            val success = userRepository.update(updatedUser)

            if (success) {
                // Get the updated user to return in response
                val user = userRepository.findById(id)
                BaseUserResponse(200, "User updated successfully", data = user?.let { toUserResponse(it) })
            } else {
                BaseUserResponse(500, "Failed to update user", null)
            }
        } catch (e: Exception) {
            BaseUserResponse(500, "Failed to update user: ${e.message}", null)
        }
    }

    fun loadUserByEmail(email: String): User? {
        return userRepository.findByEmail(email)
    }

    // Delete user - returns BaseUserResponse (no data needed)
    fun deleteUser(id: Long): BaseUserResponse {
        return try {
            val success = userRepository.deleteById(id)
            if (success) {
                BaseUserResponse(200, "User deleted successfully", null)
            } else {
                BaseUserResponse(404, "User not found", null)
            }
        } catch (e: Exception) {
            BaseUserResponse(500, "Failed to delete user: ${e.message}", null)
        }
    }

    // Helper method to convert User entity to UserResponse
    private fun toUserResponse(user: User): UserResponse {
        return UserResponse(
            id = user.id,
            firstName = user.firstName,
            lastName = user.lastName,
            email = user.email,
            role = user.roleId,
            username = user.username
        )
    }

    // Helper method to convert User entity to AuthUserResponse
    private fun toAuthUserResponse(user: User): AuthUserResponse {
        return AuthUserResponse(
            id = user.id,
            firstName = user.firstName,
            lastName = user.lastName,
            email = user.email,
            role = user.roleId,
            username = user.username
        )
    }
}