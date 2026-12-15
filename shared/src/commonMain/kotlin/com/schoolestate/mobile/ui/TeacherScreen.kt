package com.schoolestate.mobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schoolestate.mobile.model.*
import com.schoolestate.mobile.network.SchoolApiClient
import kotlinx.coroutines.launch

@Composable
fun TeacherScreen(api: SchoolApiClient) {
    val scope = rememberCoroutineScope()
    var classes by remember { mutableStateOf<List<ClassRoom>>(emptyList()) }
    var units by remember { mutableStateOf<List<UnitSubject>>(emptyList()) }
    var students by remember { mutableStateOf<List<StudentItem>>(emptyList()) }
    var assignments by remember { mutableStateOf<List<AssignmentItem>>(emptyList()) }
    var newTitle by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        runCatching {
            classes = api.getClasses()
            units = api.getUnits()
            students = api.getStudents()
            assignments = api.getAssignments()
        }.onFailure { statusMsg = it.message }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Teacher Workspace (Scoped to Assigned Classes & Units)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            statusMsg?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("My Classes (${classes.size}) & Units (${units.size})", fontWeight = FontWeight.SemiBold)
                    classes.forEach { Text("• ${it.name} (Room ${it.roomNumber})") }
                    Spacer(Modifier.height(6.dp))
                    units.forEach { Text("• ${it.code} ${it.name} — ${it.scheduleInfo}") }
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Quick Publish Assignment", fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Assignment Title") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        enabled = newTitle.isNotBlank() && classes.isNotEmpty() && units.isNotEmpty(),
                        onClick = {
                            scope.launch {
                                runCatching {
                                    api.createAssignment(
                                        CreateAssignmentRequest(
                                            classId = classes.first().id,
                                            unitId = units.first().id,
                                            title = newTitle,
                                            description = "Assigned from KMM Teacher Mobile App",
                                            dueDate = "2026-12-30T17:00:00Z",
                                        ),
                                    )
                                    newTitle = ""
                                    assignments = api.getAssignments()
                                    statusMsg = "Assignment published!"
                                }.onFailure { statusMsg = it.message }
                            }
                        },
                    ) { Text("Publish to Class") }
                }
            }
        }
        item { Text("My Students (${students.size})", fontWeight = FontWeight.Bold) }
        items(students) { stu ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(stu.fullName, fontWeight = FontWeight.SemiBold)
                    Text("${stu.admissionNo} · ${stu.classRoom?.name ?: "-"} · ${stu.boardingStatus}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { Text("Active Assignments (${assignments.size})", fontWeight = FontWeight.Bold) }
        items(assignments) { a ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(a.title, fontWeight = FontWeight.SemiBold)
                    Text("${a.unit?.name ?: ""} · Max ${a.maxScore} · ${a.status}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
