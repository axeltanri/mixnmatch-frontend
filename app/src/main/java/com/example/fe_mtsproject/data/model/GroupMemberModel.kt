package com.example.fe_mtsproject.data.model

import java.time.LocalDate
import java.util.UUID

data class GroupMemberModel(
    private val id: UUID,
    private val groupId: UUID,
    private val userId: UUID,
    private val role: String,
    private val status: String,
    private val muted: Boolean,
    private val joinedAt: LocalDate

)
