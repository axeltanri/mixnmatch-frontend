package com.example.fe_mtsproject.data.model

import java.util.UUID

data class TeamModel(
    private val id: UUID,
    private val activityId: UUID,
    private val name: String,
    private val capacity: Int,
    private val position: Int
)
