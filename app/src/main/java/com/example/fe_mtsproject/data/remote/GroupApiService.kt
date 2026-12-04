package com.example.fe_mtsproject.data.remote

import com.example.fe_mtsproject.data.model.GroupModel
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST

interface GroupApiService {
    @GET("/groups")
    suspend fun getAllGroups(): List<GroupModel>

    @GET("/groups/{id}")
    suspend fun getGroupById(id: String): GroupModel

    @POST("/groups")
    suspend fun createGroup(id: String, group: GroupModel): GroupModel

    @PATCH("/group/{id}")
    suspend fun updateGroup(id: String, group: GroupModel): GroupModel

    @DELETE("/groups/{id}")
    suspend fun deleteGroup(id: String): GroupModel
}