package com.atlaslight.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlaslight.app.ui.MainScreen
import com.atlaslight.app.ui.MainViewModel
import com.atlaslight.app.ui.SplashScreen
import com.atlaslight.app.ui.theme.AtlasTheme

class MainActivity : ComponentActivity() {

    private lateinit var vm: MainViewModel

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.all { it }
        if (granted) {
            vm.startScan()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            vm = viewModel()
            var showSplash by remember { mutableStateOf(true) }
            val theme by vm.theme.collectAsState()

            if (showSplash) {
                SplashScreen(onFinished = {
                    showSplash = false
                    requestBlePermissions()
                })
            } else {
                AtlasTheme(theme = theme) {
                    MainScreen(vm = vm)
                }
            }
        }
    }

    private fun requestBlePermissions() {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
            permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }
}