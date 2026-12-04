package com.example.fe_mtsproject.data.model

import java.time.LocalDate
import java.util.UUID

data class UserModel(
    private val id: UUID,
    private val name: String,
    private val email: String,
    private val avatarUrl: String,
    private val createdAt: LocalDate
)