package com.example.fe_mtsproject.data.model

class AuthModel {
    data class GoogleLoginRequest(val idToken: String)
    data class AuthResponse(val userId: String)
}