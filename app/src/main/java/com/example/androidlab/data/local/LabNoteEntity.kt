package com.example.androidlab.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lab_notes")
data class LabNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val createdAt: Long,
    val lessonId: String? = null,
    val sourcePath: String? = null,
    val sourceLine: Int? = null,
)
