package com.example.fe_mtsproject.data.model

import java.util.UUID

data class MessageChatModel(
    private val id: UUID,
    private val teamId: UUID,
    private val senderId: UUID,
    private val type: String,
    private val body: String,
    private val sharedStart: String?,
    private val sharedEnd: String?,
    private val sentAt: String
)
