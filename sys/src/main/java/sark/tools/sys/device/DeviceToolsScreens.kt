package sark.tools.sys.device

import android.app.Activity
import android.bluetooth.BluetoothManager
import android.content.Context
import android.nfc.NfcAdapter
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material.icons.filled.RingVolume
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

@Composable
fun SysBluetoothFinderScreen() {
    val context = LocalContext.current
    val btManager = remember { context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager }
    val adapter = btManager?.adapter
    val isSupported = adapter != null
    val isEnabled = remember(adapter) {
        try { adapter?.isEnabled == true } catch (_: SecurityException) { false }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Bluetooth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Bluetooth Proximity Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                MetricLine("Hardware Supported", if (isSupported) "Yes" else "No")
                MetricLine("Adapter State", if (isEnabled) "Enabled" else "Off or Permission Needed")
                Text(
                    "Grant Nearby Devices (BLUETOOTH_SCAN / BLUETOOTH_CONNECT) permission in Android Settings to discover nearby BLE trackers, earbuds, and speakers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SysNfcToolkitScreen() {
    val context = LocalContext.current
    val adapter = remember { NfcAdapter.getDefaultAdapter(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Nfc, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("NFC Hardware Diagnostics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                MetricLine("NFC Supported", if (adapter != null) "Yes" else "No")
                MetricLine("NFC Enabled", if (adapter?.isEnabled == true) "Yes" else "No")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    MetricLine("Secure NFC Supported", if (adapter?.isSecureNfcSupported == true) "Yes" else "No")
                    MetricLine("Secure NFC Active", if (adapter?.isSecureNfcEnabled == true) "Yes" else "No")
                }
                Text(
                    "Hold an NDEF-compatible tag against the back of your device when NFC is enabled to inspect tags.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SysScreenGridScreen() {
    var showGrid by remember { mutableStateOf(false) }
    val modes = listOf("White Grid" to Color.White, "Black Grid" to Color.Black, "Red" to Color.Red, "Green" to Color.Green, "Blue" to Color.Blue)
    var modeIndex by remember { mutableIntStateOf(0) }

    if (showGrid) {
        val (label, bg) = modes[modeIndex % modes.size]
        val lineColor = if (bg == Color.White) Color(0xFF334155) else Color.White.copy(alpha = 0.55f)
        Dialog(
            onDismissRequest = { showGrid = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bg)
                    .clickable {
                        if (modeIndex >= modes.lastIndex) {
                            showGrid = false
                            modeIndex = 0
                        } else {
                            modeIndex++
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 64f
                    var x = 0f
                    while (x < size.width) {
                        drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5f)
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
                        y += step
                    }
                }
                Text(
                    text = "$label • Tap to cycle (${modeIndex + 1}/${modes.size})",
                    color = if (bg == Color.White) Color.Black else Color.White,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(24.dp)
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.GridOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Screen Test Grid", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                    "Launch a full-screen uniformity and alignment grid to inspect screen protectors, dust, scratches, and stuck pixels.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = { modeIndex = 0; showGrid = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Start Full-Screen Grid")
                }
            }
        }
    }
}

@Composable
fun SysVibrationPatternsScreen() {
    val context = LocalContext.current
    val patterns = remember {
        listOf(
            "Single Tap" to longArrayOf(0, 60),
            "Double Tap" to longArrayOf(0, 80, 90, 80),
            "Heartbeat" to longArrayOf(0, 100, 120, 160, 420),
            "Pulse" to longArrayOf(0, 140, 100, 140, 100, 140),
            "Wave" to longArrayOf(0, 60, 50, 110, 50, 180, 50, 110, 50, 60),
            "SOS Morse" to longArrayOf(0, 90, 80, 90, 80, 90, 160, 260, 80, 260, 80, 260, 160, 90, 80, 90, 80, 90),
        )
    }
    var lastPlayed by remember { mutableStateOf("None") }

    fun play(name: String, timings: LongArray) {
        lastPlayed = name
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
        vibrator.vibrate(VibrationEffect.createWaveform(timings, -1))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.RingVolume, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Haptic & Vibration Patterns", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text("Last played: $lastPlayed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                patterns.forEach { (name, timings) ->
                    OutlinedButton(onClick = { play(name, timings) }, modifier = Modifier.fillMaxWidth()) {
                        Text(name)
                    }
                }
            }
        }
    }
}

@Composable
fun SysScreenDimmerScreen() {
    val context = LocalContext.current
    val activity = context as? Activity
    var brightness by remember { mutableFloatStateOf(0.5f) }
    var warmth by remember { mutableFloatStateOf(0.2f) }

    DisposableEffect(Unit) {
        onDispose {
            activity?.window?.attributes = activity?.window?.attributes?.apply {
                screenBrightness = -1f
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.BrightnessMedium, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Screen Dimmer & Warmth", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text("Window Brightness: ${(brightness * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = brightness,
                    onValueChange = {
                        brightness = it
                        activity?.window?.attributes = activity?.window?.attributes?.apply {
                            screenBrightness = it.coerceIn(0.01f, 1f)
                        }
                    }
                )
                Text("Warm Amber Filter Preview: ${(warmth * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                Slider(value = warmth, onValueChange = { warmth = it })
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(
                            Color(0xFFFF9800).copy(alpha = (warmth * 0.6f).coerceIn(0f, 0.6f)),
                            RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Reading filter preview", style = MaterialTheme.typography.bodyMedium)
                }
                OutlinedButton(
                    onClick = {
                        brightness = 0.5f
                        warmth = 0f
                        activity?.window?.attributes = activity?.window?.attributes?.apply {
                            screenBrightness = -1f
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Reset Brightness") }
            }
        }
    }
}

@Composable
fun SysSystemUptimeScreen() {
    var elapsedMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var awakeMs by remember { mutableLongStateOf(SystemClock.uptimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            elapsedMs = SystemClock.elapsedRealtime()
            awakeMs = SystemClock.uptimeMillis()
            delay(1000)
        }
    }

    val deepSleepMs = (elapsedMs - awakeMs).coerceAtLeast(0L)
    val awakePct = if (elapsedMs > 0) ((awakeMs * 100.0) / elapsedMs).toInt() else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("System Uptime & Sleep Cycles", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                MetricLine("Total Since Boot", formatDuration(elapsedMs))
                MetricLine("CPU Awake Time", formatDuration(awakeMs))
                MetricLine("Deep Sleep Time", formatDuration(deepSleepMs))
                MetricLine("Awake Ratio", "$awakePct%")
                MetricLine("Kernel ABI", Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown")
            }
        }
    }
}

@Composable
private fun MetricLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold)
    }
}

private fun formatDuration(ms: Long): String {
    val totalSec = ms / 1000
    val d = totalSec / 86400
    val h = (totalSec % 86400) / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (d > 0) "${d}d ${h}h ${m}m ${s}s" else "${h}h ${m}m ${s}s"
}
