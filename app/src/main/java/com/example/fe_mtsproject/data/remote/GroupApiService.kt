package com.example.fe_mtsproject.data.remote

import com.example.fe_mtsproject.data.model.CreateGroupRequest
import com.example.fe_mtsproject.data.model.GroupModel
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface GroupApiService {
    @GET("groups")
    suspend fun getAllGroups(): List<GroupModel>

    @GET("groups/{id}")
    suspend fun getGroupById(@Path("id") id: String): GroupModel

    @POST("groups")
    suspend fun createGroup(@Body body: CreateGroupRequest): GroupModel

    @PATCH("groups/{id}")
    suspend fun updateGroup(@Path("id") id: String, @Body group: GroupModel): GroupModel

    @DELETE("groups/{id}")
    suspend fun deleteGroup(@Path("id") id: String)
}
