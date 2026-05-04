package com.example.attandancesystem.model

data class HistoryResponse(
    val success: Boolean,
    val count: Int,
    val history: List<HistoryItem>
)

data class HistoryItem(
    val subject_name: String,
    val faculty_name: String,
    val status: String,
    val distance: Int,
    val marked_at: String
)
