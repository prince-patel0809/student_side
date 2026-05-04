package com.example.attandancesystem.ViewModel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.attandancesystem.`interface`.RetrofitClient
import com.example.attandancesystem.model.LoginRequest
import com.example.attandancesystem.services.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    fun login(
        context: Context,
        enrollment: String,
        deviceId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {

            try {
                val response = RetrofitClient.getClient(context).login(
                    LoginRequest(
                        enrollment_no = enrollment,
                        device_id = deviceId   // ✅ MATCH BACKEND KEY
                    )
                )

                if (response.isSuccessful && response.body()?.success == true) {
                    val token = response.body()?.token

                    // 🔥 SAVE TOKEN HERE
                    token?.let {
                        SessionManager.saveToken(context, it)
                    }
                    onSuccess()
                } else {
                    onError(response.body()?.message ?: "Login failed")
                }

                Log.d("TAG", "login: ${response.body()} ")
                Log.d("TAG", "login: ${response.body()?.message} ")
                Log.d("TAG", "login: ${deviceId} ")

            } catch (e: Exception) {
                onError(e.message ?: "Error")
            }
        }
    }
}