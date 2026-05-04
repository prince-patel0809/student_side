package com.example.attandancesystem.model

data class LectureRequest(
    val latitude: Double,
    val longitude: Double
)

data class ActiveLecture(
    val id: String,
    val lecture_id: String,
    val subject_name: String,
    val faculty_name: String,
    val distance: Int
)

data class LectureResponse(
    val success: Boolean,
    val active_lectures: List<ActiveLecture>
)
