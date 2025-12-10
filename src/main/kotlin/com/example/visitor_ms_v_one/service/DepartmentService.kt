package com.example.visitor_ms_v_one.service

import com.example.visitor_ms_v_one.model.entity.Department
import com.example.visitor_ms_v_one.model.request.DepartmentRequest
import com.example.visitor_ms_v_one.model.response.BaseDepartmentResponse
import com.example.visitor_ms_v_one.model.response.BaseDepartmentSimpleResponse
import com.example.visitor_ms_v_one.model.response.BaseDepartmentsResponse
import com.example.visitor_ms_v_one.model.response.DepartmentResponse
import com.example.visitor_ms_v_one.repository.DepartmentRepository
import org.springframework.stereotype.Service


@Service
class DepartmentService(private val departmentRepository: DepartmentRepository) {

    // Get all departments - returns BaseDepartmentsResponse
    fun getAllDepartments(): BaseDepartmentsResponse {
        return try {
            val departments = departmentRepository.findAll()
            val departmentResponses = departments.map { department -> toDepartmentResponse(department) }

            BaseDepartmentsResponse(
                code = 200,
                message = "Departments retrieved successfully",
                data = departmentResponses
            )
        } catch (e: Exception) {
            BaseDepartmentsResponse(500, "Failed to retrieve departments: ${e.message}", null)
        }
    }

    // Get active departments - returns BaseDepartmentsResponse
    fun getActiveDepartments(): BaseDepartmentsResponse {
        return try {
            val departments = departmentRepository.findAllActive()
            val departmentResponses = departments.map { department -> toDepartmentResponse(department) }

            BaseDepartmentsResponse(
                code = 200,
                message = "Active departments retrieved successfully",
                data = departmentResponses
            )
        } catch (e: Exception) {
            BaseDepartmentsResponse(500, "Failed to retrieve active departments: ${e.message}", null)
        }
    }

    // Get department by ID - returns BaseDepartmentResponse
    fun getDepartmentById(id: Long): BaseDepartmentResponse {
        return try {
            val department = departmentRepository.findById(id)
            if (department != null) {
                BaseDepartmentResponse(
                    code = 200,
                    message = "Department retrieved successfully",
                    data = toDepartmentResponse(department)
                )
            } else {
                BaseDepartmentResponse(404, "Department not found", null)
            }
        } catch (e: Exception) {
            BaseDepartmentResponse(500, "Failed to retrieve department: ${e.message}", null)
        }
    }

    // Create new department - returns BaseDepartmentResponse
    fun createDepartment(request: DepartmentRequest): BaseDepartmentResponse {
        return try {
            // Check if department code exists
            departmentRepository.findByDeptCode(request.deptCode)?.let {
                return BaseDepartmentResponse(409, "Department code already exists", null)
            }

            // Check if department name exists
            departmentRepository.findByDeptName(request.deptName)?.let {
                return BaseDepartmentResponse(409, "Department name already exists", null)
            }

            // Create department entity
            val department = Department(
                deptName = request.deptName.trim(),
                deptCode = request.deptCode.trim().uppercase(),
                isActive = true,
            )

            // Save department
            val departmentId = departmentRepository.create(department)

            // Get the created department to return in response
            val createdDepartment = departmentRepository.findById(departmentId)
            if (createdDepartment != null) {
                BaseDepartmentResponse(
                    code = 201,
                    message = "Department created successfully",
                    data = toDepartmentResponse(createdDepartment)
                )
            } else {
                BaseDepartmentResponse(201, "Department created successfully", null)
            }
        } catch (e: Exception) {
            BaseDepartmentResponse(500, "Failed to create department: ${e.message}", null)
        }
    }

    // Update department - returns BaseDepartmentResponse
    fun updateDepartment(id: Long, request: DepartmentRequest): BaseDepartmentResponse {
        return try {
            val existingDepartment = departmentRepository.findById(id)
                ?: return BaseDepartmentResponse(404, "Department not found", null)

            // Check if new department code is taken by another department
            if (request.deptCode != existingDepartment.deptCode) {
                departmentRepository.findByDeptCode(request.deptCode)?.let {
                    return BaseDepartmentResponse(409, "Department code already taken", null)
                }
            }

            // Check if new department name is taken by another department
            if (request.deptName != existingDepartment.deptName) {
                departmentRepository.findByDeptName(request.deptName)?.let {
                    return BaseDepartmentResponse(409, "Department name already taken", null)
                }
            }

            // Update department
            val updatedDepartment = existingDepartment.copy(
                deptName = request.deptName.trim(),
                deptCode = request.deptCode.trim().uppercase(),
            )

            val success = departmentRepository.update(updatedDepartment)

            if (success) {
                // Get the updated department to return in response
                val department = departmentRepository.findById(id)
                BaseDepartmentResponse(
                    code = 200,
                    message = "Department updated successfully",
                    data = department?.let { toDepartmentResponse(it) }
                )
            } else {
                BaseDepartmentResponse(500, "Failed to update department", null)
            }
        } catch (e: Exception) {
            BaseDepartmentResponse(500, "Failed to update department: ${e.message}", null)
        }
    }

    // Delete department - returns BaseDepartmentSimpleResponse
    fun deleteDepartment(id: Long): BaseDepartmentSimpleResponse {
        return try {
            val success = departmentRepository.deleteById(id)
            if (success) {
                BaseDepartmentSimpleResponse(200, "Department deleted successfully")
            } else {
                BaseDepartmentSimpleResponse(404, "Department not found")
            }
        } catch (e: Exception) {
            BaseDepartmentSimpleResponse(500, "Failed to delete department: ${e.message}")
        }
    }

    // Activate department - returns BaseDepartmentResponse
    fun activateDepartment(id: Long): BaseDepartmentResponse {
        return try {
            val existingDepartment = departmentRepository.findById(id)
                ?: return BaseDepartmentResponse(404, "Department not found", null)

            val activatedDepartment = existingDepartment.copy(
                isActive = true,
            )

            val success = departmentRepository.update(activatedDepartment)

            if (success) {
                // Get the activated department to return in response
                val department = departmentRepository.findById(id)
                BaseDepartmentResponse(
                    code = 200,
                    message = "Department activated successfully",
                    data = department?.let { toDepartmentResponse(it) }
                )
            } else {
                BaseDepartmentResponse(500, "Failed to activate department", null)
            }
        } catch (e: Exception) {
            BaseDepartmentResponse(500, "Failed to activate department: ${e.message}", null)
        }
    }

    // Deactivate department - returns BaseDepartmentResponse
    fun deactivateDepartment(id: Long): BaseDepartmentResponse {
        return try {
            val existingDepartment = departmentRepository.findById(id)
                ?: return BaseDepartmentResponse(404, "Department not found", null)

            val deactivatedDepartment = existingDepartment.copy(
                isActive = false,
            )

            val success = departmentRepository.update(deactivatedDepartment)

            if (success) {
                // Get the deactivated department to return in response
                val department = departmentRepository.findById(id)
                BaseDepartmentResponse(
                    code = 200,
                    message = "Department deactivated successfully",
                    data = department?.let { toDepartmentResponse(it) }
                )
            } else {
                BaseDepartmentResponse(500, "Failed to deactivate department", null)
            }
        } catch (e: Exception) {
            BaseDepartmentResponse(500, "Failed to deactivate department: ${e.message}", null)
        }
    }

    // Helper method to convert Department entity to DepartmentResponse
    private fun toDepartmentResponse(department: Department): DepartmentResponse {
        return DepartmentResponse(
            id = department.id,
            deptName = department.deptName,
            deptCode = department.deptCode,
            isActive = department.isActive
        )
    }
}

