package com.example.fe_mtsproject.data.model

import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

data class TeamMemberModel (
    private val id: UUID,
    private val teamId: UUID,
    private val activityId: UUID,
    private val userId: UUID,
    private val placedBy: String,
    private val lastReadAt: LocalTime,
    private val joinedAt: LocalDate
)