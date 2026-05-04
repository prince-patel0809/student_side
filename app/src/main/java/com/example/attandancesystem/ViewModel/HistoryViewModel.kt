package com.example.attandancesystem.ViewModel

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.attandancesystem.`interface`.RetrofitClient
import com.example.attandancesystem.model.HistoryItem
import kotlinx.coroutines.launch
import okhttp3.ResponseBody

class HistoryViewModel : ViewModel() {

    var historyList by mutableStateOf<List<HistoryItem>>(emptyList())
        private set

    var isLoading by mutableStateOf(true)

    var isDownloading by mutableStateOf(false)
        private set



    fun fetchHistory(
        context: Context
    ){
        viewModelScope.launch {
            try {
                val response = RetrofitClient.getClient(context).getHistory()
                if (response.isSuccessful){
                    historyList = response.body()?.history ?: emptyList()
                }
            } catch (e: Exception){
                Log.d("profile:", e.toString())
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }


    fun  downloadExcel(context: Context){
        viewModelScope.launch {
            try {
                isDownloading = true

                val response = RetrofitClient.getClient(context).downloadExcel()

                if (response.isSuccessful){
                    response.body()?.let { body ->
                        val fileUri = saveFile(context,body)
                        openFile(context,fileUri)
                    }
                }
            } catch (e: Exception){
                e.printStackTrace()
                Toast.makeText(context, "Download failed", Toast.LENGTH_SHORT).show()
            }finally {
                isDownloading = false
            }
        }
    }

    fun saveFile(context: Context, body: ResponseBody): Uri {
        val fileName = "Student_Attandance_History.xlsx"

        val resolver = context.contentResolver

        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }

        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)!!

        resolver.openOutputStream(uri).use { outputStream ->
            body.byteStream().copyTo(outputStream!!)
        }

        return uri
    }

    fun openFile(context: Context, uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(
                uri,
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            )
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
        }

        context.startActivity(intent)
    }


}