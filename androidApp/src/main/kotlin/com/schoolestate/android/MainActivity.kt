package com.schoolestate.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.schoolestate.mobile.SchoolEstateApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SchoolEstateApp(apiBaseUrl = "http://10.0.2.2/api/v1")
        }
    }
}
