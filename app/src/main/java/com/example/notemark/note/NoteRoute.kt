package com.example.notemark.note

import kotlinx.serialization.Serializable

sealed interface NoteRoute {
    @Serializable
    data object Graph : NoteRoute
    @Serializable
    data object Home : NoteRoute
    @Serializable
    data object Profile : NoteRoute
    @Serializable
    data object CreateNote : NoteRoute
    @Serializable
    data class EditNote(val noteId: String) : NoteRoute
    @Serializable
    data object Settings : NoteRoute
    @Serializable
    data class Details(val noteId: String) : NoteRoute
}