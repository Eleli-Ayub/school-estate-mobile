package com.schoolestate.mobile

import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController() = ComposeUIViewController {
    SchoolEstateApp(apiBaseUrl = "http://localhost/api/v1")
}
