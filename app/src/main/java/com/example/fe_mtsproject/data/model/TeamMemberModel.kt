package com.example.fe_mtsproject.data.model

import java.util.UUID

data class TeamMemberModel (
    val id: UUID,
    val teamId: UUID,
    val activityId: UUID,
    val userId: UUID,
    val placedBy: String,
    val lastReadAt: String?,
    val joinedAt: String
)