package com.example.notemark.note.domain.repository

import com.example.notemark.note.domain.model.Note
import com.example.notemark.note.domain.model.NoteRequest
import kotlinx.coroutines.flow.Flow

interface NotesRepository {

    fun createNote(body: NoteRequest): Flow<Result<Note>>

    fun updateNote(body: NoteRequest): Flow<Result<Note>>

    suspend fun deleteNote(noteId: String): Result<Unit>
}
