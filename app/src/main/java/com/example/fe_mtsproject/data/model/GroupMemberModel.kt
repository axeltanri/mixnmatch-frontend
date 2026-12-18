package com.example.fe_mtsproject.data.model

import java.util.UUID

data class GroupMemberModel(
    val id: UUID,
    val groupId: UUID,
    val userId: UUID,
    val role: String,
    val status: String,
    val muted: Boolean,
    val joinedAt: String

)

data class CreateGroupMemberRequest(
    val groupId: UUID,
    val userId: UUID,
    val role: String,
    val status: String
)
