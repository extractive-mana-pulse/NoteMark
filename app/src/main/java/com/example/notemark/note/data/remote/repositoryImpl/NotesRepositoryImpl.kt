package com.example.notemark.note.data.remote.repositoryImpl

import com.example.notemark.note.data.remote.api.NoteService
import com.example.notemark.note.data.remote.toNote
import com.example.notemark.note.domain.model.Note
import com.example.notemark.note.domain.model.NoteRequest
import com.example.notemark.note.domain.repository.NotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class NotesRepositoryImpl(
    private val api: NoteService
) : NotesRepository {

    override fun createNote(body: NoteRequest): Flow<Result<Note>> = flow {
        emit(api.createNote(body).map { it.toNote() })
    }

    override fun updateNote(body: NoteRequest): Flow<Result<Note>> = flow {
        emit(api.updateNote(body).map { it.toNote() })
    }

    override suspend fun deleteNote(noteId: String): Result<Unit> {
        return api.deleteNote(noteId)
    }
}
