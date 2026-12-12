package com.example.fe_mtsproject.data.remote

import com.example.fe_mtsproject.data.model.AuthModel
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/google")
    suspend fun googleLogin(@Body request: AuthModel.GoogleLoginRequest): AuthModel.AuthResponse
}