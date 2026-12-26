package com.example.fe_mtsproject.data.remote

import com.example.fe_mtsproject.data.model.CreateGroupMemberRequest
import com.example.fe_mtsproject.data.model.GroupMemberModel
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface GroupMemberApiService {
    @GET("group-members")
    suspend fun getGroupMembers(@Query("groupId") groupId: String): List<GroupMemberModel>

    @POST("group-members")
    suspend fun createGroupMember(@Body body: CreateGroupMemberRequest): GroupMemberModel
}
