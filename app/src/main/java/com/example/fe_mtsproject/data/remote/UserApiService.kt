package com.example.fe_mtsproject.data.remote

import com.example.fe_mtsproject.data.model.UserModel
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface UserApiService {
    @GET("users")
    suspend fun getAllUsers(): List<UserModel>

    @GET("users/{id}")
    suspend fun getUserById(id: String): UserModel

    @POST("users")
    suspend fun createUser(user: UserModel): UserModel

    @PATCH("users/{id}")
    suspend fun updateUser(id: String, user: UserModel): UserModel

    @DELETE("users/{id}")
    suspend fun deleteUser(id: String): UserModel

}