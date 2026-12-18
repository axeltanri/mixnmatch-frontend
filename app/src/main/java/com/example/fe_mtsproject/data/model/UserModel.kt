package com.example.fe_mtsproject.data.model

import java.util.UUID

data class UserModel(
    val id: UUID,
    val name: String,
    val email: String,
    val avatarUrl: String?,
    val createdAt: String
)

data class CreateUserRequest(
    val name: String,
    val email: String,
    val password: String,
    val avatarUrl: String? = null
)

data class UpdateUserRequest(
    val name: String? = null,
    val email: String? = null,
    val avatarUrl: String? = null
)
