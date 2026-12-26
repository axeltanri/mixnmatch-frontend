package com.example.fe_mtsproject.data.model

import java.util.UUID

data class TeamModel(
    val id: UUID,
    val activityId: UUID,
    val name: String,
    val capacity: Int,
    val position: Int
)
