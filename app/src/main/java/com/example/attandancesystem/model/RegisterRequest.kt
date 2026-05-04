package com.example.attandancesystem.model

data class RegisterRequest(
    val name: String,
    val enrollment_no: String,
    val device_id: String
)

data class RegisterResponse(
    val success: Boolean,
    val message: String,
    val token: String?,
    val student_id: String?
)



//faculty

data class FacultyRegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val college_name: String
)


data class FacultyResponseRequest(
    val success: Boolean,
    val message: String,
    val token: String,
    val faculty_id: String
)
