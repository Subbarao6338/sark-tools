package sark.tools.sys.devpulse

import android.Manifest
import android.app.ActivityManager
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.Process
import android.os.StatFs
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import sark.tools.sys.ui.copyToClipboard
import java.io.File
import java.net.Inet4Address
import java.net.NetworkInterface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.sin

/** Executive overview dashboard mirroring DevPulse DashboardScreen. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DevPulseDashboardScreen(onOpenTool: (String) -> Unit) {
    val context = LocalContext.current
    var batteryPct by remember { mutableIntStateOf(0) }
    var batteryTemp by remember { mutableStateOf("N/A") }
    var charging by remember { mutableStateOf("Unknown") }
    var ramUsed by remember { mutableStateOf(0L) }
    var ramTotal by remember { mutableStateOf(1L) }
    var storageUsed by remember { mutableStateOf(0L) }
    var storageTotal by remember { mutableStateOf(1L) }
    var uptimeStr by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            runCatching {
                val bi = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val lvl = bi?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                val scale = bi?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
                if (lvl >= 0 && scale > 0) batteryPct = (lvl * 100) / scale
                val temp = bi?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
                batteryTemp = String.format(Locale.US, "%.1f °C", temp / 10.0)
                val status = bi?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
                charging = when (status) {
                    BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
                    BatteryManager.BATTERY_STATUS_FULL -> "Full"
                    BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
                    else -> "Not Charging"
                }
            }
            runCatching {
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                if (am != null) {
                    val mi = ActivityManager.MemoryInfo()
                    am.getMemoryInfo(mi)
                    ramTotal = mi.totalMem.coerceAtLeast(1L)
                    ramUsed = (mi.totalMem - mi.availMem).coerceAtLeast(0L)
                }
            }
            runCatching {
                val st = StatFs(Environment.getDataDirectory().path)
                storageTotal = st.totalBytes.coerceAtLeast(1L)
                storageUsed = (st.totalBytes - st.availableBytes).coerceAtLeast(0L)
            }
            uptimeStr = formatUptime(SystemClock.elapsedRealtime())
            delay(2000L)
        }
    }

    val ramFraction = (ramUsed.toFloat() / ramTotal.toFloat()).coerceIn(0f, 1f)
    val storageFraction = (storageUsed.toFloat() / storageTotal.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "${Build.MANUFACTURER} ${Build.MODEL}") {
            DevMetricRow("Android", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            DevMetricRow("Security Patch", Build.VERSION.SECURITY_PATCH)
            DevMetricRow("CPU Cores", "${Runtime.getRuntime().availableProcessors()} cores")
            DevMetricRow("Uptime", uptimeStr)
        }

        DevSectionCard(title = "Battery & Thermals") {
            DevMetricRow("Level", "$batteryPct% ($charging)")
            DevMetricRow("Temperature", batteryTemp)
            LinearProgressIndicator(
                progress = { (batteryPct / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )
        }

        DevSectionCard(title = "RAM & Internal Storage") {
            DevMetricRow("RAM Used", "${formatBytes(ramUsed)} / ${formatBytes(ramTotal)}")
            LinearProgressIndicator(progress = { ramFraction }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(6.dp))
            DevMetricRow("Storage Used", "${formatBytes(storageUsed)} / ${formatBytes(storageTotal)}")
            LinearProgressIndicator(progress = { storageFraction }, modifier = Modifier.fillMaxWidth())
        }

        DevSectionCard(title = "Quick Jump") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "devpulse_device" to "Device",
                    "devpulse_system" to "OS Info",
                    "devpulse_wifi" to "Wi-Fi",
                    "devpulse_data_usage" to "Data Usage",
                    "devpulse_permissions" to "Permissions",
                    "devpulse_interactive_tests" to "HW Tests",
                    "devpulse_export" to "Export",
                    "devpulse_cpu" to "CPU",
                    "devpulse_sensors" to "Sensors"
                ).forEach { (id, label) ->
                    AssistChip(onClick = { onOpenTool(id) }, label = { Text(label) })
                }
            }
        }
    }
}

/** Hardware device profile screen (DevPulse DeviceScreen). */
@Composable
fun DevPulseDeviceScreen() {
    val rows = remember {
        buildList {
            add("Manufacturer" to Build.MANUFACTURER)
            add("Brand" to Build.BRAND)
            add("Model" to Build.MODEL)
            add("Product" to Build.PRODUCT)
            add("Device" to Build.DEVICE)
            add("Board" to Build.BOARD)
            add("Hardware" to Build.HARDWARE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add("SoC Manufacturer" to Build.SOC_MANUFACTURER)
                add("SoC Model" to Build.SOC_MODEL)
            }
            add("Supported ABIs" to Build.SUPPORTED_ABIS.joinToString(", "))
            add("Bootloader" to Build.BOOTLOADER)
            add("Radio" to (Build.getRadioVersion() ?: "N/A"))
            add("Fingerprint" to Build.FINGERPRINT)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Device Hardware Profile") {
            rows.forEach { (k, v) -> DevMetricRow(k, v) }
        }
    }
}

/** OS, kernel, runtime and build inspector (DevPulse SystemScreen). */
@Composable
fun DevPulseSystemScreen() {
    val kernel = remember {
        runCatching {
            val proc = File("/proc/version")
            if (proc.exists() && proc.canRead()) proc.readText().trim().take(120)
            else System.getProperty("os.version") ?: "Unknown"
        }.getOrDefault("Unknown")
    }
    val rt = Runtime.getRuntime()
    val rows = remember {
        listOf(
            "Android Version" to Build.VERSION.RELEASE,
            "SDK / API Level" to "${Build.VERSION.SDK_INT}",
            "Security Patch" to Build.VERSION.SECURITY_PATCH,
            "Build ID" to Build.ID,
            "Display Build" to Build.DISPLAY,
            "Build Type" to Build.TYPE,
            "Build Tags" to Build.TAGS,
            "Host" to Build.HOST,
            "Kernel" to kernel,
            "JVM Version" to (System.getProperty("java.vm.version") ?: "N/A"),
            "Max Heap" to formatBytes(rt.maxMemory()),
            "Allocated Heap" to formatBytes(rt.totalMemory()),
            "Free Heap" to formatBytes(rt.freeMemory()),
            "Uptime" to formatUptime(SystemClock.elapsedRealtime()),
            "Locale" to Locale.getDefault().toLanguageTag(),
            "Time Zone" to TimeZone.getDefault().id,
            "Treble Enabled" to (getSystemProp("ro.treble.enabled") ?: "Unknown"),
            "VNDK Version" to (getSystemProp("ro.vndk.version") ?: "Unknown")
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "System & OS Details") {
            rows.forEach { (k, v) -> DevMetricRow(k, v) }
        }
    }
}

/** Live Wi-Fi Analyzer (DevPulse WifiAnalyzerScreen). */
@Composable
fun DevPulseWifiAnalyzerScreen() {
    val context = LocalContext.current
    var refreshTick by remember { mutableIntStateOf(0) }
    val infoRows = remember(refreshTick) {
        runCatching {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val caps = cm?.activeNetwork?.let { cm.getNetworkCapabilities(it) }
            val hasWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            val wifiInfo = @Suppress("DEPRECATION") wm?.connectionInfo
            val rssi = wifiInfo?.rssi ?: -127
            val freq = wifiInfo?.frequency ?: 0
            val channel = freqToWifiChannel(freq)
            val linkSpeed = wifiInfo?.linkSpeed ?: -1
            val quality = ((rssi + 100) * 2).coerceIn(0, 100)
            val ip = wifiInfo?.ipAddress?.takeIf { it != 0 }?.let {
                String.format(Locale.US, "%d.%d.%d.%d", it and 0xff, (it shr 8) and 0xff, (it shr 16) and 0xff, (it shr 24) and 0xff)
            } ?: getLocalIpv4()
            listOf(
                "Wi-Fi Enabled" to if (wm?.isWifiEnabled == true) "Yes" else "No",
                "Connected (Wi-Fi)" to if (hasWifi) "Yes" else "No",
                "Signal (RSSI)" to if (rssi > -127) "$rssi dBm ($quality%)" else "N/A",
                "Link Speed" to if (linkSpeed > 0) "$linkSpeed Mbps" else "N/A",
                "Frequency" to if (freq > 0) "$freq MHz" else "N/A",
                "Channel" to if (channel > 0) "Ch $channel (${if (freq >= 5000) "5/6 GHz" else "2.4 GHz"})" else "N/A",
                "IPv4 Address" to ip,
                "5 GHz Support" to if (wm?.is5GHzBandSupported == true) "Yes" else "No",
                "6 GHz Support" to if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && wm?.is6GHzBandSupported == true) "Yes" else "No"
            )
        }.getOrElse { err ->
            listOf("Status" to "Unavailable (${err.javaClass.simpleName})")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Wi-Fi Analyzer") {
            infoRows.forEach { (k, v) -> DevMetricRow(k, v) }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { refreshTick++ }, modifier = Modifier.fillMaxWidth()) {
                Text("Refresh Wi-Fi Signal")
            }
        }
    }
}

/** Live network data usage counters via TrafficStats (DevPulse DataUsageScreen). */
@Composable
fun DevPulseDataUsageScreen() {
    var totalRx by remember { mutableStateOf(0L) }
    var totalTx by remember { mutableStateOf(0L) }
    var mobileRx by remember { mutableStateOf(0L) }
    var mobileTx by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            totalRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
            totalTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
            mobileRx = TrafficStats.getMobileRxBytes().coerceAtLeast(0L)
            mobileTx = TrafficStats.getMobileTxBytes().coerceAtLeast(0L)
            delay(1500L)
        }
    }

    val wifiRx = (totalRx - mobileRx).coerceAtLeast(0L)
    val wifiTx = (totalTx - mobileTx).coerceAtLeast(0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Since Boot — Total Traffic") {
            DevMetricRow("Total Received (RX)", formatBytes(totalRx))
            DevMetricRow("Total Sent (TX)", formatBytes(totalTx))
            DevMetricRow("Combined", formatBytes(totalRx + totalTx))
        }
        DevSectionCard(title = "Mobile Data") {
            DevMetricRow("Mobile RX", formatBytes(mobileRx))
            DevMetricRow("Mobile TX", formatBytes(mobileTx))
        }
        DevSectionCard(title = "Wi-Fi / Other (Estimated)") {
            DevMetricRow("Wi-Fi RX", formatBytes(wifiRx))
            DevMetricRow("Wi-Fi TX", formatBytes(wifiTx))
        }
    }
}

/** Live permissions status auditor (DevPulse PermissionsScreen). */
@Composable
fun DevPulsePermissionsScreen() {
    val context = LocalContext.current
    val items = remember {
        listOf(
            "Network State" to (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_NETWORK_STATE) == PackageManager.PERMISSION_GRANTED),
            "Wi-Fi State" to (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_WIFI_STATE) == PackageManager.PERMISSION_GRANTED),
            "Vibrate" to (ContextCompat.checkSelfPermission(context, Manifest.permission.VIBRATE) == PackageManager.PERMISSION_GRANTED),
            "Camera (Torch/Specs)" to (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED),
            "Notifications" to if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true,
            "Usage Access" to hasUsageStatsAccess(context),
            "Overlay (Draw Over Apps)" to Settings.canDrawOverlays(context),
            "Internet (Policy)" to (ContextCompat.checkSelfPermission(context, Manifest.permission.INTERNET) == PackageManager.PERMISSION_GRANTED)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Sark System Tools Permissions") {
            items.forEach { (name, granted) ->
                val label = if (name == "Internet (Policy)") {
                    if (granted) "GRANTED (Unexpected)" else "OFFLINE (Enforced)"
                } else {
                    if (granted) "Granted" else "Not Granted"
                }
                DevMetricRow(name, label)
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = android.net.Uri.parse("package:${context.packageName}")
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open App Permissions Settings")
            }
            OutlinedButton(
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open Usage Access Settings")
            }
        }
    }
}

/** Diagnostic report exporter (TXT / JSON) via Clipboard or Android Share Sheet. */
@Composable
fun DevPulseExportScreen() {
    val context = LocalContext.current
    var asJson by remember { mutableStateOf(false) }

    val report = remember(asJson) {
        buildDiagnosticReport(context, asJson)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !asJson, onClick = { asJson = false }, label = { Text("Plain Text") })
            FilterChip(selected = asJson, onClick = { asJson = true }, label = { Text("JSON") })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { copyToClipboard(context, "DevPulse Report", report) },
                modifier = Modifier.weight(1f)
            ) { Text("Copy Report") }
            OutlinedButton(
                onClick = {
                    runCatching {
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = if (asJson) "application/json" else "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Sark System Tools Report")
                            putExtra(Intent.EXTRA_TEXT, report)
                        }
                        context.startActivity(Intent.createChooser(share, "Share Diagnostic Report").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Share Report") }
        }
        DevSectionCard(title = "Preview") {
            Text(
                text = report,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

/** Deep interactive hardware test suite (Dead Pixel, Multi-Touch, Torch, Audio Tone, Vibrate, Sensors, Auto-Pass). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DevPulseInteractiveTestsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableStateOf("auto") }
    var showDeadPixel by remember { mutableStateOf(false) }
    var torchOn by remember { mutableStateOf(false) }
    val autoResults = remember { mutableStateListOf<Pair<String, String>>() }

    val tests = listOf(
        "auto" to "Auto Check",
        "touch" to "Multi-Touch",
        "display" to "Dead Pixel",
        "audio" to "Speaker Tone",
        "sensors" to "Live Sensors"
    )

    if (showDeadPixel) {
        val colors = listOf(Color.Red, Color.Green, Color.Blue, Color.White, Color.Black, Color(0xFF808080))
        var idx by remember { mutableIntStateOf(0) }
        Dialog(
            onDismissRequest = { showDeadPixel = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors[idx % colors.size])
                    .clickable {
                        if (idx >= colors.lastIndex) showDeadPixel = false else idx++
                    },
                contentAlignment = Alignment.BottomCenter
            ) {
                Text(
                    text = "Tap to cycle (${idx + 1}/${colors.size}) • Last tap closes",
                    color = if (colors[idx % colors.size] == Color.White) Color.Black else Color.White,
                    modifier = Modifier.padding(24.dp)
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
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tests.forEach { (id, label) ->
                FilterChip(selected = activeTab == id, onClick = { activeTab = id }, label = { Text(label) })
            }
        }

        when (activeTab) {
            "auto" -> {
                DevSectionCard(title = "One-Tap Automatic Hardware Diagnostics") {
                    Button(
                        onClick = {
                            autoResults.clear()
                            autoResults.addAll(runAutomaticDiagnostics(context))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Run Full Diagnostic Pass") }
                    autoResults.forEach { (name, result) -> DevMetricRow(name, result) }
                }
                DevSectionCard(title = "Quick Physical Actuators") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { triggerPattern(context, longArrayOf(0, 120, 80, 120)) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Double Pulse") }
                        OutlinedButton(
                            onClick = {
                                val next = !torchOn
                                val ok = toggleTorch(context, next)
                                if (ok) torchOn = next
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text(if (torchOn) "Torch OFF" else "Torch ON") }
                    }
                }
            }
            "display" -> {
                DevSectionCard(title = "Dead Pixel & Screen Uniformity") {
                    Text("Opens a full-screen color cycler (Red, Green, Blue, White, Black, Gray). Tap to advance.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { showDeadPixel = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Start Full-Screen Test")
                    }
                }
            }
            "touch" -> {
                MultiTouchCanvasCard()
            }
            "audio" -> {
                DevSectionCard(title = "Speaker Sine-Wave Generator") {
                    Text("Plays a clean 1-second sine tone to check speaker distortion.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(440, 1000, 2500).forEach { hz ->
                            Button(
                                onClick = {
                                    scope.launch { playSineTone(hz, 900) }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("${hz}Hz") }
                        }
                    }
                }
            }
            "sensors" -> {
                LiveSensorCheckCard()
            }
        }
    }
}

@Composable
private fun MultiTouchCanvasCard() {
    val pointers = remember { mutableStateMapOf<Long, Offset>() }
    DevSectionCard(title = "Multi-Touch Canvas (${pointers.size} active)") {
        Text("Place multiple fingers inside the box below.", style = MaterialTheme.typography.bodySmall)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(Color(0xFF0B192C), RoundedCornerShape(12.dp))
                .pointerInput(Unit) {
                    awaitEachGesture {
                        while (true) {
                            val event = awaitPointerEvent()
                            pointers.clear()
                            event.changes.filter { it.pressed }.forEach { change ->
                                pointers[change.id.value] = change.position
                            }
                            if (event.changes.none { it.pressed }) break
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val palette = listOf(Color(0xFF00E5FF), Color(0xFF00D2A0), Color(0xFFFFD166), Color(0xFFFF6B6B), Color(0xFFA78BFA))
                pointers.entries.forEachIndexed { idx, (_, pos) ->
                    val c = palette[idx % palette.size]
                    drawCircle(color = c.copy(alpha = 0.35f), radius = 58f, center = pos)
                    drawCircle(color = c, radius = 16f, center = pos)
                }
            }
        }
    }
}

@Composable
private fun LiveSensorCheckCard() {
    val context = LocalContext.current
    var accel by remember { mutableStateOf("Waiting…") }
    var light by remember { mutableStateOf("Unavailable") }
    var prox by remember { mutableStateOf("Unavailable") }

    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER ->
                        accel = String.format(Locale.US, "X=%.2f Y=%.2f Z=%.2f", event.values[0], event.values[1], event.values[2])
                    Sensor.TYPE_LIGHT ->
                        light = String.format(Locale.US, "%.1f lx", event.values[0])
                    Sensor.TYPE_PROXIMITY ->
                        prox = String.format(Locale.US, "%.1f cm", event.values[0])
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        runCatching {
            sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            sm?.getDefaultSensor(Sensor.TYPE_LIGHT)?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            sm?.getDefaultSensor(Sensor.TYPE_PROXIMITY)?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }
        onDispose { runCatching { sm?.unregisterListener(listener) } }
    }

    DevSectionCard(title = "Live Sensor Readouts") {
        DevMetricRow("Accelerometer", accel)
        DevMetricRow("Ambient Light", light)
        DevMetricRow("Proximity", prox)
    }
}

private fun runAutomaticDiagnostics(context: Context): List<Pair<String, String>> = buildList {
    val pm = context.packageManager
    val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    val sensorCount = runCatching { sm?.getSensorList(Sensor.TYPE_ALL)?.size ?: 0 }.getOrDefault(0)
    add("Sensors" to if (sensorCount > 0) "PASS ($sensorCount found)" else "FAIL")

    val camCount = runCatching {
        (context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager)?.cameraIdList?.size ?: 0
    }.getOrDefault(0)
    add("Cameras" to if (camCount > 0) "PASS ($camCount found)" else "WARN (0/restricted)")

    val hasVib = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator?.hasVibrator() == true
        } else {
            @Suppress("DEPRECATION")
            (context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)?.hasVibrator() == true
        }
    }.getOrDefault(false)
    add("Vibrator" to if (hasVib) "PASS" else "FAIL / Absent")

    val hasFlash = pm.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)
    add("Flashlight" to if (hasFlash) "PASS" else "Absent")

    val hasBiometric = pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
    add("Fingerprint HW" to if (hasBiometric) "PASS" else "Absent")

    val hasNfc = pm.hasSystemFeature(PackageManager.FEATURE_NFC)
    add("NFC" to if (hasNfc) "PASS" else "Absent")

    val batteryOk = runCatching {
        val bi = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        (bi?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1) == BatteryManager.BATTERY_HEALTH_GOOD
    }.getOrDefault(false)
    add("Battery Health" to if (batteryOk) "PASS (Good)" else "Check Battery Screen")

    val st = runCatching { StatFs(Environment.getDataDirectory().path).availableBytes }.getOrDefault(0L)
    add("Storage Free" to if (st > 1024L * 1024 * 512) "PASS (${formatBytes(st)})" else "LOW (${formatBytes(st)})")

    val power = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    val isPowerSave = power?.isPowerSaveMode == true
    add("Power Save Mode" to if (isPowerSave) "Active" else "Off")
}

private fun toggleTorch(context: Context, on: Boolean): Boolean = runCatching {
    val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return@runCatching false
    val id = cm.cameraIdList.firstOrNull { cid ->
        cm.getCameraCharacteristics(cid).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
    } ?: return@runCatching false
    cm.setTorchMode(id, on)
    true
}.getOrDefault(false)

private fun triggerPattern(context: Context, pattern: LongArray) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            v?.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }
    }
}

private suspend fun playSineTone(freqHz: Int, durationMs: Int) = withContext(Dispatchers.Default) {
    runCatching {
        val sampleRate = 44100
        val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
        val samples = ShortArray(numSamples) { i ->
            (sin(2.0 * PI * i * freqHz / sampleRate) * Short.MAX_VALUE * 0.45).toInt().toShort()
        }
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(samples.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(samples, 0, samples.size)
        track.play()
        delay(durationMs.toLong() + 100L)
        track.stop()
        track.release()
    }
}

private fun hasUsageStatsAccess(context: Context): Boolean = runCatching {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return@runCatching false
    @Suppress("DEPRECATION")
    val mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
    mode == AppOpsManager.MODE_ALLOWED
}.getOrDefault(false)

private fun freqToWifiChannel(freq: Int): Int = when {
    freq == 2484 -> 14
    freq in 2412..2472 -> (freq - 2407) / 5
    freq in 5170..5825 -> (freq - 5000) / 5
    freq in 5955..7115 -> (freq - 5950) / 5
    else -> -1
}

private fun getLocalIpv4(): String = runCatching {
    NetworkInterface.getNetworkInterfaces()?.toList()?.flatMap { it.inetAddresses?.toList().orEmpty() }
        ?.firstOrNull { !it.isLoopbackAddress && it is Inet4Address }?.hostAddress ?: "N/A"
}.getOrDefault("N/A")

private fun formatUptime(ms: Long): String {
    val totalSec = ms / 1000L
    val d = totalSec / 86400L
    val h = (totalSec % 86400L) / 3600L
    val m = (totalSec % 3600L) / 60L
    return if (d > 0) "${d}d ${h}h ${m}m" else "${h}h ${m}m"
}

private fun getSystemProp(key: String): String? = runCatching {
    val cls = Class.forName("android.os.SystemProperties")
    val method = cls.getMethod("get", String::class.java)
    (method.invoke(null, key) as? String)?.takeIf { it.isNotBlank() }
}.getOrNull()

private fun buildDiagnosticReport(context: Context, asJson: Boolean): String {
    val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.US).format(Date())
    val ram = runCatching {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(mi)
        "${formatBytes(mi.totalMem - mi.availMem)} / ${formatBytes(mi.totalMem)}"
    }.getOrDefault("N/A")
    val storage = runCatching {
        val st = StatFs(Environment.getDataDirectory().path)
        "${formatBytes(st.totalBytes - st.availableBytes)} / ${formatBytes(st.totalBytes)}"
    }.getOrDefault("N/A")
    val sensorCount = runCatching {
        (context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager)?.getSensorList(Sensor.TYPE_ALL)?.size ?: 0
    }.getOrDefault(0)
    val pairs = listOf(
        "timestamp" to ts,
        "manufacturer" to Build.MANUFACTURER,
        "model" to Build.MODEL,
        "android" to "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
        "security_patch" to Build.VERSION.SECURITY_PATCH,
        "hardware" to Build.HARDWARE,
        "abis" to Build.SUPPORTED_ABIS.joinToString(", "),
        "ram" to ram,
        "storage" to storage,
        "cpu_cores" to "${Runtime.getRuntime().availableProcessors()}",
        "sensors" to "$sensorCount",
        "uptime" to formatUptime(SystemClock.elapsedRealtime())
    )
    return if (asJson) {
        buildString {
            appendLine("{")
            pairs.forEachIndexed { i, (k, v) ->
                val comma = if (i < pairs.lastIndex) "," else ""
                appendLine("  \"$k\": \"${v.replace("\"", "\\\"")}\"$comma")
            }
            append("}")
        }
    } else {
        buildString {
            appendLine("Sark System Tools — Diagnostic Report")
            appendLine("=====================================")
            pairs.forEach { (k, v) -> appendLine("${k.replace('_', ' ').replaceFirstChar { it.uppercase() }}: $v") }
        }
    }
}
