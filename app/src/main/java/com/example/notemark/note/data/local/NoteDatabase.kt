package com.example.notemark.note.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.notemark.note.presentation.screens.note.SyncRecord

@Database(
    entities = [NoteEntity::class, SyncRecord::class],
    version = 3
)
abstract class NoteDatabase: RoomDatabase() {
    abstract val dao: NoteDao
    abstract val syncDao: SyncDao
}