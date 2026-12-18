package com.example.fe_mtsproject.data.model

class AuthModel {
    data class GoogleLoginRequest(val idToken: String)

    data class LoginRequest(
        val email: String,
        val password: String
    )
    data class AuthResponse(
        val token: String,
        val user: UserModel
    )
}
