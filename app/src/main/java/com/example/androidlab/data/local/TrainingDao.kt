package com.example.androidlab.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "training_attempts", primaryKeys = ["lessonId", "exerciseId"])
data class TrainingAttempt(
    val lessonId: String,
    val exerciseId: String,
    val answer: String,
    val attempts: Int,
    val solved: Boolean,
    val lastCorrect: Boolean,
    val updatedAt: Long,
)

@Dao
abstract class TrainingDao {
    @Query("SELECT * FROM training_attempts")
    abstract fun observeAll(): Flow<List<TrainingAttempt>>

    @Query("SELECT * FROM training_attempts WHERE lessonId = :lessonId ORDER BY exerciseId")
    abstract fun observe(lessonId: String): Flow<List<TrainingAttempt>>

    @Query("SELECT * FROM training_attempts WHERE lessonId = :lessonId AND exerciseId = :exerciseId")
    abstract suspend fun find(lessonId: String, exerciseId: String): TrainingAttempt?

    @Upsert
    protected abstract suspend fun upsert(attempt: TrainingAttempt)

    @Transaction
    open suspend fun record(lessonId: String, exerciseId: String, answer: String, correct: Boolean) {
        val previous = find(lessonId, exerciseId)
        upsert(TrainingAttempt(lessonId, exerciseId, answer, (previous?.attempts ?: 0) + 1,
            previous?.solved == true || correct, correct, System.currentTimeMillis()))
    }
}
