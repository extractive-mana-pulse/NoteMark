package com.example.notemark.note.presentation.util

import com.example.notemark.note.domain.model.Note
import com.example.notemark.note.formatAsDetailsDate
import com.example.notemark.note.formatAsNoteDate

fun Note.getFormattedCreatedAt(): String = createdAt.formatAsNoteDate()
fun Note.getFormattedUpdatedAt(): String = updatedAt?.formatAsDetailsDate() ?: ""
