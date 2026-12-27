package com.atlaslight.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atlaslight.app.ble.ElkProtocol
import com.atlaslight.app.data.LedDevice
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
            ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surface) {
                Column(Modifier.fillMaxHeight()) {
                    Spacer(Modifier.height(24.dp))
                    Text("Atlas", modifier = Modifier.padding(horizontal = 24.dp), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(32.dp))
                    NavigationDrawerItem(icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Настройки") }, selected = false, onClick = { }, modifier = Modifier.padding(horizontal = 12.dp))
                    NavigationDrawerItem(icon = { Icon(Icons.Default.Group, null) }, label = { Text("Группы драйверов") }, selected = false, onClick = { }, modifier = Modifier.padding(horizontal = 12.dp))
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.fillMaxWidth().height(120.dp).background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF4A1C2A), Color(0xFF6B2A3A)))))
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
                                Text(status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        },
                        actions = {
                            IconButton(onClick = { if (isScanning) vm.stopScan() else vm.startScan() }) {
                                Icon(if (isScanning) Icons.Default.Stop else Icons.Outlined.BluetoothSearching, contentDescription = "Scan", tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                    )
                },
                containerColor = MaterialTheme.colorScheme.background
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp).padding(bottom = 80.dp)) {
                    Text("Устройства", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 12.dp))
                    if (devices.isEmpty()) {
                        Box(Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surface), contentAlignment = Alignment.Center) {
                            Text(if (isScanning) "Поиск…" else "Нажмите для поиска", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
                            items(devices) { device ->
                                DeviceChip(device, device.address == selected, onClick = { vm.selectDevice(device.address); if (!device.isConnected) vm.connect(device.address) }, onLongClick = { vm.disconnect(device.address) })
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    if (selectedDevice != null) {
                        ControlPanel(device = selectedDevice, vm = vm)
                    } else {
                        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Text("Выберите устройство", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(90.dp).background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF4A1C2A), Color(0xFF6B2A3A)))),
                contentAlignment = Alignment.Center
            ) {
                Text("Atlas X", color = Color(0xFFE8D0D6), fontWeight = FontWeight.Medium, fontSize = 18.sp, letterSpacing = 2.sp)
            }
        }
    }
}

@Composable
private fun DeviceChip(device: LedDevice, selected: Boolean, onClick: () -> Unit, onLongClick: () -> Unit) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(if (selected) 1.dp else 0.dp, borderColor),
        modifier = Modifier.width(130.dp).pointerInput(Unit) { detectTapGestures(onTap = { onClick() }, onLongPress = { onLongClick() }) }
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(device.displayName, maxLines = 1, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(if (device.isConnected) Color(0xFFB0B0B8) else Color(0xFF505058)))
                Spacer(Modifier.width(6.dp))
                Text(if (device.isConnected) "Online" else "Offline", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ControlPanel(device: LedDevice, vm: MainViewModel) {
    val brightness by vm.brightness.collectAsState()
    val speed by vm.effectSpeed.collectAsState()

    val presets = listOf(
        Color(0xFFFF0000), Color(0xFF00FF00), Color(0xFF0000FF),
        Color(0xFFFFFF00), Color(0xFF00FFFF), Color(0xFFFF00FF),
        Color(0xFFFFFFFF), Color(0xFFFF8800),
        Color(0xFFFF4444), Color(0xFFCC0000), Color(0xFF880000),
        Color(0xFF44FF44), Color(0xFF00CC00), Color(0xFF008800),
        Color(0xFF4444FF), Color(0xFF0000CC), Color(0xFF000088),
        Color(0xFFFFAA00), Color(0xFFFF5500), Color(0xFFAA00FF),
        Color(0xFF00AAFF), Color(0xFF88FF88), Color(0xFFFF88AA),
        Color(0xFFCCCCCC), Color(0xFF888888), Color(0xFF444444)
    )

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilledTonalButton(onClick = { vm.power(true) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) { Text("On") }
            FilledTonalButton(onClick = { vm.power(false) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) { Text("Off") }
        }

        Spacer(Modifier.height(20.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .height(320.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(presets.chunked(2)) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { preset ->
                            Box(
                                Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(preset)
                                    .border(0.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                    .clickable {
                                        vm.applyPresetColor(
                                            (preset.red * 255).toInt(),
                                            (preset.green * 255).toInt(),
                                            (preset.blue * 255).toInt()
                                        )
                                    }
                            )
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(48.dp)
            ) {
                Text("${brightness.toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                VerticalIosSlider(
                    value = brightness,
                    onValueChange = { /* визуал только локально */ },
                    onValueChangeFinished = { vm.setBrightness(it) },
                    valueRange = 1f..100f,
                    modifier = Modifier
                        .width(36.dp)
                        .height(260.dp)
                )
            }
        }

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
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        )
    }
}

@Composable
private fun VerticalIosSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier
) {
    var localValue by remember { mutableFloatStateOf(value) }

    LaunchedEffect(value) {
        localValue = value
    }

    val fraction = (localValue - valueRange.start) / (valueRange.endInclusive - valueRange.start)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val newFraction = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                        localValue = valueRange.start + newFraction * (valueRange.endInclusive - valueRange.start)
                        onValueChange(localValue)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val newFraction = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                        localValue = valueRange.start + newFraction * (valueRange.endInclusive - valueRange.start)
                        onValueChange(localValue)
                    },
                    onDragEnd = {
                        onValueChangeFinished(localValue)
                    }
                )
            }
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(fraction)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                            MaterialTheme.colorScheme.primary
                        )
                    )
                )
        )
    }
}