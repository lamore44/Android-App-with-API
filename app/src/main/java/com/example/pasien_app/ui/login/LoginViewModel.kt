package com.example.pasien_app.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasien_app.api.RetrofitClient
import com.example.pasien_app.model.LoginRequest
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Triple: token, name, email
    private val _loginSuccess = MutableLiveData<Triple<String, String, String>?>()
    val loginSuccess: LiveData<Triple<String, String, String>?> = _loginSuccess

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun login(email: String, password: String) {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.login(
                    LoginRequest(email, password)
                )

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.success && body.data != null) {
                        val token = body.data.token
                        val name = body.data.user.name
                        val userEmail = body.data.user.email
                        _loginSuccess.value = Triple(token, name, userEmail)
                    } else {
                        _errorMessage.value = body?.message ?: "Login gagal. Periksa email dan password."
                    }
                } else {
                    val code = response.code()
                    _errorMessage.value = when (code) {
                        401 -> "Email atau password salah."
                        422 -> "Data tidak valid. Periksa kembali inputan."
                        500 -> "Server sedang bermasalah. Coba lagi nanti."
                        else -> "Terjadi kesalahan (kode: $code)"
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
