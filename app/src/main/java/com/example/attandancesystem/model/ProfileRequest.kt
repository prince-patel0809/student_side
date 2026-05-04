package com.example.attandancesystem.model

data class ProfileResponse(
    val success: Boolean,
    val student: Student,
    val attendance_overview: AttendanceOverview,
    val subjects: List<Subject>
)

data class Student(
    val name: String,
    val enrollment_no: String,
    val device_id: String
)

data class AttendanceOverview(
    val total_subjects: Int,
    val total_attended: Int,
    val percentage: Int
)

data class Subject(
    val subject_id: String,
    val subject_name: String,
    val attended: Int
)
