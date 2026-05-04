package com.example.attandancesystem.ViewModel

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.attandancesystem.`interface`.RetrofitClient
import com.example.attandancesystem.model.MarkAttendanceRequest
import com.example.attandancesystem.services.SessionManager

import kotlinx.coroutines.launch


class AttendanceViewModel : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var markedLectureId by mutableStateOf<String?>(null)
        private set
    fun markAttendance(
        context: Context,
        lectureId: String,
        lat: Double,
        lng: Double,
        faculty: String?,
        subject: String?
    ){
       viewModelScope.launch {
           try {
               isLoading = true

               val token = SessionManager.getToken(context)

               if (token.isNullOrEmpty()){
                   Toast.makeText(context,"Please login Again", Toast.LENGTH_SHORT).show()
                   return@launch
               }



               val response = RetrofitClient.getClient(context).markAttendance(
//                   /*"Bearer $token"*/"Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpZCI6IjQ0YjlhNzE4LTY1ODMtNGI4NS1hNGZlLWFhMzJjNjM0YjllNCIsInJvbGUiOiJzdHVkZW50IiwiaWF0IjoxNzc0NDE3NzU1LCJleHAiOjE3NzUwMjI1NTV9.Ul9TngrMXROX1ZliLT9j7_jntKOeXod9Skq3HptidkY",
                   MarkAttendanceRequest(
                       lecture_id = lectureId,
                       latitude = lat,
                       longitude = lng,
                       subject_name = subject,
                       faculty_name = faculty,
                   )
               )


               if (response.isSuccessful) {

                   val body = response.body()

                   Toast.makeText(context, body?.message ?: "Successfully Marked", Toast.LENGTH_SHORT).show()

                   if (body?.success == true) {
                       markedLectureId = lectureId
                   }

               }else {
                   val errorBody = response.errorBody()?.string()
                   Log.e("API_ERROR", "Error Body: $errorBody")

                   Toast.makeText(context, errorBody ?: "Unknown error", Toast.LENGTH_LONG).show()
               }



               }catch (e: Exception){
               Log.e("API_ERROR", e.toString())
               Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
           } finally {
               isLoading = false
           }
       }
    }

    fun resetAttendanceState() {
        markedLectureId = null
    }
}