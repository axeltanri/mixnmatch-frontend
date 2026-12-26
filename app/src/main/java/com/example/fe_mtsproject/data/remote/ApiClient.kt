package com.example.fe_mtsproject.data.remote

import android.content.Context
import com.example.fe_mtsproject.data.auth.Session
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private const val BASE_URL = "http://10.0.2.2:3000/"
    private lateinit var appContext: Context

    fun init(context: Context){
        appContext = context.applicationContext
    }

    private val authInterceptor = Interceptor { chain ->
        val token = Session.token(appContext)
        val request = if(token != null){
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }else{
            chain.request()
        }
        chain.proceed(request)
    }

    private val retrofit: Retrofit by lazy{
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(OkHttpClient.Builder().addInterceptor(authInterceptor).build())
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
    val groupMembers: GroupMemberApiService by lazy{
        retrofit.create(GroupMemberApiService::class.java)
    }
    val activities: ActivityApiService by lazy{
        retrofit.create(ActivityApiService::class.java)
    }
    val teams: TeamApiService by lazy{
        retrofit.create(TeamApiService::class.java)
    }
}
