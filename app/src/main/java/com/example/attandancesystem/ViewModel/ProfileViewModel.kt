package com.example.attandancesystem.ViewModel

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.attandancesystem.`interface`.RetrofitClient
import com.example.attandancesystem.model.ProfileResponse
import kotlinx.coroutines.launch

class ProfileViewModel: ViewModel() {
    var profile by mutableStateOf<ProfileResponse?>(null)
        private set

    var isProfileLoading by mutableStateOf(true)
        private set

    fun fetchProfile(context: Context){
        viewModelScope.launch {
            try {
                isProfileLoading = true

                val response = RetrofitClient.getClient(context).getProfile()

                if (response.isSuccessful){
                    profile = response.body()
                }
            } catch (e: Exception){
                e.printStackTrace()

            } finally {
                isProfileLoading = false
            }
        }

    }
}