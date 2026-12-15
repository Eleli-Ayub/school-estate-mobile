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
fun StudentScreen(api: SchoolApiClient) {
    val scope = rememberCoroutineScope()
    var papers by remember { mutableStateOf<List<ExamPaper>>(emptyList()) }
    var results by remember { mutableStateOf<List<ExamResult>>(emptyList()) }
    var assignments by remember { mutableStateOf<List<AssignmentItem>>(emptyList()) }
    var submissionInputs by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        runCatching {
            papers = api.getExamPapers()
            results = api.getExamResults()
            assignments = api.getAssignments()
        }.onFailure { statusMsg = it.message }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Student Academic Portal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            statusMsg?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
        }
        item { Text("Scheduled Exam Papers (${papers.size})", fontWeight = FontWeight.Bold) }
        items(papers) { p ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(p.title, fontWeight = FontWeight.SemiBold)
                    Text("${p.unit?.name ?: ""} · Venue: ${p.venue} · ${p.durationMins} mins", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { Text("My Exam Results (${results.size})", fontWeight = FontWeight.Bold) }
        items(results) { r ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(r.unit?.name ?: "Subject", fontWeight = FontWeight.SemiBold)
                        Text(r.remarks, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${r.score}/${r.maxScore} (${r.grade})", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item { Text("Assignments (${assignments.size})", fontWeight = FontWeight.Bold) }
        items(assignments) { a ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(a.title, fontWeight = FontWeight.SemiBold)
                    Text(a.description, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = submissionInputs[a.id] ?: "",
                        onValueChange = { v -> submissionInputs = submissionInputs + (a.id to v) },
                        label = { Text("Your Submission") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                runCatching {
                                    api.submitAssignment(a.id, submissionInputs[a.id] ?: "Submitted via mobile")
                                    statusMsg = "Submitted '${a.title}' successfully!"
                                }.onFailure { statusMsg = it.message }
                            }
                        },
                    ) { Text("Submit Assignment") }
                }
            }
        }
    }
}
