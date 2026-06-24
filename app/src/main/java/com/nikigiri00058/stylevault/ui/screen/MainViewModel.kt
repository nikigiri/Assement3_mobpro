package com.nikigiri00058.stylevault.ui.screen

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nikigiri00058.stylevault.model.Pakaian
import com.nikigiri00058.stylevault.model.PakaianRequest
import com.nikigiri00058.stylevault.model.PakaianUpdate
import com.nikigiri00058.stylevault.network.PakaianApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.util.UUID

class MainViewModel : ViewModel() {

    var data = mutableStateOf(emptyList<Pakaian>())
        private set

    private val _status = MutableStateFlow(PakaianApi.ApiStatus.LOADING)
    val status: StateFlow<PakaianApi.ApiStatus> = _status

    var errorMessage = mutableStateOf<String?>(null)
        private set

    fun retrieveData(userId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if (userId.isBlank()) {
                data.value = emptyList()
                _status.value = PakaianApi.ApiStatus.SUCCESS
                return@launch
            }

            _status.value = PakaianApi.ApiStatus.LOADING

            try {
                data.value = PakaianApi.service.getPakaian(
                    userId = "eq.$userId"
                )
                _status.value = PakaianApi.ApiStatus.SUCCESS
            } catch (e: Exception) {
                Log.d("MainViewModel", "Failure retrieveData: ${e.message}")
                _status.value = PakaianApi.ApiStatus.FAILED
                errorMessage.value = "Gagal mengambil data: ${e.message}"
            }
        }
    }

    fun saveData(
        userId: String,
        nama: String,
        kategori: String,
        bitmap: Bitmap
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            if (userId.isBlank()) {
                errorMessage.value = "Silakan login terlebih dahulu."
                return@launch
            }

            try {
                val imageId = uploadBitmap(bitmap)

                val request = PakaianRequest(
                    nama = nama,
                    kategori = kategori,
                    imageId = imageId,
                    userId = userId
                )

                PakaianApi.service.postPakaian(
                    pakaian = request
                )

                retrieveData(userId)
            } catch (e: Exception) {
                Log.d("MainViewModel", "Failure saveData: ${e.message}")
                errorMessage.value = "Gagal menyimpan data: ${e.message}"
            }
        }
    }

    fun updateData(
        userId: String,
        id: String,
        nama: String,
        kategori: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val request = PakaianUpdate(
                    nama = nama,
                    kategori = kategori
                )

                PakaianApi.service.putPakaian(
                    id = "eq.$id",
                    pakaian = request
                )

                retrieveData(userId)
            } catch (e: Exception) {
                Log.d("MainViewModel", "Failure updateData: ${e.message}")
                errorMessage.value = "Gagal mengubah data: ${e.message}"
            }
        }
    }

    fun deleteData(
        userId: String,
        id: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = PakaianApi.service.deletePakaian(
                    id = "eq.$id"
                )

                if (response.isSuccessful) {
                    retrieveData(userId)
                } else {
                    throw Exception("HTTP ${response.code()}")
                }
            } catch (e: Exception) {
                Log.d("MainViewModel", "Failure deleteData: ${e.message}")
                errorMessage.value = "Gagal menghapus data: ${e.message}"
            }
        }
    }

    fun clearMessage() {
        errorMessage.value = null
    }

    private suspend fun uploadBitmap(bitmap: Bitmap): String {
        val fileName = "${UUID.randomUUID()}.jpg"

        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)

        val byteArray = stream.toByteArray()

        val requestBody = byteArray.toRequestBody(
            "image/jpeg".toMediaTypeOrNull(),
            0,
            byteArray.size
        )

        val response = PakaianApi.service.uploadImage(
            fileName = fileName,
            image = requestBody
        )

        if (!response.isSuccessful) {
            throw Exception("Upload gambar gagal: HTTP ${response.code()}")
        }

        return fileName
    }
}