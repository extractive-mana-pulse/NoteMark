package com.example.notemark.note.domain.model

import java.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NoteRequest(
    val id: String,
    val title: String,
    val content: String,
    val createdAt: String = Instant.now().toString(),
    @SerialName("lastEditedAt")
    val updatedAt: String? = Instant.now().toString()
)