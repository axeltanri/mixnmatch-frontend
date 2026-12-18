package com.example.fe_mtsproject.data.remote

import com.example.fe_mtsproject.data.model.AuthModel
import com.example.fe_mtsproject.data.model.CreateUserRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/login")
    suspend fun login(@Body body: AuthModel.LoginRequest): AuthModel.AuthResponse
    @POST("auth/signup")
    suspend fun signup(@Body body: CreateUserRequest): AuthModel.AuthResponse
    @POST("auth/google")
    suspend fun googleLogin(@Body request: AuthModel.GoogleLoginRequest): AuthModel.AuthResponse
}
