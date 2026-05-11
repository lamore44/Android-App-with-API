package com.example.pasien_app.model

import com.google.gson.annotations.SerializedName

// ==================== AUTH ====================

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class LoginResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: LoginData?
)

data class LoginData(
    @SerializedName("token") val token: String,
    @SerializedName("user") val user: UserData
)

data class UserData(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String?,
    @SerializedName("is_active") val isActive: Boolean?
)

// ==================== PASIEN ====================

data class PasienResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: List<Pasien>?
)

data class Pasien(
    @SerializedName("id") val id: Int,
    @SerializedName("no_rm") val noRm: String?,
    @SerializedName("nama") val nama: String?,
    @SerializedName("nama_pasien") val namaPasien: String?,
    @SerializedName("jenis_kelamin") val jenisKelamin: String?,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    @SerializedName("alamat") val alamat: String?,
    @SerializedName("no_telepon") val noTelp: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("updated_at") val updatedAt: String?
) {
    fun getNamaDisplay(): String = namaPasien ?: nama ?: "Tidak diketahui"
}

data class PasienRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String,
    @SerializedName("jenis_kelamin") val jenisKelamin: String,
    @SerializedName("alamat") val alamat: String,
    @SerializedName("no_telepon") val noTelepon: String
)

data class PasienSingleResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: Pasien?
)
