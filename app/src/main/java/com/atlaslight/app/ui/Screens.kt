package com.atlaslight.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BluetoothSearching
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atlaslight.app.ble.ElkProtocol
import com.atlaslight.app.data.LedDevice
import kotlin.math.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(vm: MainViewModel) {
    val devices by vm.devices.collectAsState()
    val isScanning by vm.isScanning.collectAsState()
    val status by vm.status.collectAsState()
    val selected by vm.selectedAddress.collectAsState()
    val selectedDevice = devices.find { it.address == selected }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(Modifier.fillMaxHeight()) {
                    Spacer(Modifier.height(24.dp))
                    Text(
                        "Atlas",
                        modifier = Modifier.padding(horizontal = 24.dp),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(32.dp))

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Settings, null) },
                        label = { Text("Настройки") },
                        selected = false,
                        onClick = { },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Group, null) },
                        label = { Text("Группы драйверов") },
                        selected = false,
                        onClick = { },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    Spacer(Modifier.weight(1f))

                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFF4A1C2A),
                                        Color(0xFF6B2A3A)
                                    )
                                )
                            )
                    )
                }
            }
        }
    ) {
        Box(Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text("Atlas", fontWeight = FontWeight.Medium, letterSpacing = 1.sp)
                                Text(
                                    status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = {
                                scope.launch { drawerState.open() }
                            }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        },
                        actions = {
                            IconButton(onClick = {
                                if (isScanning) vm.stopScan() else vm.startScan()
                            }) {
                                Icon(
                                    if (isScanning) Icons.Default.Stop else Icons.Outlined.BluetoothSearching,
                                    contentDescription = "Scan",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                },
                containerColor = MaterialTheme.colorScheme.background
            ) { padding ->
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 80.dp)
                ) {
                    Text(
                        "Устройства",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    if (devices.isEmpty()) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (isScanning) "Поиск…" else "Нажмите для поиска",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(devices) { device ->
                                DeviceChip(
                                    device = device,
                                    selected = device.address == selected,
                                    onClick = {
                                        vm.selectDevice(device.address)
                                        if (!device.isConnected) vm.connect(device.address)
                                    },
                                    onLongClick = { vm.disconnect(device.address) }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(28.dp))

                    if (selectedDevice != null) {
                        ControlPanel(device = selectedDevice, vm = vm)
                    } else {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Выберите устройство",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Бордовый градиент внизу главного экрана с надписью Atlas X
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF4A1C2A),
                                Color(0xFF6B2A3A)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Atlas X",
                    color = Color(0xFFE8D0D6),
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}

@Composable
private fun DeviceChip(
    device: LedDevice,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            width = if (selected) 1.dp else 0.dp,
            color = borderColor
        ),
        modifier = Modifier
            .width(130.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { onLongClick() }
                )
            }
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(
                device.displayName,
                maxLines = 1,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (device.isConnected) Color(0xFFB0B0B8)
                            else Color(0xFF505058)
                        )
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (device.isConnected) "Online" else "Offline",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ControlPanel(device: LedDevice, vm: MainViewModel) {
    val color by vm.selectedColor.collectAsState()
    val brightness by vm.brightness.collectAsState()
    val speed by vm.effectSpeed.collectAsState()

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FilledTonalButton(
                onClick = { vm.power(true) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text("On")
            }
            FilledTonalButton(
                onClick = { vm.power(false) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text("Off")
            }
        }

        Spacer(Modifier.height(24.dp))

        Text("Color", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        ColorWheel(
            selectedColor = color,
            onColorSelected = { vm.setColor(it) },
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(horizontal = 48.dp)
                .padding(vertical = 4.dp)
        )

        Spacer(Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val presets = listOf(
                Triple(255, 0, 0), Triple(0, 255, 0), Triple(0, 0, 255),
                Triple(255, 255, 0), Triple(0, 255, 255), Triple(255, 0, 255),
                Triple(255, 255, 255), Triple(200, 200, 200)
            )
            items(presets) { (r, g, b) ->
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(r, g, b))
                        .border(0.5.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        .clickable { vm.applyPresetColor(r, g, b) }
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Brightness  ${brightness.toInt()}%",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))

        Slider(
            value = brightness,
            onValueChange = { vm.setBrightness(it) },
            valueRange = 1f..100f,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            )
        )

        Spacer(Modifier.height(16.dp))

        Text("Effects", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ElkProtocol.EFFECT_PRESETS) { preset ->
                FilterChip(
                    selected = device.lastEffect == preset.mode,
                    onClick = { vm.setEffect(preset.mode) },
                    label = { Text(preset.name, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("Speed  ${speed.toInt()}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Slider(
            value = speed,
            onValueChange = { vm.setEffectSpeed(it) },
            valueRange = 0f..100f,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            )
        )
    }
}

@Composable
fun ColorWheel(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        onColorSelected(colorFromOffset(offset, size.width.toFloat()))
                    }
                    detectDragGestures { change, _ ->
                        change.consume()
                        onColorSelected(colorFromOffset(change.position, size.width.toFloat()))
                    }
                }
        ) {
            val radius = size.minDimension / 2
            val center = Offset(size.width / 2, size.height / 2)

            for (angle in 0 until 360 step 2) {
                val rad = Math.toRadians(angle.toDouble())
                val color = Color.hsv(angle.toFloat(), 0.7f, 0.9f)
                drawLine(
                    color = color,
                    start = center,
                    end = Offset(
                        center.x + (radius * cos(rad)).toFloat(),
                        center.y + (radius * sin(rad)).toFloat()
                    ),
                    strokeWidth = 6f
                )
            }

            drawCircle(
                color = selectedColor,
                radius = radius * 0.16f,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.4f),
                radius = radius * 0.16f,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
            )
        }
    }
}

private fun colorFromOffset(offset: Offset, size: Float): Color {
    val center = size / 2
    val dx = offset.x - center
    val dy = offset.y - center
    val angle = (atan2(dy, dx) * 180 / Math.PI).toFloat()
    val hue = (angle + 360) % 360
    return Color.hsv(hue, 0.7f, 0.9f)
}