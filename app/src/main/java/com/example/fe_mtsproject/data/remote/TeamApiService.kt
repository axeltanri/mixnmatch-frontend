package com.example.fe_mtsproject.data.remote

import com.example.fe_mtsproject.data.model.TeamMemberModel
import com.example.fe_mtsproject.data.model.TeamModel
import retrofit2.http.GET
import retrofit2.http.Query

interface TeamApiService {
    @GET("teams")
    suspend fun getTeams(@Query("activityId") activityId: String): List<TeamModel>

    @GET("team-members")
    suspend fun getTeamMembers(@Query("activityId") activityId: String): List<TeamMemberModel>
}
