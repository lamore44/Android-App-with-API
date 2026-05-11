package com.example.pasien_app.ui.pasien

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasien_app.api.RetrofitClient
import com.example.pasien_app.model.PasienRequest
import kotlinx.coroutines.launch

class AddEditPasienViewModel : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _successMessage = MutableLiveData<String?>()
    val successMessage: LiveData<String?> = _successMessage

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun createPasien(token: String, request: PasienRequest) {
        _isLoading.value = true
        _errorMessage.value = null
        _successMessage.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.createPasien(token, request)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.success) {
                        _successMessage.value = body.message ?: "Pasien berhasil dibuat."
                    } else {
                        _errorMessage.value = body?.message ?: "Gagal membuat pasien."
                    }
                } else {
                    _errorMessage.value = "Gagal membuat pasien (kode: ${response.code()})"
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

    fun updatePasien(token: String, id: Int, request: PasienRequest) {
        _isLoading.value = true
        _errorMessage.value = null
        _successMessage.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.updatePasien(token, id, request)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.success) {
                        _successMessage.value = body.message ?: "Pasien berhasil diperbarui."
                    } else {
                        _errorMessage.value = body?.message ?: "Gagal memperbarui pasien."
                    }
                } else {
                    _errorMessage.value = "Gagal memperbarui pasien (kode: ${response.code()})"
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

