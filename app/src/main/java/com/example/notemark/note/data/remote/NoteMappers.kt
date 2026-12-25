package com.example.notemark.note.data.remote

import com.example.notemark.note.data.local.NoteEntity
import com.example.notemark.note.domain.model.Note
import com.example.notemark.note.domain.model.NoteRequest

fun NoteDTO.toNoteEntity(): NoteEntity {
    return NoteEntity(
        id = id,
        title = title,
        content = content,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}


fun NoteEntity.toNote(): Note {
    return Note(
        id = id,
        title = title,
        content = content,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun NoteDTO.toNote(): Note {
    return Note(
        id = id,
        title = title,
        content = content,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun NoteEntity.toNoteDTO(): NoteDTO {
    return NoteDTO(
        id = id,
        title = title,
        content = content,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun NoteRequest.toNotEntity(): NoteEntity {
    return NoteEntity(
        id = id,
        title = title,
        content = content,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun NotesResponse.toNoteEntityList(): List<NoteEntity> {
    return this.notes.map { it.toNoteEntity() }
}