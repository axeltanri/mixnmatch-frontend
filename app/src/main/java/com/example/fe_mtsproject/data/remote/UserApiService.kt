package com.example.fe_mtsproject.data.remote

import com.example.fe_mtsproject.data.model.CreateUserRequest
import com.example.fe_mtsproject.data.model.UpdateUserRequest
import com.example.fe_mtsproject.data.model.UserModel
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface UserApiService {
    @GET("users")
    suspend fun getAllUsers(): List<UserModel>

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") id: String): UserModel

    @POST("users")
    suspend fun createUser(@Body body: CreateUserRequest): UserModel

    @PATCH("users/{id}")
    suspend fun updateUser(@Path("id") id: String, @Body body: UpdateUserRequest): UserModel

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: String)
}
