package com.example.fe_mtsproject.data.model

import java.time.LocalDate
import java.util.UUID

data class AvailabilityModel(
    private val id: UUID,
    private val userId: UUID,
    private val teamId: UUID,
    private val weekStart: LocalDate,
    private val freeForm: LocalDate,
    private val status: String
)
