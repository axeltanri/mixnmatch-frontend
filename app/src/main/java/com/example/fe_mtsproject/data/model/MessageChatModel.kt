package com.example.fe_mtsproject.data.model

import java.time.LocalDate
import java.util.UUID

data class MessageChatModel(
    private val id: UUID,
    private val teamId: UUID,
    private val senderId: UUID,
    private val type: String,
    private val body: String,
    private val sharedStart: LocalDate,
    private val sharedEnd: LocalDate,
    private val sentAt: LocalDate
)
