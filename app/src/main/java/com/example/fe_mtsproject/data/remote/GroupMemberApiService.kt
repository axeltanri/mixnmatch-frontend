package com.example.fe_mtsproject.data.remote

import com.example.fe_mtsproject.data.model.CreateGroupMemberRequest
import com.example.fe_mtsproject.data.model.GroupMemberModel
import retrofit2.http.Body
import retrofit2.http.POST

interface GroupMemberApiService {
    @POST("group-members")
    suspend fun createGroupMember(@Body body: CreateGroupMemberRequest): GroupMemberModel
}
