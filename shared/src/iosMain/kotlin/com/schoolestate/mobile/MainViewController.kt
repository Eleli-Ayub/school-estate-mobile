package com.schoolestate.mobile

import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController() = ComposeUIViewController {
    SchoolEstateApp(apiBaseUrl = "https://school-api.eleliafrika.com/api/v1")
}
