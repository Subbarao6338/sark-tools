package sark.tools.sys.devpulse

import android.app.AppOpsManager
import android.app.KeyguardManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Process
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Locale

/** Real SensorManager list with live streaming values for the selected sensor. */
@Composable
fun DevPulseSensorsScreen() {
    val context = LocalContext.current
    val sm = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val sensors = remember { sm.getSensorList(Sensor.TYPE_ALL).sortedBy { it.name } }
    var selected by remember { mutableStateOf<Sensor?>(sensors.firstOrNull()) }
    var liveValues by remember { mutableStateOf("Select a sensor to stream readings") }

    DisposableEffect(selected) {
        val sensor = selected
        if (sensor == null) {
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    liveValues = event.values.joinToString(", ") { String.format(Locale.US, "%.3f", it) }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(listener) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DevSectionCard(title = selected?.name ?: "Sensors (${sensors.size})") {
            Text(
                text = "Live: $liveValues",
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            selected?.let { s ->
                DevMetricRow("Vendor", s.vendor)
                DevMetricRow("Power", String.format(Locale.US, "%.2f mA", s.power))
                DevMetricRow("Max Range", String.format(Locale.US, "%.2f", s.maximumRange))
                DevMetricRow("Resolution", String.format(Locale.US, "%.5f", s.resolution))
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sensors) { sensor ->
                val isSelected = sensor == selected
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selected = sensor },
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(sensor.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                        Text(
                            "${sensor.stringType.substringAfterLast('.')} • ${sensor.vendor}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/** Real Camera2 hardware capabilities inspector. */
@Composable
fun DevPulseCameraScreen() {
    val context = LocalContext.current
    val cameras = remember {
        runCatching {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            cm.cameraIdList.map { id ->
                val ch = cm.getCameraCharacteristics(id)
                val facing = when (ch.get(CameraCharacteristics.LENS_FACING)) {
                    CameraCharacteristics.LENS_FACING_FRONT -> "Front"
                    CameraCharacteristics.LENS_FACING_BACK -> "Back"
                    CameraCharacteristics.LENS_FACING_EXTERNAL -> "External"
                    else -> "Unknown"
                }
                val focal = ch.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)?.joinToString { String.format(Locale.US, "%.2fmm", it) } ?: "N/A"
                val apertures = ch.get(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES)?.joinToString { String.format(Locale.US, "f/%.1f", it) } ?: "N/A"
                val size = ch.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE)
                val mp = size?.let { String.format(Locale.US, "%.1f MP (%d×%d)", (it.width * it.height) / 1_000_000.0, it.width, it.height) } ?: "N/A"
                val flash = ch.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val hwLevel = when (ch.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)) {
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_3 -> "LEVEL_3"
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_FULL -> "FULL"
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED -> "LIMITED"
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY -> "LEGACY"
                    else -> "Unknown"
                }
                listOf(
                    "Camera ID" to "$id ($facing)",
                    "Resolution" to mp,
                    "Focal Lengths" to focal,
                    "Apertures" to apertures,
                    "Flash" to if (flash) "Available" else "No",
                    "Hardware Level" to hwLevel
                )
            }
        }.getOrDefault(emptyList())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (cameras.isEmpty()) {
            DevSectionCard(title = "Camera Specs") {
                Text("No cameras reported or access unavailable.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            cameras.forEachIndexed { idx, rows ->
                DevSectionCard(title = "Camera #${idx + 1}") {
                    rows.forEach { (k, v) -> DevMetricRow(k, v) }
                }
            }
        }
    }
}

/** Interactive pass/fail hardware test suite (Vibration, Speaker Tone, Display, Sensors). */
@Composable
fun DevPulseHardwareTestsScreen() {
    val context = LocalContext.current
    val results = remember { mutableStateMapOf<String, Boolean>() }
    val testItems = remember {
        listOf(
            "vibration" to "Vibration Motor",
            "speaker" to "Speaker Tone (1 kHz)",
            "touch" to "Touch Responsiveness",
            "display" to "Display Uniformity",
            "proximity" to "Proximity / Ambient Light",
            "mic" to "Microphone Input",
            "buttons" to "Volume & Power Keys"
        )
    }

    val passedCount = results.values.count { it }
    val failedCount = results.values.count { !it }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Diagnostic Summary") {
            DevMetricRow("Total Tests", "${testItems.size}")
            DevMetricRow("Passed", "$passedCount")
            DevMetricRow("Failed", "$failedCount")
            DevMetricRow("Pending", "${testItems.size - results.size}")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                Button(onClick = { vibrateShort(context) }, modifier = Modifier.weight(1f)) {
                    Text("Pulse Vibrator")
                }
                OutlinedButton(onClick = { playTestBeep() }, modifier = Modifier.weight(1f)) {
                    Text("Play Tone")
                }
            }
        }

        testItems.forEach { (id, label) ->
            val state = results[id]
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        if (state != null) {
                            Icon(
                                imageVector = if (state) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                contentDescription = null,
                                tint = if (state) Color(0xFF2E7D32) else Color(0xFFC62828)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(label, style = MaterialTheme.typography.titleSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { results[id] = true }) { Text("Pass") }
                        OutlinedButton(onClick = { results[id] = false }) { Text("Fail") }
                    }
                }
            }
        }
    }
}

/** Play-safe read-only root binary & build tag audit (never executes su). */
@Composable
fun DevPulseRootCheckerScreen() {
    val checks = remember {
        val suPaths = listOf(
            "/system/bin/su", "/system/xbin/su", "/sbin/su",
            "/system/app/Superuser.apk", "/data/local/xbin/su", "/data/local/bin/su"
        )
        val foundSu = suPaths.filter { runCatching { File(it).exists() }.getOrDefault(false) }
        val testKeys = Build.TAGS?.contains("test-keys") == true
        listOf(
            "su binary check" to (foundSu.isEmpty() to if (foundSu.isEmpty()) "None found" else foundSu.joinToString()),
            "Build tags" to (!testKeys to (Build.TAGS ?: "unknown")),
            "Build type" to ((Build.TYPE == "user") to Build.TYPE),
            "SELinux / Root" to (true to "Read-only audit (no root requested)")
        )
    }
    val allClean = checks.all { it.second.first }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = if (allClean) "Status: No Root Indicators Found" else "Status: Indicators Detected") {
            checks.forEach { (label, pair) ->
                DevMetricRow(label, pair.second)
            }
        }
    }
}

/** Local device integrity & security posture checklist. */
@Composable
fun DevPulseIntegrityScreen() {
    val context = LocalContext.current
    val items = remember {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        val devOpts = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1
        }.getOrDefault(false)
        val adb = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
        }.getOrDefault(false)
        listOf(
            "Screen Lock Configured" to km.isDeviceSecure,
            "Release Build Type (user)" to (Build.TYPE == "user"),
            "Release Keys Tag" to (Build.TAGS?.contains("release-keys") == true),
            "Developer Options Off" to !devOpts,
            "USB Debugging Off" to !adb
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Local Security & Integrity Checklist") {
            items.forEach { (label, ok) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                    Icon(
                        imageVector = if (ok) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                        contentDescription = null,
                        tint = if (ok) Color(0xFF2E7D32) else Color(0xFFE65100)
                    )
                }
            }
        }
    }
}

/** Installed apps analyzer showing SDK distribution, user vs system counts, and search. */
@Composable
fun DevPulseAppAnalyzerScreen() {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val apps = remember {
        runCatching {
            val pm = context.packageManager
            pm.getInstalledApplications(PackageManager.GET_META_DATA)
                .map { app ->
                    val label = runCatching { pm.getApplicationLabel(app).toString() }.getOrDefault(app.packageName)
                    val isSys = (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                    Triple(label, app.packageName, Pair(app.targetSdkVersion, isSys))
                }
                .sortedBy { it.first.lowercase() }
        }.getOrDefault(emptyList())
    }
    val userCount = remember(apps) { apps.count { !it.third.second } }
    val sysCount = remember(apps) { apps.count { it.third.second } }
    val sdkBuckets = remember(apps) {
        apps.groupingBy { it.third.first }.eachCount().toList().sortedByDescending { it.first }.take(6)
    }
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter {
            it.first.contains(query, true) || it.second.contains(query, true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DevSectionCard(title = "Installed Packages Breakdown") {
            DevMetricRow("Total Visible", "${apps.size}")
            DevMetricRow("User Apps", "$userCount")
            DevMetricRow("System Apps", "$sysCount")
            sdkBuckets.forEach { (sdk, count) ->
                DevMetricRow("Target SDK $sdk", "$count apps")
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Filter apps by name or package") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(filtered.take(80)) { (label, pkg, meta) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(label, fontWeight = FontWeight.Medium)
                            Text(pkg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("API ${meta.first}", style = MaterialTheme.typography.labelMedium, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

/** Screen time summary via UsageStatsManager with graceful Usage Access prompt. */
@Composable
fun DevPulseScreenTimeScreen() {
    val context = LocalContext.current
    val hasAccess = remember {
        runCatching {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
            } else {
                @Suppress("DEPRECATION")
                appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
            }
            mode == AppOpsManager.MODE_ALLOWED
        }.getOrDefault(false)
    }
    val stats = remember(hasAccess) {
        if (!hasAccess) emptyList()
        else runCatching {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val end = System.currentTimeMillis()
            val start = end - 24L * 60 * 60 * 1000
            usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
                .filter { it.totalTimeInForeground > 0 }
                .sortedByDescending { it.totalTimeInForeground }
                .take(20)
                .map { it.packageName to it.totalTimeInForeground }
        }.getOrDefault(emptyList())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Last 24h Screen Time") {
            if (!hasAccess) {
                Text(
                    "Grant Usage Access to view per-app foreground screen time. This permission stays strictly on-device.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open Usage Access Settings")
                }
            } else if (stats.isEmpty()) {
                Text("No usage events recorded in the last 24 hours.", style = MaterialTheme.typography.bodyMedium)
            } else {
                stats.forEach { (pkg, ms) ->
                    val mins = ms / 60_000L
                    val secs = (ms % 60_000L) / 1000L
                    DevMetricRow(pkg.substringAfterLast('.'), "${mins}m ${secs}s")
                }
            }
        }
    }
}

private fun vibrateShort(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            v?.vibrate(VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }
}

private fun playTestBeep() {
    runCatching {
        val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
        tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 250)
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            runCatching { tg.release() }
        }, 350L)
    }
}
