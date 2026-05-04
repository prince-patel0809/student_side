package com.example.attandancesystem.ViewModel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.attandancesystem.`interface`.RetrofitClient
import com.example.attandancesystem.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val _lectures = MutableStateFlow<List<ActiveLecture>>(emptyList())
    val lectures: StateFlow<List<ActiveLecture>> = _lectures

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun fetchLecture(context: Context, lat: Double, lng: Double) {
        viewModelScope.launch {

            _loading.value = true

            try {
                Log.d("API_DEBUG", "Sending location -> $lat , $lng")

                val api = RetrofitClient.getClient(context)

                val response = api.getActiveLecture(
                    LectureRequest(lat, lng)
                )

                Log.d("API_DEBUG", "Response Code -> ${response.code()}")
                Log.d("API_DEBUG", "Response Body -> ${response.body()}")

                if (response.isSuccessful && response.body()?.success == true) {

                    val data = response.body()?.active_lectures

                    if (data != null && data.isNotEmpty()) {
                        Log.d("API_DEBUG", "Lectures Found -> $data")
                        _lectures.value = data
                        _error.value = null
                    } else {
                        Log.d("API_DEBUG", "No Lectures")
                        _lectures.value = emptyList()
                        _error.value = "No Active Lecture Found"
                    }

                } else {
                    Log.d("API_DEBUG", "API FAILED -> ${response.errorBody()?.string()}")
                    _error.value = "No Active Lecture Found"
                }

            } catch (e: Exception) {

                // ✅ FIXED LOG
                Log.e("API_DEBUG", "Network Error", e)

                _error.value = "Network Error: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }
}