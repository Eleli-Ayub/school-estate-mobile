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

@Composable
fun ParentScreen(api: SchoolApiClient) {
    var children by remember { mutableStateOf<List<StudentItem>>(emptyList()) }
    var results by remember { mutableStateOf<List<ExamResult>>(emptyList()) }
    var invoices by remember { mutableStateOf<InvoicesEnvelope>(InvoicesEnvelope()) }
    var savings by remember { mutableStateOf<List<SavingsAccount>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        runCatching {
            children = api.getStudents()
            results = api.getExamResults()
            invoices = api.getInvoices()
            savings = api.getSavings()
        }.onFailure { error = it.message }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Parent / Guardian Portal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
        item {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(14.dp)) {
                    Text("Fee Balance Summary", fontWeight = FontWeight.Bold)
                    Text("Billed: $${invoices.summary.totalBilled}  |  Paid: $${invoices.summary.totalPaid}")
                    Text("Outstanding Balance: $${invoices.summary.balance}", fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Text("My Children (${children.size})", fontWeight = FontWeight.Bold) }
        items(children) { c ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(c.fullName, fontWeight = FontWeight.SemiBold)
                    Text("${c.admissionNo} · ${c.classRoom?.name ?: "-"} · ${c.boardingStatus}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { Text("Fee Invoices (${invoices.invoices.size})", fontWeight = FontWeight.Bold) }
        items(invoices.invoices) { inv ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(inv.invoiceNo, fontWeight = FontWeight.SemiBold)
                        Text("${inv.student?.fullName ?: ""} · ${inv.termName}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${inv.status} ($${inv.balance} due)", fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Text("Student Savings (${savings.size})", fontWeight = FontWeight.Bold) }
        items(savings) { s ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(s.student?.fullName ?: "Student")
                    Text("${s.currency} ${s.balance}", fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Text("Academic Results (${results.size})", fontWeight = FontWeight.Bold) }
        items(results) { r ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${r.student?.fullName ?: ""} — ${r.unit?.name ?: ""}")
                    Text("${r.score}/${r.maxScore} (${r.grade})", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
