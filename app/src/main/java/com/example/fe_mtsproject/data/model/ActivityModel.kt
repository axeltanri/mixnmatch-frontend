package com.example.fe_mtsproject.data.model

import java.time.LocalDate
import java.util.UUID

data class ActivityModel(
    private val id: UUID,
    private val groupId: UUID,
    private val createdBy: UUID,
    private val name: String,
    private val joinMode: String,
    private val status: String,
    private val pickDeadLine: LocalDate,
    private val randomizedAfterDeadline: Boolean,
)
