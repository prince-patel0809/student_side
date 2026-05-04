import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.attandancesystem.`interface`.RetrofitClient
import com.example.attandancesystem.model.RegisterRequest
import com.example.attandancesystem.services.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    fun register(
        context: Context,
        name: String,
        enrollment: String,
        deviceId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {

        viewModelScope.launch {

            _loading.value = true

            try {
                val api = RetrofitClient.getClient(context)

                val response = api.register(
                    RegisterRequest(
                        name = name,
                        enrollment_no = enrollment,
                        device_id = deviceId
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
                    onError(response.body()?.message ?: "Registration Failed")
                }

                Log.d("TAG", "register: ${response.body()} ")
                Log.d("TAG", "register: ${response.body()?.message} ")
                Log.d("TAG", "register: ${deviceId} ")

            } catch (e: Exception) {
                Log.d("REGISTER_ERROR", "${e.message}")
                onError("Network Error")
            } finally {
                _loading.value = false
            }
        }
    }
}