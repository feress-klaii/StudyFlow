package com.example.studyflow

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY name")
    fun getAll(): Flow<List<Subject>>
    @Insert suspend fun insert(subject: Subject)
    @Update suspend fun update(subject: Subject)
    @Delete suspend fun delete(subject: Subject)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY deadline")
    fun getAll(): Flow<List<Task>>
    @Query("SELECT * FROM tasks WHERE deadline BETWEEN :from AND :to ORDER BY deadline")
    fun getBetween(from: Long, to: Long): Flow<List<Task>>
    @Insert suspend fun insert(task: Task): Long
    @Update suspend fun update(task: Task)
    @Delete suspend fun delete(task: Task)
}

data class SubjectMinutes(val subjectId: Int, val total: Int)

@Dao
interface SessionDao {
    @Insert suspend fun insert(session: StudySession)
    @Query("SELECT subjectId, SUM(durationMinutes) AS total FROM sessions WHERE date >= :since GROUP BY subjectId")
    fun minutesPerSubject(since: Long): Flow<List<SubjectMinutes>>
}