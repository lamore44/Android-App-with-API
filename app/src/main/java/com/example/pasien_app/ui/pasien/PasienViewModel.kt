package com.example.pasien_app.ui.pasien

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasien_app.api.RetrofitClient
import com.example.pasien_app.model.Pasien
import kotlinx.coroutines.launch

class PasienViewModel : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _pasienList = MutableLiveData<List<Pasien>>()
    val pasienList: LiveData<List<Pasien>> = _pasienList

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun fetchPasien(bearerToken: String) {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getPasien(bearerToken)

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.success) {
                        _pasienList.value = body.data ?: emptyList()
                    } else {
                        _errorMessage.value = body?.message ?: "Gagal memuat data pasien."
                    }
                } else {
                    val code = response.code()
                    _errorMessage.value = when (code) {
                        401 -> "Unauthorized (401): Sesi tidak valid."
                        403 -> "Anda tidak memiliki akses ke data ini."
                        404 -> "Data pasien tidak ditemukan."
                        500 -> "Server error. Coba lagi nanti."
                        else -> "Gagal memuat data (kode: $code)"
                    }
                }
            } catch (e: java.net.UnknownHostException) {
                _errorMessage.value = "Tidak ada koneksi internet."
            } catch (e: java.net.SocketTimeoutException) {
                _errorMessage.value = "Koneksi timeout. Coba lagi."
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}