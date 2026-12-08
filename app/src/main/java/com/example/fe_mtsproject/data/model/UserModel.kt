package com.example.fe_mtsproject.data.model

import java.time.LocalDate
import java.util.UUID

data class UserModel(
    val id: UUID,
    val name: String,
    val email: String,
    val avatarUrl: String,
    val createdAt: LocalDate
)