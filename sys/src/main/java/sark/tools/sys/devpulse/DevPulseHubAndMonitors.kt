package sark.tools.sys.devpulse

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.os.SystemClock
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.io.File
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Locale
import kotlin.math.sqrt

/** Shared key-value metric row used across DevPulse diagnostic screens. */
@Composable
internal fun DevMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.weight(0.55f)
        )
    }
}

@Composable
internal fun DevSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            content()
        }
    }
}

private data class DevHubEntry(
    val toolId: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

/** DevPulse suite hub with live device snapshot and navigation to every DevPulse module. */
@Composable
fun DevPulseMainScreen(
    onOpenTool: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val memInfo = remember {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    }
    val batteryIntent = remember {
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }
    val batteryPct = remember(batteryIntent) {
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        if (level >= 0 && scale > 0) (level * 100) / scale else -1
    }
    val cores = remember { Runtime.getRuntime().availableProcessors() }
    val ramUsedPct = remember(memInfo) {
        if (memInfo.totalMem > 0) ((memInfo.totalMem - memInfo.availMem).toFloat() / memInfo.totalMem) else 0f
    }

    val entries = remember {
        listOf(
            DevHubEntry("devpulse_cpu", "CPU Monitor", "Cores, SoC, ABI & live frequencies", Icons.Filled.Memory),
            DevHubEntry("devpulse_memory", "Memory & Storage", "RAM breakdown, /proc/meminfo & StatFs", Icons.Filled.Storage),
            DevHubEntry("devpulse_battery", "Battery Telemetry", "Level, voltage, temp, health & current", Icons.Filled.BatteryChargingFull),
            DevHubEntry("devpulse_display", "Display Specs", "Resolution, DPI, refresh rate & HDR", Icons.Filled.PhoneAndroid),
            DevHubEntry("devpulse_network", "Network Telemetry", "Active transport, bandwidth & IP info", Icons.Filled.NetworkCheck),
            DevHubEntry("devpulse_thermal", "Thermal Monitor", "Thermal status & sysfs zones", Icons.Filled.Thermostat),
            DevHubEntry("devpulse_sensors", "Sensors Diagnostic", "All hardware sensors with live stream", Icons.Filled.Sensors),
            DevHubEntry("devpulse_camera", "Camera Specs", "Sensor size, apertures, focal length", Icons.Filled.CameraAlt),
            DevHubEntry("devpulse_tests", "Hardware Tests", "Interactive pass/fail diagnostics", Icons.Filled.Build),
            DevHubEntry("devpulse_root", "Root Checker", "Read-only su/tag environment audit", Icons.Filled.Security),
            DevHubEntry("devpulse_integrity", "Device Integrity", "Verified boot, lock & debug flags", Icons.Filled.VerifiedUser),
            DevHubEntry("devpulse_app_analyzer", "App Analyzer", "Installed SDK distribution & stats", Icons.Filled.Apps),
            DevHubEntry("devpulse_screen_time", "Screen Time Stats", "UsageStatsManager daily summary", Icons.Filled.Timer),
            DevHubEntry("devpulse_floating_monitors", "Live HUD Monitor", "In-app ticking CPU/RAM/Battery HUD", Icons.Filled.MonitorHeart)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "${Build.MANUFACTURER} ${Build.MODEL}") {
            DevMetricRow("Android", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            DevMetricRow("CPU Cores", "$cores (${Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"})")
            DevMetricRow("Battery", if (batteryPct >= 0) "$batteryPct%" else "Unavailable")
            DevMetricRow("RAM Usage", "${(ramUsedPct * 100).toInt()}% of ${formatBytes(memInfo.totalMem)}")
            LinearProgressIndicator(
                progress = { ramUsedPct.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            )
        }

        entries.forEach { entry ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenTool(entry.toolId) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = entry.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(entry.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null)
                }
            }
        }
    }
}

/** Real battery telemetry powered by BatteryManager & ACTION_BATTERY_CHANGED. */
@Composable
fun DevPulseBatteryScreen() {
    val context = LocalContext.current
    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000L)
            tick++
        }
    }

    val intent = remember(tick) {
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }
    val bm = remember { context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager }

    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
    val tempC = (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
    val voltageMv = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
    val tech = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "Unknown"
    val health = when (intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)) {
        BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
        BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
        BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
        BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
        BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
        BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Failure"
        else -> "Unknown"
    }
    val status = when (intent?.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)) {
        BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
        BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
        BatteryManager.BATTERY_STATUS_FULL -> "Full"
        BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
        else -> "Unknown"
    }
    val plugged = when (intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)) {
        BatteryManager.BATTERY_PLUGGED_AC -> "AC Adapter"
        BatteryManager.BATTERY_PLUGGED_USB -> "USB"
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
        else -> "Unplugged"
    }
    val currentUa = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
    val chargeCounterUah = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
    val currentMa = if (currentUa != Int.MIN_VALUE) currentUa / 1000.0 else null
    val powerW = if (currentMa != null && voltageMv > 0) (currentMa / 1000.0) * (voltageMv / 1000.0) else null

    val cycleCount = remember(tick) {
        val fromIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            intent?.getIntExtra(BatteryManager.EXTRA_CYCLE_COUNT, -1) ?: -1
        } else {
            -1
        }
        val fromSys = listOf(
            "/sys/class/power_supply/battery/cycle_count",
            "/sys/class/power_supply/bms/cycle_count",
        ).firstNotNullOfOrNull { readSysFile(it)?.toIntOrNull()?.takeIf { c -> c >= 0 } }
        when {
            fromIntent >= 0 -> fromIntent
            fromSys != null -> fromSys
            else -> -1
        }
    }

    val designCapMah = remember {
        readDesignCapacityMah(context)
    }

    val (fullCapMah, fullCapSource) = remember(tick, pct, chargeCounterUah) {
        val sysFull = readFullChargeCapacityMah()
        when {
            sysFull != null && sysFull > 500.0 -> sysFull to "Kernel sysfs"
            chargeCounterUah > 0 && pct >= 10 -> {
                val est = (chargeCounterUah / 1000.0) / (pct / 100.0)
                if (est in 500.0..15000.0) est to "Estimated from charge counter" else null to "Unavailable"
            }
            else -> null to "Unavailable"
        }
    }

    val healthPct: Double? = if (designCapMah != null && designCapMah > 0 && fullCapMah != null && fullCapMah > 0) {
        ((fullCapMah / designCapMah) * 100.0).coerceIn(1.0, 120.0)
    } else {
        null
    }
    val healthRating = when {
        healthPct == null -> health
        healthPct >= 90.0 -> "Excellent"
        healthPct >= 80.0 -> "Good"
        healthPct >= 70.0 -> "Fair (Noticeable Wear)"
        else -> "Degraded — Consider Replacement"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Dedicated Battery Health Card (separate from remaining charge %)
        DevSectionCard(
            title = if (healthPct != null) {
                String.format(Locale.US, "Battery Health: %.1f%% (%s)", healthPct.coerceAtMost(100.0), healthRating)
            } else {
                "Battery Health: $health"
            }
        ) {
            if (healthPct != null && fullCapMah != null && designCapMah != null) {
                LinearProgressIndicator(
                    progress = { (healthPct / 100.0).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                DevMetricRow("Health Capacity", String.format(Locale.US, "%.1f%%", healthPct.coerceAtMost(100.0)))
                DevMetricRow("Estimated Wear", String.format(Locale.US, "%.1f%%", (100.0 - healthPct).coerceAtLeast(0.0)))
                DevMetricRow("Full Charge Capacity", String.format(Locale.US, "%.0f mAh", fullCapMah))
                DevMetricRow("Design Capacity", String.format(Locale.US, "%.0f mAh", designCapMah))
                DevMetricRow("Capacity Source", fullCapSource)
            } else {
                if (designCapMah != null) {
                    DevMetricRow("Design Capacity", String.format(Locale.US, "%.0f mAh", designCapMah))
                }
                if (fullCapMah != null) {
                    DevMetricRow("Full Charge Capacity", String.format(Locale.US, "%.0f mAh", fullCapMah))
                }
                Text(
                    text = "Exact health % requires kernel capacity counters or charge counter readings (unavailable or restricted by this device/ROM). Plug in or keep charge above 10% for an estimate.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            DevMetricRow("Android Health Status", health)
            DevMetricRow("Cycle Count", if (cycleCount >= 0) "$cycleCount cycles" else "Not reported by device")
        }

        // Separate Charge Level Card
        DevSectionCard(title = "Remaining Charge: $pct% ($status)") {
            LinearProgressIndicator(
                progress = { (pct / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            DevMetricRow("Power Source", plugged)
            DevMetricRow("Temperature", String.format(Locale.US, "%.1f °C", tempC))
            DevMetricRow("Voltage", "$voltageMv mV")
            DevMetricRow("Technology", tech)
            if (currentMa != null) {
                DevMetricRow("Current", String.format(Locale.US, "%.0f mA", currentMa))
            }
            if (powerW != null) {
                DevMetricRow("Est. Power", String.format(Locale.US, "%.2f W", powerW))
            }
            if (chargeCounterUah > 0) {
                DevMetricRow("Charge Counter", "${chargeCounterUah / 1000} mAh")
            }
        }
    }
}

private fun readDesignCapacityMah(context: Context): Double? {
    val fromProfile = runCatching {
        val powerProfileClass = Class.forName("com.android.internal.os.PowerProfile")
        val instance = powerProfileClass.getConstructor(Context::class.java).newInstance(context)
        val cap = powerProfileClass.getMethod("getBatteryCapacity").invoke(instance) as? Double
        cap?.takeIf { it in 500.0..20000.0 }
    }.getOrNull()
    if (fromProfile != null) return fromProfile

    val paths = listOf(
        "/sys/class/power_supply/battery/charge_full_design",
        "/sys/class/power_supply/bms/charge_full_design",
        "/sys/class/power_supply/battery/batt_capacity_design",
    )
    for (p in paths) {
        val raw = readSysFile(p)?.toDoubleOrNull() ?: continue
        val mah = if (raw > 20000.0) raw / 1000.0 else raw
        if (mah in 500.0..20000.0) return mah
    }
    return null
}

private fun readFullChargeCapacityMah(): Double? {
    val paths = listOf(
        "/sys/class/power_supply/battery/charge_full",
        "/sys/class/power_supply/bms/charge_full",
        "/sys/class/power_supply/battery/fg_full_cap",
        "/sys/class/power_supply/battery/charge_full_real",
    )
    for (p in paths) {
        val raw = readSysFile(p)?.toDoubleOrNull() ?: continue
        val mah = if (raw > 20000.0) raw / 1000.0 else raw
        if (mah in 500.0..20000.0) return mah
    }
    return null
}

/** Real CPU topology and live per-core frequency monitor. */
@Composable
fun DevPulseCpuScreen() {
    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1500L)
            tick++
        }
    }

    val coreCount = remember { Runtime.getRuntime().availableProcessors() }
    val cpuInfoSummary = remember { readCpuInfoSummary() }
    val coreFreqs = remember(tick) {
        (0 until coreCount).map { idx ->
            val cur = readSysFile("/sys/devices/system/cpu/cpu$idx/cpufreq/scaling_cur_freq")?.toLongOrNull()
            val max = readSysFile("/sys/devices/system/cpu/cpu$idx/cpufreq/cpuinfo_max_freq")?.toLongOrNull()
            val min = readSysFile("/sys/devices/system/cpu/cpu$idx/cpufreq/cpuinfo_min_freq")?.toLongOrNull()
            Triple(cur, min, max)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Processor Summary") {
            DevMetricRow("Cores", "$coreCount")
            DevMetricRow("Hardware", Build.HARDWARE)
            DevMetricRow("Board", Build.BOARD)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                DevMetricRow("SoC Manufacturer", Build.SOC_MANUFACTURER)
                DevMetricRow("SoC Model", Build.SOC_MODEL)
            }
            DevMetricRow("ABIs", Build.SUPPORTED_ABIS.joinToString(", "))
            cpuInfoSummary.forEach { (k, v) -> DevMetricRow(k, v) }
        }

        DevSectionCard(title = "Live Core Frequencies") {
            coreFreqs.forEachIndexed { idx, (cur, min, max) ->
                val curMhz = cur?.let { "${it / 1000} MHz" } ?: "Restricted / Idle"
                val rangeStr = if (min != null && max != null) " (${min / 1000}–${max / 1000} MHz)" else ""
                DevMetricRow("Core $idx", "$curMhz$rangeStr")
                if (cur != null && max != null && max > 0) {
                    LinearProgressIndicator(
                        progress = { (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/** Real RAM & internal/external storage analyzer using ActivityManager & StatFs. */
@Composable
fun DevPulseMemoryScreen() {
    val context = LocalContext.current
    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000L)
            tick++
        }
    }

    val memInfo = remember(tick) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    }
    val procMem = remember(tick) { readProcMemInfo() }
    val storageStat = remember { StatFs(Environment.getDataDirectory().path) }
    val totalStorage = storageStat.totalBytes
    val availStorage = storageStat.availableBytes
    val usedStorage = (totalStorage - availStorage).coerceAtLeast(0L)
    val usedRam = (memInfo.totalMem - memInfo.availMem).coerceAtLeast(0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "RAM Usage") {
            DevMetricRow("Total RAM", formatBytes(memInfo.totalMem))
            DevMetricRow("Used RAM", formatBytes(usedRam))
            DevMetricRow("Available RAM", formatBytes(memInfo.availMem))
            DevMetricRow("Low Memory", if (memInfo.lowMemory) "Yes" else "No")
            DevMetricRow("Threshold", formatBytes(memInfo.threshold))
            LinearProgressIndicator(
                progress = { if (memInfo.totalMem > 0) usedRam.toFloat() / memInfo.totalMem else 0f },
                modifier = Modifier.fillMaxWidth()
            )
        }

        DevSectionCard(title = "Internal Storage (/data)") {
            DevMetricRow("Total", formatBytes(totalStorage))
            DevMetricRow("Used", formatBytes(usedStorage))
            DevMetricRow("Free", formatBytes(availStorage))
            LinearProgressIndicator(
                progress = { if (totalStorage > 0) usedStorage.toFloat() / totalStorage else 0f },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (procMem.isNotEmpty()) {
            DevSectionCard(title = "/proc/meminfo Snapshot") {
                procMem.forEach { (k, v) -> DevMetricRow(k, v) }
            }
        }
    }
}

/** Real display metrics, refresh rate modes, and HDR capabilities. */
@Composable
fun DevPulseDisplayScreen() {
    val context = LocalContext.current
    val wm = remember { context.getSystemService(Context.WINDOW_SERVICE) as WindowManager }
    val metrics = remember {
        DisplayMetrics().also {
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(it)
        }
    }
    @Suppress("DEPRECATION")
    val display = remember { wm.defaultDisplay }
    val diagInches = remember(metrics) {
        val w = metrics.widthPixels / metrics.xdpi.coerceAtLeast(1f)
        val h = metrics.heightPixels / metrics.ydpi.coerceAtLeast(1f)
        sqrt((w * w + h * h).toDouble())
    }
    val supportedRates = remember(display) {
        display.supportedModes.map { String.format(Locale.US, "%.0f Hz", it.refreshRate) }.distinct().joinToString(", ")
    }
    val hdrTypes = remember(display) {
        val caps = display.hdrCapabilities?.supportedHdrTypes ?: IntArray(0)
        if (caps.isEmpty()) "None reported"
        else caps.joinToString(", ") {
            when (it) {
                1 -> "Dolby Vision"
                2 -> "HDR10"
                3 -> "HLG"
                4 -> "HDR10+"
                else -> "Type $it"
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
        DevSectionCard(title = "Panel & Resolution") {
            DevMetricRow("Resolution", "${metrics.widthPixels} × ${metrics.heightPixels} px")
            DevMetricRow("Density", "${metrics.densityDpi} dpi (${String.format(Locale.US, "%.2fx", metrics.density)})")
            DevMetricRow("XDPI / YDPI", "${String.format(Locale.US, "%.1f", metrics.xdpi)} / ${String.format(Locale.US, "%.1f", metrics.ydpi)}")
            DevMetricRow("Est. Diagonal", String.format(Locale.US, "%.2f in", diagInches))
            DevMetricRow("Current Rate", String.format(Locale.US, "%.1f Hz", display.refreshRate))
            DevMetricRow("Supported Rates", supportedRates.ifBlank { "N/A" })
            DevMetricRow("HDR Support", hdrTypes)
            DevMetricRow("Wide Color", if (display.isWideColorGamut) "Yes" else "No")
        }
    }
}

/** Real network transport, link speed, and local interface IP telemetry. */
@Composable
fun DevPulseNetworkScreen() {
    val context = LocalContext.current
    var refreshKey by remember { mutableLongStateOf(0L) }
    val info = remember(refreshKey) { gatherNetworkInfo(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Active Connection") {
            info.summary.forEach { (k, v) -> DevMetricRow(k, v) }
            Spacer(modifier = Modifier.height(6.dp))
            Button(onClick = { refreshKey++ }, modifier = Modifier.fillMaxWidth()) {
                Text("Refresh Telemetry")
            }
        }
        DevSectionCard(title = "Local Network Interfaces") {
            if (info.interfaces.isEmpty()) {
                Text("No active IPv4/IPv6 interfaces found.", style = MaterialTheme.typography.bodyMedium)
            } else {
                info.interfaces.forEach { (iface, ip) -> DevMetricRow(iface, ip) }
            }
        }
    }
}

/** Real thermal status & readable thermal zones. */
@Composable
fun DevPulseThermalScreen() {
    val context = LocalContext.current
    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000L)
            tick++
        }
    }
    val pm = remember { context.getSystemService(Context.POWER_SERVICE) as PowerManager }
    val thermalStatus = remember(tick) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            when (pm.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> "None (Cool)"
                PowerManager.THERMAL_STATUS_LIGHT -> "Light"
                PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
                PowerManager.THERMAL_STATUS_SEVERE -> "Severe"
                PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
                PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
                PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown"
                else -> "Unknown"
            }
        } else {
            "API 29+ required"
        }
    }
    val batteryTemp = remember(tick) {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
    }
    val zones = remember(tick) { readThermalZones() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Thermal Overview") {
            DevMetricRow("Android Status", thermalStatus)
            DevMetricRow("Battery Temp", String.format(Locale.US, "%.1f °C", batteryTemp))
            DevMetricRow("Power Save Mode", if (pm.isPowerSaveMode) "Active" else "Off")
        }
        DevSectionCard(title = "Sysfs Thermal Zones") {
            if (zones.isEmpty()) {
                Text(
                    "Direct /sys/class/thermal access is restricted by SELinux on this device; battery temperature and PowerManager status are shown above.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                zones.forEach { (name, temp) -> DevMetricRow(name, temp) }
            }
        }
    }
}

/** Play-safe in-app ticking HUD monitor (no SYSTEM_ALERT_WINDOW needed). */
@Composable
fun DevPulseFloatingMonitorScreen() {
    val context = LocalContext.current
    var running by remember { mutableStateOf(true) }
    var ramPct by remember { mutableFloatStateOf(0f) }
    var batteryTemp by remember { mutableFloatStateOf(0f) }
    var batteryLevel by remember { mutableLongStateOf(0L) }
    var uptimeSec by remember { mutableLongStateOf(0L) }
    val ramHistory = remember { mutableStateListOf<Float>() }

    LaunchedEffect(running) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        while (running) {
            val mi = ActivityManager.MemoryInfo()
            am.getMemoryInfo(mi)
            val pct = if (mi.totalMem > 0) (mi.totalMem - mi.availMem).toFloat() / mi.totalMem else 0f
            ramPct = pct
            ramHistory.add(pct)
            if (ramHistory.size > 30) ramHistory.removeAt(0)

            val bi = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val lvl = bi?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0
            val scl = bi?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            batteryLevel = if (scl > 0) (lvl * 100L) / scl else 0L
            batteryTemp = (bi?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
            uptimeSec = SystemClock.elapsedRealtime() / 1000L
            delay(1000L)
        }
    }

    val lineColor = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Live Performance HUD") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Speed, contentDescription = null, tint = lineColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (running) "Sampling every 1s" else "Paused", style = MaterialTheme.typography.bodyMedium)
                }
                Switch(checked = running, onCheckedChange = { running = it })
            }
            DevMetricRow("RAM Utilization", String.format(Locale.US, "%.1f%%", ramPct * 100f))
            DevMetricRow("Battery", "$batteryLevel% (${String.format(Locale.US, "%.1f °C", batteryTemp)})")
            DevMetricRow("Uptime", "${uptimeSec / 3600}h ${(uptimeSec % 3600) / 60}m ${uptimeSec % 60}s")
            Spacer(modifier = Modifier.height(8.dp))
            Text("RAM History (last 30s)", style = MaterialTheme.typography.labelMedium)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .padding(top = 6.dp)
            ) {
                drawLine(Color.Gray.copy(alpha = 0.3f), Offset(0f, size.height), Offset(size.width, size.height), 1f)
                drawLine(Color.Gray.copy(alpha = 0.3f), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 1f)
                if (ramHistory.size >= 2) {
                    val path = Path()
                    ramHistory.forEachIndexed { i, value ->
                        val x = (i.toFloat() / 29f) * size.width
                        val y = size.height - (value.coerceIn(0f, 1f) * size.height)
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(path, color = lineColor, style = Stroke(width = 4f))
                }
            }
        }
    }
}

internal fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format(Locale.US, "%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format(Locale.US, "%.2f GB", gb)
}

private fun readSysFile(path: String): String? = runCatching {
    File(path).takeIf { it.exists() && it.canRead() }?.readText()?.trim()
}.getOrNull()

private fun readCpuInfoSummary(): List<Pair<String, String>> = runCatching {
    val lines = File("/proc/cpuinfo").readLines()
    val result = mutableListOf<Pair<String, String>>()
    val keys = listOf("Processor", "model name", "BogoMIPS", "CPU architecture")
    for (k in keys) {
        val hit = lines.firstOrNull { it.startsWith(k, ignoreCase = true) }
        val v = hit?.substringAfter(":")?.trim()
        if (!v.isNullOrBlank()) result.add(k to v)
    }
    result
}.getOrDefault(emptyList())

private fun readProcMemInfo(): List<Pair<String, String>> = runCatching {
    val interesting = setOf("MemTotal", "MemFree", "MemAvailable", "Buffers", "Cached", "SwapTotal", "SwapFree")
    File("/proc/meminfo").readLines().mapNotNull { line ->
        val parts = line.split(":", limit = 2)
        if (parts.size == 2 && parts[0].trim() in interesting) {
            parts[0].trim() to parts[1].trim()
        } else null
    }
}.getOrDefault(emptyList())

private fun readThermalZones(): List<Pair<String, String>> = runCatching {
    val base = File("/sys/class/thermal")
    if (!base.exists() || !base.canRead()) return@runCatching emptyList()
    base.listFiles { f -> f.name.startsWith("thermal_zone") }
        ?.sortedBy { it.name }
        ?.take(12)
        ?.mapNotNull { dir ->
            val type = File(dir, "type").takeIf { it.canRead() }?.readText()?.trim() ?: dir.name
            val raw = File(dir, "temp").takeIf { it.canRead() }?.readText()?.trim()?.toDoubleOrNull() ?: return@mapNotNull null
            val c = if (raw > 1000) raw / 1000.0 else raw
            type to String.format(Locale.US, "%.1f °C", c)
        } ?: emptyList()
}.getOrDefault(emptyList())

private data class NetworkSnapshot(
    val summary: List<Pair<String, String>>,
    val interfaces: List<Pair<String, String>>
)

private fun gatherNetworkInfo(context: Context): NetworkSnapshot {
    val summary = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return@runCatching listOf("Transport" to "Unavailable")
        val active = cm.activeNetwork
        val caps = active?.let { cm.getNetworkCapabilities(it) }
        val transport = when {
            caps == null -> "Offline / None"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> "Bluetooth"
            else -> "Other"
        }
        buildList {
            add("Transport" to transport)
            add("Validated" to (caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)?.toString() ?: "false"))
            add("Unmetered" to (caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)?.toString() ?: "false"))
            if (caps != null) {
                add("Est. Down" to "${caps.linkDownstreamBandwidthKbps / 1000} Mbps")
                add("Est. Up" to "${caps.linkUpstreamBandwidthKbps / 1000} Mbps")
            }
        }
    }.getOrElse { err ->
        listOf("Status" to "Unavailable (${err.javaClass.simpleName})")
    }
    val ifaces = runCatching {
        NetworkInterface.getNetworkInterfaces()?.toList()?.flatMap { ni ->
            ni.inetAddresses?.toList().orEmpty()
                .filter { !it.isLoopbackAddress && it is Inet4Address }
                .map { ni.name to (it.hostAddress ?: "") }
        }.orEmpty()
    }.getOrDefault(emptyList())
    return NetworkSnapshot(summary, ifaces)
}
