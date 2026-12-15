package com.schoolestate.mobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.schoolestate.mobile.model.LoginResponse
import com.schoolestate.mobile.model.RoleChoice
import com.schoolestate.mobile.network.SchoolApiClient
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    api: SchoolApiClient,
    onAuthenticated: (LoginResponse) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var choices by remember { mutableStateOf<List<RoleChoice>>(emptyList()) }

    fun performLogin(selectionId: String? = null) {
        scope.launch {
            loading = true
            error = null
            try {
                val res = api.login(identifier.trim(), password, selectionId)
                if (res.requiresRoleSelection) {
                    choices = res.choices
                } else {
                    onAuthenticated(res)
                }
            } catch (e: Exception) {
                error = e.message ?: "Authentication error"
            } finally {
                loading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("School Estate Mobile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "Teachers · Students · Parents (24h Device-Bound Session with 1h Refresh)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))

        if (error != null) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text(error!!, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
            }
            Spacer(Modifier.height(12.dp))
        }

        if (choices.isNotEmpty()) {
            Text("Choose your perspective:", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            choices.forEach { choice ->
                OutlinedButton(
                    onClick = { performLogin(choice.identityId) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    enabled = !loading,
                ) {
                    Text(choice.label)
                }
            }
            TextButton(onClick = { choices = emptyList() }) { Text("Back") }
        } else {
            OutlinedTextField(
                value = identifier,
                onValueChange = { identifier = it },
                label = { Text("Email or Phone") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { performLogin() },
                enabled = !loading && identifier.isNotBlank() && password.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text(if (loading) "Signing in..." else "Sign In")
            }
            Spacer(Modifier.height(16.dp))
            Text("Quick Demo Fill:", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                AssistChip(onClick = { identifier = "teacher@schoola.com"; password = "Demo@12345" }, label = { Text("Teacher/Parent") })
                AssistChip(onClick = { identifier = "student@schoola.com"; password = "Demo@12345" }, label = { Text("Student") })
                AssistChip(onClick = { identifier = "parent@schoola.com"; password = "Demo@12345" }, label = { Text("Parent") })
            }
        }
    }
}
