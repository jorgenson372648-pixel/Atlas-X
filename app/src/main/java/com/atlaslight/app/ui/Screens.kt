package com.atlaslight.app.ui

import android.os.Build
import android.os.VibrationEffect
import android.os.VibratorManager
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atlaslight.app.ble.ElkProtocol
import com.atlaslight.app.data.LedDevice
import com.atlaslight.app.ui.theme.AppTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(vm: MainViewModel) {
    val devices by vm.devices.collectAsState()
    val isScanning by vm.isScanning.collectAsState()
    val status by vm.status.collectAsState()
    val selected by vm.selectedAddress.collectAsState()
    val groups by vm.groups.collectAsState()
    val activeGroup by vm.activeGroup.collectAsState()
    val theme by vm.theme.collectAsState()

    val selectedDevice = devices.find { it.address == selected }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showThemeDialog by remember { mutableStateOf(false) }
    var showGroupDialog by remember { mutableStateOf(false) }

    if (showThemeDialog) {
        ThemePickerDialog(
            current = theme,
            onSelect = { vm.setTheme(it); showThemeDialog = false },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showGroupDialog) {
        CreateGroupDialog(
            devices = devices,
            onCreate = { name, addrs ->
                vm.createGroup(name, addrs)
                showGroupDialog = false
            },
            onDismiss = { showGroupDialog = false }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surface) {
                Column(Modifier.fillMaxHeight()) {
                    Spacer(Modifier.height(24.dp))
                    Text("Atlas", modifier = Modifier.padding(horizontal = 24.dp), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(32.dp))

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Palette, null) },
                        label = { Text("Тема: ${themeLabel(theme)}") },
                        selected = false,
                        onClick = { showThemeDialog = true },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Group, null) },
                        label = { Text("Группы (${groups.size})") },
                        selected = false,
                        onClick = { showGroupDialog = true },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    if (groups.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("Группы", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 28.dp))
                        groups.forEach { (name, _) ->
                            NavigationDrawerItem(
                                label = { Text(name) },
                                selected = activeGroup == name,
                                onClick = { vm.selectGroup(name) },
                                modifier = Modifier.padding(horizontal = 12.dp),
                                badge = {
                                    IconButton(onClick = { vm.deleteGroup(name) }) {
                                        Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))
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
                                Text(
                                    if (activeGroup != null) "Группа: $activeGroup" else "Atlas",
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 1.sp
                                )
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
                                DeviceChip(
                                    device = device,
                                    selected = device.address == selected && activeGroup == null,
                                    onClick = { vm.selectDevice(device.address); if (!device.isConnected) vm.connect(device.address) },
                                    onLongClick = { vm.disconnect(device.address) }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    if (selectedDevice != null || activeGroup != null) {
                        ControlPanel(device = selectedDevice, vm = vm)
                    } else {
                        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Text("Выберите устройство или группу", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Atlas-X",
                    color = if (theme == AppTheme.Light) Color.Black else Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 28.sp,
                    letterSpacing = 3.sp
                )
            }
        }
    }
}

private fun themeLabel(theme: AppTheme) = when (theme) {
    AppTheme.Black -> "Чёрная"
    AppTheme.DarkBlue -> "Тёмно-синяя"
    AppTheme.Light -> "Светлая"
}

@Composable
private fun ThemePickerDialog(current: AppTheme, onSelect: (AppTheme) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Тема") },
        text = {
            Column {
                AppTheme.entries.forEach { theme ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(theme) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = current == theme, onClick = { onSelect(theme) })
                        Spacer(Modifier.width(8.dp))
                        Text(themeLabel(theme))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } }
    )
}

@Composable
private fun CreateGroupDialog(
    devices: List<LedDevice>,
    onCreate: (String, List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    val selected = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая группа") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Text("Выбери устройства:", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(8.dp))
                devices.forEach { device ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (device.address in selected) selected.remove(device.address)
                                else selected.add(device.address)
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = device.address in selected, onCheckedChange = null)
                        Spacer(Modifier.width(8.dp))
                        Text(device.displayName)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank() && selected.isNotEmpty()) onCreate(name, selected.toList()) },
                enabled = name.isNotBlank() && selected.isNotEmpty()
            ) { Text("Создать") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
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
            if (device.isConnected) {
                Text(device.typeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun ControlPanel(device: LedDevice?, vm: MainViewModel) {
    val brightness by vm.brightness.collectAsState()
    val speed by vm.effectSpeed.collectAsState()
    val isOn by vm.isOn.collectAsState()
    val caps = device?.capabilities

    val presets = listOf(
        Color(0xFFFF0000), Color(0xFFFF4400), Color(0xFFFF8800), Color(0xFFFFCC00), Color(0xFFFFFF00), Color(0xFFCCFF00),
        Color(0xFF88FF00), Color(0xFF44FF00), Color(0xFF00FF00), Color(0xFF00FF44), Color(0xFF00FF88), Color(0xFF00FFCC),
        Color(0xFF00FFFF), Color(0xFF00CCFF), Color(0xFF0088FF), Color(0xFF0044FF), Color(0xFF0000FF), Color(0xFF4400FF),
        Color(0xFF8800FF), Color(0xFFCC00FF), Color(0xFFFF00FF), Color(0xFFFF00CC), Color(0xFFFF0088), Color(0xFFFF0044),
        Color(0xFFFFFFFF), Color(0xFFCCCCCC), Color(0xFF999999), Color(0xFF666666), Color(0xFF333333), Color(0xFF000000)
    )

    Column(Modifier.fillMaxSize()) {
        Button(
            onClick = { vm.power(!isOn) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(if (isOn) "On" else "Off", fontSize = 18.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.height(16.dp))

        if (caps?.supportsBrightness != false) {
            Row(
                Modifier.fillMaxWidth().height(if (caps?.supportsRGB != false) 260.dp else 180.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (caps?.supportsRGB != false) {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        presets.chunked(6).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                row.forEach { preset ->
                                    Box(
                                        Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(preset)
                                            .border(0.5.dp, Color.White.copy(alpha = 0.2f), CircleShape)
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
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(80.dp)
                ) {
                    Text("${brightness.toInt()}%", style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(4.dp))
                    VerticalIosSlider(
                        value = brightness,
                        onValueChange = { vm.setBrightness(it) },
                        valueRange = 5f..100f,
                        step = 5f,
                        modifier = Modifier.width(64.dp).height(if (caps?.supportsRGB != false) 220.dp else 140.dp)
                    )
                }
            }
        }

        if (caps?.supportsEffects != false) {
            Spacer(Modifier.height(12.dp))
            Text("Effects", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ElkProtocol.EFFECT_PRESETS) { preset ->
                    FilterChip(
                        selected = device?.lastEffect == preset.mode,
                        onClick = { vm.setEffect(preset.mode) },
                        label = { Text(preset.name) }
                    )
                }
            }
        }

        if (caps?.supportsSpeed != false && caps?.supportsEffects != false) {
            Spacer(Modifier.height(12.dp))
            Text("Speed: ${speed.toInt()}", style = MaterialTheme.typography.labelMedium)
            Slider(
                value = speed,
                onValueChange = { vm.setEffectSpeed(it) },
                valueRange = 0f..100f
            )
        }
    }
}

@Composable
private fun VerticalIosSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float = 5f,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    var isDragging by remember { mutableStateOf(false) }
    var localValue by remember { mutableFloatStateOf(value) }
    var lastHapticValue by remember { mutableFloatStateOf(value) }

    LaunchedEffect(value) {
        if (!isDragging) localValue = value
    }

    fun performHaptic() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibrator = (context.getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        } catch (_: Exception) {}
    }

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                    onDrag = { change, _ ->
                        change.consume()
                        val height = size.height.toFloat()
                        val y = change.position.y.coerceIn(0f, height)
                        val fraction = 1f - (y / height)
                        var newValue = valueRange.start + fraction * (valueRange.endInclusive - valueRange.start)

                        val snapped = (newValue / step).roundToInt() * step
                        newValue = snapped.coerceIn(valueRange)

                        if (newValue != localValue) {
                            localValue = newValue
                            onValueChange(newValue)
                            if (newValue != lastHapticValue) {
                                lastHapticValue = newValue
                                performHaptic()
                            }
                        }
                    }
                )
            }
    ) {
        val fraction = ((localValue - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
        val sliderHeight = maxHeight

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(fraction)
                .align(Alignment.BottomCenter)
                .background(
                    if (isDragging) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .align(Alignment.BottomCenter)
                .offset(y = -sliderHeight * fraction)
                .background(Color.White.copy(alpha = 0.95f), RoundedCornerShape(3.dp))
        )
    }
}