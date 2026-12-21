package com.schoolestate.mobile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schoolestate.mobile.model.LoginResponse
import com.schoolestate.mobile.network.SchoolApiClient
import com.schoolestate.mobile.ui.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchoolEstateApp(apiBaseUrl: String = "https://school-api.eleliafrika.com/api/v1") {
    val api = remember { SchoolApiClient(baseUrl = apiBaseUrl) }
    val scope = rememberCoroutineScope()
    var session by remember { mutableStateOf<LoginResponse?>(null) }

    SchoolEstateTheme(branding = session?.branding ?: session?.organization?.branding) {
        if (session == null) {
            Surface(Modifier.fillMaxSize()) {
                LoginScreen(api = api, onAuthenticated = { session = it })
            }
        } else {
            val active = session!!
            val role = active.user?.role ?: ""
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text(active.organization?.name ?: "School Estate", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("${active.user?.fullName ?: ""} · $role", style = MaterialTheme.typography.labelSmall)
                            }
                        },
                        actions = {
                            active.alternateChoices.firstOrNull()?.let { alt ->
                                TextButton(onClick = {
                                    scope.launch {
                                        runCatching { session = api.switchRole(alt.identityId) }
                                    }
                                }) {
                                    Text("Switch to ${alt.role}")
                                }
                            }
                            TextButton(onClick = {
                                scope.launch {
                                    api.logout()
                                    session = null
                                }
                            }) {
                                Text("Logout")
                            }
                        },
                    )
                },
            ) { innerPadding ->
                Box(Modifier.fillMaxSize().padding(innerPadding)) {
                    when (role) {
                        "TEACHER" -> TeacherScreen(api)
                        "STUDENT" -> StudentScreen(api)
                        "PARENT" -> ParentScreen(api)
                        else -> Box(Modifier.padding(24.dp)) {
                            Text("Role $role is web-only. Please sign in on the web portal.")
                        }
                    }
                }
            }
        }
    }
}
