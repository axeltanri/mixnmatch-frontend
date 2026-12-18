package com.example.fe_mtsproject.data.model

import java.util.UUID

data class ActivityModel(
    val id: UUID,
    val groupId: UUID,
    val createdBy: UUID,
    val name: String,
    val joinMode: String,
    val status: String,
    val pickDeadLine: String,
    val randomizedAfterDeadline: Boolean,
)
