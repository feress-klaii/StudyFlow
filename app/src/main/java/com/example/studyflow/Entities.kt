package com.example.studyflow

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val color: Int            // stored as ARGB int
)

@Entity(
    tableName = "tasks",
    foreignKeys = [ForeignKey(
        entity = Subject::class, parentColumns = ["id"],
        childColumns = ["subjectId"], onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("subjectId")]
)
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectId: Int,
    val title: String,
    val description: String = "",
    val deadline: Long,       // epoch millis
    val priority: Int = 1,    // 0 low, 1 medium, 2 high
    val isDone: Boolean = false
)

@Entity(
    tableName = "sessions",
    foreignKeys = [ForeignKey(
        entity = Subject::class, parentColumns = ["id"],
        childColumns = ["subjectId"], onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("subjectId")]
)
data class StudySession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectId: Int,
    val date: Long,
    val durationMinutes: Int
)