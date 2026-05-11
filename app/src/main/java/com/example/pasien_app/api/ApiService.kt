package com.example.pasien_app.api

import com.example.pasien_app.model.LoginRequest
import com.example.pasien_app.model.LoginResponse
import com.example.pasien_app.model.PasienResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @GET("pasien")
    suspend fun getPasien(
        @Header("Authorization") token: String
    ): Response<PasienResponse>

    @DELETE("pasien/{id}")
    suspend fun deletePasien(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<Any>

    @POST("pasien")
    suspend fun createPasien(
        @Header("Authorization") token: String,
        @Body request: com.example.pasien_app.model.PasienRequest
    ): Response<com.example.pasien_app.model.PasienSingleResponse>

    @PUT("pasien/{id}")
    suspend fun updatePasien(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: com.example.pasien_app.model.PasienRequest
    ): Response<com.example.pasien_app.model.PasienSingleResponse>
}