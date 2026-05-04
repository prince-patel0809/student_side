package com.example.attandancesystem.model

import com.google.gson.annotations.SerializedName

data class MarkAttendanceRequest(
    @SerializedName("lecture_id")
    val lecture_id: String,

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double,

    @SerializedName("subject_name")
    val subject_name: String?,

    @SerializedName("faculty_name")
    val faculty_name: String?
)

data class MarkAttendanceResponse(
    val success: Boolean,
    val message: String
)