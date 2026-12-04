package com.example.fe_mtsproject.data.model

import java.time.LocalDate
import java.util.UUID

data class GroupModel(
    private val id: UUID,
    private val name: String,
    private val inviteCode: String,
    private val requireApproval: Boolean,
    private val membersCanInvite: Boolean,
    private val adminsCanCreateActivities: Boolean,
    private val createdAt: LocalDate
)
