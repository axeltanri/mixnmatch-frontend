package com.example.fe_mtsproject.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private const val BASE_URL = "http://10.0.2.2:3000/api/"

    private val retrofit: Retrofit by lazy{
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    val auth: AuthApiService by lazy{
        retrofit.create(AuthApiService::class.java)
    }
    val users: UserApiService by lazy{
        retrofit.create(UserApiService::class.java)
    }
    val groups: GroupApiService by lazy{
        retrofit.create(GroupApiService::class.java)
    }
}


