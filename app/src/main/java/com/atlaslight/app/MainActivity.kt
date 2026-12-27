package com.atlaslight.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlaslight.app.ui.MainScreen
import com.atlaslight.app.ui.MainViewModel
import com.atlaslight.app.ui.SplashScreen
import com.atlaslight.app.ui.theme.AtlasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var showSplash by remember { mutableStateOf(true) }
            val vm: MainViewModel = viewModel()

            if (showSplash) {
                SplashScreen(onFinished = { showSplash = false })
            } else {
                AtlasTheme {
                    MainScreen(vm = vm)
                }
            }
        }
    }
}