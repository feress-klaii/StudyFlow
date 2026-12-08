@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.studyflow

import android.app.DatePickerDialog
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import java.text.SimpleDateFormat
import java.util.*

val palette = listOf(0xFFE57373, 0xFF64B5F6, 0xFF81C784, 0xFFFFB74D, 0xFFBA68C8, 0xFF4DB6AC).map { it.toInt() }
enum class Tab(val route: String, val label: String, val icon: String) {
    Tasks("tasks", "Tasks", "📋"), Subjects("subjects", "Subjects", "📚"),
    Timer("timer", "Timer", "⏱️"), Stats("stats", "Stats", "📊")
}

@Composable
fun StudyFlowApp(vm: AppViewModel = viewModel()) {
    val nav = rememberNavController()
    val current by nav.currentBackStackEntryAsState()
    Scaffold(bottomBar = {
        NavigationBar {
            Tab.values().forEach { tab ->
                NavigationBarItem(
                    selected = current?.destination?.route == tab.route,
                    onClick = {
                        nav.navigate(tab.route) {
                            launchSingleTop = true
                            popUpTo(nav.graph.startDestinationId) { saveState = true }
                            restoreState = true
                        }
                    },
                    icon = { Text(tab.icon) }, label = { Text(tab.label) })
            }
        }
    }) { pad ->
        NavHost(nav, Tab.Tasks.route, Modifier.padding(pad)) {
            composable(Tab.Tasks.route) { TasksScreen(vm) }
            composable(Tab.Subjects.route) { SubjectsScreen(vm) }
            composable(Tab.Timer.route) { TimerScreen(vm) }
            composable(Tab.Stats.route) { StatsScreen(vm) }
        }
    }
}

// ---------- Subjects ----------
@Composable
fun SubjectsScreen(vm: AppViewModel) {
    val subjects by vm.subjects.collectAsState()
    var name by remember { mutableStateOf("") }
    Column(Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(name, { name = it }, Modifier.weight(1f), label = { Text("New subject") }, singleLine = true)
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                if (name.isNotBlank()) { vm.addSubject(name.trim(), palette[subjects.size % palette.size]); name = "" }
            }) { Text("Add") }
        }
        LazyColumn {
            items(subjects, key = { it.id }) { s ->
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(16.dp).background(Color(s.color), CircleShape))
                    Spacer(Modifier.width(12.dp))
                    Text(s.name, Modifier.weight(1f))
                    TextButton(onClick = { vm.deleteSubject(s) }) { Text("🗑") }
                }
            }
        }
    }
}

// ---------- Tasks (grouped by day = weekly view) ----------
@Composable
fun TasksScreen(vm: AppViewModel) {
    val tasks by vm.tasks.collectAsState()
    val subjects by vm.subjects.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    val fmt = remember { SimpleDateFormat("EEEE dd/MM", Locale.getDefault()) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(contentPadding = PaddingValues(16.dp)) {
            tasks.groupBy { fmt.format(Date(it.deadline)) }.forEach { (day, list) ->
                item { Text(day, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp)) }
                items(list, key = { it.id }) { t ->
                    val subj = subjects.find { it.id == t.subjectId }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(t.isDone, { vm.toggleTask(t) })
                        Column(Modifier.weight(1f)) {
                            Text(t.title, textDecoration = if (t.isDone) TextDecoration.LineThrough else null)
                            Text("${subj?.name ?: ""} • ${listOf("Low", "Medium", "High")[t.priority]}",
                                style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = { vm.deleteTask(t) }) { Text("🗑") }
                    }
                }
            }
        }
        FloatingActionButton(onClick = { showDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)) { Text("+") }
    }
    if (showDialog) AddTaskDialog(subjects, { showDialog = false }) { sid, title, date, prio ->
        vm.addTask(sid, title, date, prio); showDialog = false
    }
}

@Composable
fun AddTaskDialog(subjects: List<Subject>, onDismiss: () -> Unit, onSave: (Int, String, Long, Int) -> Unit) {
    val ctx = LocalContext.current
    var title by remember { mutableStateOf("") }
    var subjectId by remember { mutableStateOf(subjects.firstOrNull()?.id ?: -1) }
    var priority by remember { mutableIntStateOf(1) }
    val cal = remember { Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1); set(Calendar.HOUR_OF_DAY, 18); set(Calendar.MINUTE, 0) } }
    var deadline by remember { mutableLongStateOf(cal.timeInMillis) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New task") },
        text = {
            if (subjects.isEmpty()) Text("Add a subject first (Subjects tab).")
            else Column {
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
                Text("Subject", Modifier.padding(top = 8.dp))
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    subjects.forEach { s ->
                        FilterChip(subjectId == s.id, { subjectId = s.id }, { Text(s.name) }, Modifier.padding(end = 4.dp))
                    }
                }
                Text("Priority", Modifier.padding(top = 8.dp))
                Row { listOf("Low", "Medium", "High").forEachIndexed { i, l ->
                    FilterChip(priority == i, { priority = i }, { Text(l) }, Modifier.padding(end = 4.dp)) } }
                TextButton(onClick = {
                    DatePickerDialog(ctx, { _, y, m, d ->
                        cal.set(y, m, d, 18, 0); deadline = cal.timeInMillis
                    }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                }) { Text("Deadline: " + SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(deadline))) }
            }
        },
        confirmButton = {
            TextButton(enabled = subjects.isNotEmpty() && title.isNotBlank(),
                onClick = { onSave(subjectId, title.trim(), deadline, priority) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

// ---------- Timer ----------
@Composable
fun TimerScreen(vm: AppViewModel) {
    val subjects by vm.subjects.collectAsState()
    var subjectId by remember { mutableStateOf(subjects.firstOrNull()?.id ?: -1) }
    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Text("%02d:%02d".format(vm.secs / 60, vm.secs % 60), fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            subjects.forEach { s ->
                FilterChip(subjectId == s.id, { subjectId = s.id }, { Text(s.name) }, Modifier.padding(end = 4.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        if (vm.running) Button(onClick = { vm.stopTimer() }) { Text("Stop") }
        else Button(enabled = subjectId != -1, onClick = { vm.startTimer(subjectId) }) { Text("Start 25 min") }
        if (subjects.isEmpty()) Text("Add a subject first.", Modifier.padding(top = 8.dp))
    }
}

// ---------- Stats ----------
@Composable
fun StatsScreen(vm: AppViewModel) {
    val tasks by vm.tasks.collectAsState()
    val subjects by vm.subjects.collectAsState()
    val minutes by vm.weekMinutes.collectAsState()
    val done = tasks.count { it.isDone }
    val max = (minutes.maxOfOrNull { it.total } ?: 1).coerceAtLeast(1)
    Column(Modifier.padding(16.dp)) {
        Text("Tasks", style = MaterialTheme.typography.titleMedium)
        Text("$done done • ${tasks.size - done} remaining")
        Spacer(Modifier.height(24.dp))
        Text("Study time this week", style = MaterialTheme.typography.titleMedium)
        if (minutes.isEmpty()) Text("No sessions yet.")
        minutes.forEach { m ->
            val s = subjects.find { it.id == m.subjectId }
            Text("${s?.name ?: "?"}: ${m.total} min", Modifier.padding(top = 8.dp))
            Box(Modifier.fillMaxWidth(m.total.toFloat() / max).height(12.dp)
                .background(Color(s?.color ?: 0xFF888888.toInt()), RoundedCornerShape(6.dp)))
        }
    }
}