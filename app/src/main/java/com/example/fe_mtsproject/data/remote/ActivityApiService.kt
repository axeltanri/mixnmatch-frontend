package com.example.fe_mtsproject.data.remote

import com.example.fe_mtsproject.data.model.ActivityModel
import retrofit2.http.GET
import retrofit2.http.Query

interface ActivityApiService {
    @GET("activities")
    suspend fun getActivities(@Query("groupId") groupId: String): List<ActivityModel>
}
