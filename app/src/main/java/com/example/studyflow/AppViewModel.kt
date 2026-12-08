package com.example.studyflow

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

import com.example.studyflow.AppDatabase

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private fun <T> Flow<T>.state(init: T) =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), init)

    val subjects = db.subjectDao().getAll().state(emptyList())
    val tasks = db.taskDao().getAll().state(emptyList())
    val weekMinutes = db.sessionDao().minutesPerSubject(startOfWeek()).state(emptyList())

    private fun startOfWeek(): Long = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
    }.timeInMillis

    fun addSubject(name: String, color: Int) = viewModelScope.launch {
        db.subjectDao().insert(Subject(name = name, color = color))
    }
    fun deleteSubject(s: Subject) = viewModelScope.launch { db.subjectDao().delete(s) }

    fun addTask(subjectId: Int, title: String, deadline: Long, priority: Int) = viewModelScope.launch {
        db.taskDao().insert(Task(subjectId = subjectId, title = title, deadline = deadline, priority = priority))
        scheduleReminder(getApplication(), title, deadline)
    }
    fun toggleTask(t: Task) = viewModelScope.launch { db.taskDao().update(t.copy(isDone = !t.isDone)) }
    fun deleteTask(t: Task) = viewModelScope.launch { db.taskDao().delete(t) }

    // Pomodoro (kept here so it survives tab changes)
    var secs by mutableIntStateOf(25 * 60); private set
    var running by mutableStateOf(false); private set
    private var job: Job? = null

    fun startTimer(subjectId: Int) {
        if (running) return
        running = true
        job = viewModelScope.launch {
            while (secs > 0) { delay(1000); secs-- }
            db.sessionDao().insert(StudySession(subjectId = subjectId, date = System.currentTimeMillis(), durationMinutes = 25))
            running = false; secs = 25 * 60
        }
    }
    fun stopTimer() { job?.cancel(); running = false; secs = 25 * 60 }
}