package com.example.attandancesystem.`interface`



import com.example.attandancesystem.model.HistoryResponse
import com.example.attandancesystem.model.LectureRequest
import com.example.attandancesystem.model.LectureResponse
import com.example.attandancesystem.model.LoginRequest
import com.example.attandancesystem.model.LoginResponse
import com.example.attandancesystem.model.MarkAttendanceRequest
import com.example.attandancesystem.model.MarkAttendanceResponse
import com.example.attandancesystem.model.ProfileResponse
import com.example.attandancesystem.model.RegisterRequest
import com.example.attandancesystem.model.RegisterResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Streaming

interface ApiService {
    @POST("student/register")
    suspend fun register(
        @Body body: RegisterRequest
    ): Response<RegisterResponse>

    @POST("student/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>


    @POST("lectures/dashboard/student")
    suspend fun getActiveLecture(
        @Body request: LectureRequest
    ): Response<LectureResponse>

    @POST("attendance/mark")
    suspend fun markAttendance(
//        @Header("Authorization") token: String,
        @Body request: MarkAttendanceRequest
    ): Response<MarkAttendanceResponse>

    @GET("attendance/history/30days")
    suspend fun getHistory(): Response<HistoryResponse>

    @GET("attendance/history/excel")
    @Streaming
    suspend fun downloadExcel(): Response<ResponseBody>

    @GET("student/profile")
    suspend fun getProfile(): Response<ProfileResponse>

}