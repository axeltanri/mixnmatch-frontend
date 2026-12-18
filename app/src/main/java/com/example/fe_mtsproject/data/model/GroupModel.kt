package com.example.fe_mtsproject.data.model

import java.util.UUID

data class GroupModel(
    val id: UUID,
    val name: String,
    val inviteCode: String,
    val requireApproval: Boolean,
    val membersCanInvite: Boolean,
    val adminsCanCreateActivities: Boolean,
    val createdAt: String


)

data class CreateGroupRequest(
    val name: String,
    val requireApproval: Boolean,
    val membersCanInvite: Boolean,
    val adminsCanCreateActivities: Boolean
)
