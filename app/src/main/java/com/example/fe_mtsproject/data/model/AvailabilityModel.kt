package com.example.fe_mtsproject.data.model

import java.util.UUID

data class AvailabilityModel(
    private val id: UUID,
    private val userId: UUID,
    private val teamId: UUID,
    private val weekStart: String,
    private val freeForm: String,
    private val status: String
)
