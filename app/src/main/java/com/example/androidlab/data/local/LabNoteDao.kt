package com.example.androidlab.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LabNoteDao {
    @Query("SELECT * FROM lab_notes ORDER BY id DESC")
    fun observeAll(): Flow<List<LabNoteEntity>>

    @Insert
    suspend fun insert(note: LabNoteEntity)

    @Query("DELETE FROM lab_notes WHERE id = :id")
    suspend fun delete(id: Long)
}
