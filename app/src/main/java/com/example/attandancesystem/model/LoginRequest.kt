package com.example.attandancesystem.model

data class LoginRequest(
    val enrollment_no: String,
    val device_id: String,
    //val password: String
)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val token: String?
)









