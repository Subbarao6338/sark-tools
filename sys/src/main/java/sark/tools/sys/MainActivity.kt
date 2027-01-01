package sark.tools.sys

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Shortcut
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PermDeviceInformation
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SecurityUpdateGood
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import sark.tools.sys.companion.AppManagerInspectorScreen
import sark.tools.sys.companion.EssentialsToolsScreen
import sark.tools.sys.companion.GslManagerScreen
import sark.tools.sys.companion.InureManagerScreen
import sark.tools.sys.companion.ToolkitQuickTilesScreen
import sark.tools.sys.devpulse.DevPulseAppAnalyzerScreen
import sark.tools.sys.devpulse.DevPulseBatteryScreen
import sark.tools.sys.devpulse.DevPulseCameraScreen
import sark.tools.sys.devpulse.DevPulseCpuScreen
import sark.tools.sys.devpulse.DevPulseDashboardScreen
import sark.tools.sys.devpulse.DevPulseDataUsageScreen
import sark.tools.sys.devpulse.DevPulseDeviceScreen
import sark.tools.sys.devpulse.DevPulseDisplayScreen
import sark.tools.sys.devpulse.DevPulseExportScreen
import sark.tools.sys.devpulse.DevPulseFloatingMonitorScreen
import sark.tools.sys.devpulse.DevPulseHardwareTestsScreen
import sark.tools.sys.devpulse.DevPulseIntegrityScreen
import sark.tools.sys.devpulse.DevPulseInteractiveTestsScreen
import sark.tools.sys.devpulse.DevPulseMainScreen
import sark.tools.sys.devpulse.DevPulseMemoryScreen
import sark.tools.sys.devpulse.DevPulseNetworkScreen
import sark.tools.sys.devpulse.DevPulsePermissionsScreen
import sark.tools.sys.devpulse.DevPulseRootCheckerScreen
import sark.tools.sys.devpulse.DevPulseScreenTimeScreen
import sark.tools.sys.devpulse.DevPulseSensorsScreen
import sark.tools.sys.devpulse.DevPulseSystemScreen
import sark.tools.sys.devpulse.DevPulseThermalScreen
import sark.tools.sys.devpulse.DevPulseWifiAnalyzerScreen
import sark.tools.sys.systemtools.SystemToolsScreen
import sark.tools.sys.tiles.QuickTilesManagementScreen
import sark.tools.sys.ui.copyToClipboard
import sark.tools.sys.widgets.WidgetsManagementScreen

private data class SysToolItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val icon: ImageVector
)

private val ALL_SYS_TOOLS = listOf(
    // DevPulse Deep Overview & System Info
    SysToolItem("devpulse_dashboard", "Executive Dashboard", "Live battery, RAM, storage, uptime & quick jump", "DevPulse Overview", Icons.Filled.Dashboard),
    SysToolItem("devpulse_main", "DevPulse Suite Hub", "Unified hardware & telemetry launcher", "DevPulse Overview", Icons.Filled.MonitorHeart),
    SysToolItem("devpulse_device", "Device Profile", "Model, SoC, board, ABIs, bootloader & fingerprint", "DevPulse Overview", Icons.Filled.PhoneAndroid),
    SysToolItem("devpulse_system", "OS & Kernel Inspector", "Android version, security patch, kernel, heap & Treble", "DevPulse Overview", Icons.Filled.Info),
    SysToolItem("devpulse_export", "Export Diagnostic Report", "Generate & share TXT or JSON hardware report", "DevPulse Overview", Icons.Filled.Share),

    // Live Hardware & Telemetry
    SysToolItem("devpulse_battery", "Battery Health & Telemetry", "Health %, wear, cycle count, capacity, voltage & temp", "Hardware & Telemetry", Icons.Filled.BatteryChargingFull),
    SysToolItem("devpulse_cpu", "CPU Monitor", "Cores, frequencies & live load", "Hardware & Telemetry", Icons.Filled.Speed),
    SysToolItem("devpulse_memory", "Memory & Storage", "RAM & internal storage breakdown", "Hardware & Telemetry", Icons.Filled.Memory),
    SysToolItem("devpulse_display", "Display Specs", "Resolution, DPI, refresh rate & HDR", "Hardware & Telemetry", Icons.Filled.PhoneAndroid),
    SysToolItem("devpulse_thermal", "Thermal Monitor", "Thermal zones & throttling status", "Hardware & Telemetry", Icons.Filled.Thermostat),
    SysToolItem("devpulse_sensors", "Sensors Diagnostic", "Live hardware sensor inventory", "Hardware & Telemetry", Icons.Filled.Sensors),
    SysToolItem("devpulse_camera", "Camera Specs", "Camera2 sensors, focal lengths & hardware level", "Hardware & Telemetry", Icons.Filled.CameraAlt),
    SysToolItem("devpulse_floating_monitors", "Floating Monitors", "Overlay monitor configuration", "Hardware & Telemetry", Icons.Filled.Storage),

    // Network & Connectivity
    SysToolItem("devpulse_wifi", "Wi-Fi Analyzer", "RSSI signal, channel, link speed, 5/6 GHz & IP", "Network & Connectivity", Icons.Filled.Wifi),
    SysToolItem("devpulse_network", "Network Telemetry", "Active transport, interfaces & bandwidth", "Network & Connectivity", Icons.Filled.NetworkCheck),
    SysToolItem("devpulse_data_usage", "Data Usage Monitor", "Boot RX/TX counters for mobile & Wi-Fi", "Network & Connectivity", Icons.Filled.DataUsage),

    // Hardware Tests & Security
    SysToolItem("devpulse_auto_tests", "Auto Hardware Check", "One-tap diagnostic pass, vibration pulse & torch check", "Tests & Security", Icons.Filled.Build),
    SysToolItem("devpulse_dead_pixel", "Dead Pixel Test", "Full-screen color uniformity & pixel defect cycler", "Tests & Security", Icons.Filled.PhoneAndroid),
    SysToolItem("devpulse_multitouch", "Multi-Touch Test", "Interactive digitizer & simultaneous touch tracker", "Tests & Security", Icons.Filled.Tune),
    SysToolItem("devpulse_speaker_test", "Speaker Tone Test", "Sine-wave generator (440 / 1000 / 2500 Hz)", "Tests & Security", Icons.Filled.MonitorHeart),
    SysToolItem("devpulse_sensor_check", "Live Sensor Check", "Real-time accelerometer & gyroscope stream check", "Tests & Security", Icons.Filled.Sensors),
    SysToolItem("devpulse_biometric_test", "Biometric Test", "Fingerprint, face & iris hardware readiness check", "Tests & Security", Icons.Filled.Security),
    SysToolItem("devpulse_charging_test", "Charging & Power Test", "Live mA current, mV voltage, wattage & source", "Tests & Security", Icons.Filled.BatteryChargingFull),
    SysToolItem("devpulse_compass", "Digital Compass", "Live magnetic azimuth dial & cardinal direction", "Tests & Security", Icons.Filled.Tune),
    SysToolItem("devpulse_connectivity", "Connectivity Caps", "Wi-Fi Direct, BLE, NFC, USB OTG & UWB summary", "Tests & Security", Icons.Filled.Wifi),
    SysToolItem("devpulse_earpiece_test", "Earpiece Speaker Test", "600 Hz voice-call routing chime test", "Tests & Security", Icons.Filled.MonitorHeart),
    SysToolItem("devpulse_flashlight_test", "Flashlight Test", "Camera2 torch toggle & hardware ID status", "Tests & Security", Icons.Filled.Build),
    SysToolItem("devpulse_gps_test", "GPS / GNSS Test", "Hardware feature & location provider status", "Tests & Security", Icons.Filled.Sensors),
    SysToolItem("devpulse_light_sensor", "Ambient Light Test", "Live lux meter & environment classification", "Tests & Security", Icons.Filled.Sensors),
    SysToolItem("devpulse_proximity_test", "Proximity Sensor Test", "Live NEAR / FAR distance & max range readout", "Tests & Security", Icons.Filled.Sensors),
    SysToolItem("devpulse_accel_test", "Accelerometer Test", "3-axis m/s² values, G-force & pitch estimate", "Tests & Security", Icons.Filled.Speed),
    SysToolItem("devpulse_volume_test", "Volume Button Test", "Physical Volume Up / Down key event counter", "Tests & Security", Icons.Filled.Tune),
    SysToolItem("devpulse_speed_test", "Network Speed Test", "HTTP latency & connectivity reachability check", "Network & Connectivity", Icons.Filled.Speed),
    SysToolItem("devpulse_permissions", "Permissions Auditor", "Audit runtime, special & zero-internet policy status", "Tests & Security", Icons.Filled.Security),
    SysToolItem("devpulse_root", "Root Checker", "SU binary & build tags inspection", "Tests & Security", Icons.Filled.Security),
    SysToolItem("devpulse_integrity", "Play Integrity", "Local device integrity checks", "Tests & Security", Icons.Filled.VerifiedUser),

    // Quick Tiles & Widgets
    SysToolItem("quick_tiles_manager", "Quick Settings Tiles", "Add Flashlight, Battery, CPU, RAM & Wi-Fi tiles", "Quick Tiles & Widgets", Icons.Filled.DashboardCustomize),
    SysToolItem("widgets_manager", "Home Screen Widgets", "Pin Battery, Dashboard, Storage & Launch widgets", "Quick Tiles & Widgets", Icons.Filled.Widgets),

    // App & Package Inspectors
    SysToolItem("appmanager_inspector", "App Manager", "Deep APK manifest, permissions & signing cert inspector", "App Inspectors", Icons.Filled.SecurityUpdateGood),
    SysToolItem("inure_manager", "Inure Manager", "Components, services & package explorer", "App Inspectors", Icons.Filled.PermDeviceInformation),
    SysToolItem("devpulse_app_analyzer", "App Analyzer", "Installed package permissions & SDK summary", "App Inspectors", Icons.Filled.Apps),
    SysToolItem("devpulse_screen_time", "Screen Time Stats", "UsageStats app activity breakdown", "App Inspectors", Icons.Filled.Timer),

    // Device Tools (moved from Sark Tools)
    SysToolItem("bluetooth_finder", "Bluetooth Finder", "BLE proximity & adapter status inspector", "Device Tools", Icons.Filled.PhoneAndroid),
    SysToolItem("nfc_toolkit", "NFC Toolkit", "NFC hardware & Secure NFC diagnostics", "Device Tools", Icons.Filled.Tune),
    SysToolItem("screen_grid", "Screen Test Grid", "Full-screen alignment grid & uniformity pattern", "Device Tools", Icons.Filled.PhoneAndroid),
    SysToolItem("vibration_patterns", "Vibration Patterns", "Tap, double-tap, heartbeat, pulse, wave & SOS haptics", "Device Tools", Icons.Filled.Build),
    SysToolItem("screen_dimmer", "Screen Dimmer", "Window brightness slider & warm night filter preview", "Device Tools", Icons.Filled.Tune),
    SysToolItem("system_uptime", "System Uptime", "Boot time, CPU awake & deep sleep cycles", "Device Tools", Icons.Filled.Timer),

    // System Status & Utilities
    SysToolItem("status", "System Status", "Heap allocation & processor health", "System Utilities", Icons.Filled.MonitorHeart),
    SysToolItem("telemetry", "Live Telemetry", "Offline-first operational diagnostics", "System Utilities", Icons.Filled.Speed),
    SysToolItem("lineage", "Data Lineage", "Local input/output data pipeline map", "System Utilities", Icons.Filled.Storage),
    SysToolItem("essentials_tools", "Essentials Tools", "System utility actions & quick intents", "System Utilities", Icons.Filled.Tune),
    SysToolItem("gsl_manager", "GSL Shortcuts", "Shortcut launcher & action manager", "System Utilities", Icons.AutoMirrored.Filled.Shortcut),
)

class MainActivity : ComponentActivity() {
    private var pendingToolId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingToolId = intent?.getStringExtra("open_tool_id")
        setContent {
            val prefs = remember { getSharedPreferences("sys_tools_prefs", Context.MODE_PRIVATE) }
            var themeMode by remember {
                mutableStateOf(
                    runCatching {
                        sark.tools.sys.ui.SysThemeMode.valueOf(
                            prefs.getString("theme_mode", "System") ?: "System"
                        )
                    }.getOrDefault(sark.tools.sys.ui.SysThemeMode.System)
                )
            }
            var palette by remember {
                mutableStateOf(
                    runCatching {
                        sark.tools.sys.ui.SysPalette.valueOf(
                            prefs.getString("theme_palette", "Dynamic") ?: "Dynamic"
                        )
                    }.getOrDefault(sark.tools.sys.ui.SysPalette.Dynamic)
                )
            }
            sark.tools.sys.ui.SysExpressiveTheme(themeMode = themeMode, palette = palette) {
                SystemToolsRoot(
                    launchToolId = pendingToolId,
                    onConsumeLaunchTool = { pendingToolId = null },
                    themeMode = themeMode,
                    palette = palette,
                    onThemeModeChange = { next ->
                        themeMode = next
                        prefs.edit().putString("theme_mode", next.name).apply()
                    },
                    onPaletteChange = { next ->
                        palette = next
                        prefs.edit().putString("theme_palette", next.name).apply()
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingToolId = intent.getStringExtra("open_tool_id")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SystemToolsRoot(
    launchToolId: String? = null,
    onConsumeLaunchTool: () -> Unit = {},
    themeMode: sark.tools.sys.ui.SysThemeMode = sark.tools.sys.ui.SysThemeMode.System,
    palette: sark.tools.sys.ui.SysPalette = sark.tools.sys.ui.SysPalette.Dynamic,
    onThemeModeChange: (sark.tools.sys.ui.SysThemeMode) -> Unit = {},
    onPaletteChange: (sark.tools.sys.ui.SysPalette) -> Unit = {},
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("sys_tools_prefs", Context.MODE_PRIVATE) }
    var selectedTab by remember { mutableIntStateOf(1) }
    var activeToolId by remember { mutableStateOf<String?>(null) }
    var favoriteIds by remember {
        mutableStateOf(
            prefs.getStringSet(
                "favorites",
                setOf("devpulse_dashboard", "devpulse_auto_tests", "quick_tiles_manager", "widgets_manager", "appmanager_inspector")
            )?.toSet() ?: emptySet()
        )
    }

    LaunchedEffect(launchToolId) {
        if (!launchToolId.isNullOrBlank()) {
            activeToolId = launchToolId
            onConsumeLaunchTool()
        }
    }

    fun toggleFavorite(id: String) {
        val updated = if (id in favoriteIds) favoriteIds - id else favoriteIds + id
        favoriteIds = updated
        prefs.edit().putStringSet("favorites", updated).apply()
    }

    val activeTool = remember(activeToolId) { ALL_SYS_TOOLS.firstOrNull { it.id == activeToolId } }

    BackHandler(enabled = activeTool != null) {
        activeToolId = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = activeTool?.title ?: stringResource(R.string.app_name),
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    if (activeTool != null) {
                        IconButton(onClick = { activeToolId = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    if (activeTool != null) {
                        val isFav = activeTool.id in favoriteIds
                        IconButton(onClick = { toggleFavorite(activeTool.id) }) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Star else Icons.Filled.StarBorder,
                                contentDescription = "Toggle Favorite"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (activeTool == null) {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Filled.Favorite, contentDescription = stringResource(R.string.tab_favorites)) },
                        label = { Text(stringResource(R.string.tab_favorites)) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Filled.Build, contentDescription = stringResource(R.string.tab_tools)) },
                        label = { Text(stringResource(R.string.tab_tools)) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.tab_settings)) },
                        label = { Text(stringResource(R.string.tab_settings)) }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (activeTool != null) {
                RenderSystemTool(
                    toolId = activeTool.id,
                    onOpenTool = { nextId -> activeToolId = nextId }
                )
            } else {
                when (selectedTab) {
                    0 -> FavoritesTab(
                        tools = ALL_SYS_TOOLS.filter { it.id in favoriteIds },
                        onOpenTool = { activeToolId = it },
                        onToggleFavorite = ::toggleFavorite
                    )
                    1 -> ToolsTab(
                        tools = ALL_SYS_TOOLS,
                        favoriteIds = favoriteIds,
                        onOpenTool = { activeToolId = it },
                        onToggleFavorite = ::toggleFavorite
                    )
                    else -> SettingsTab(
                        themeMode = themeMode,
                        palette = palette,
                        onThemeModeChange = onThemeModeChange,
                        onPaletteChange = onPaletteChange,
                    )
                }
            }
        }
    }
}

@Composable
private fun RenderSystemTool(
    toolId: String,
    onOpenTool: (String) -> Unit
) {
    when (toolId) {
        "devpulse_dashboard" -> DevPulseDashboardScreen(onOpenTool = onOpenTool)
        "devpulse_main" -> DevPulseMainScreen(onOpenTool = onOpenTool)
        "devpulse_device" -> DevPulseDeviceScreen()
        "devpulse_system" -> DevPulseSystemScreen()
        "devpulse_wifi" -> DevPulseWifiAnalyzerScreen()
        "devpulse_data_usage" -> DevPulseDataUsageScreen()
        "devpulse_permissions" -> DevPulsePermissionsScreen()
        "devpulse_export" -> DevPulseExportScreen()
        "devpulse_auto_tests", "devpulse_interactive_tests", "devpulse_tests" -> DevPulseInteractiveTestsScreen("auto")
        "devpulse_dead_pixel" -> DevPulseInteractiveTestsScreen("display")
        "devpulse_multitouch" -> DevPulseInteractiveTestsScreen("touch")
        "devpulse_speaker_test" -> DevPulseInteractiveTestsScreen("audio")
        "devpulse_sensor_check" -> DevPulseInteractiveTestsScreen("sensors")
        "devpulse_biometric_test" -> sark.tools.sys.devpulse.DevPulseBiometricTestScreen()
        "devpulse_charging_test" -> sark.tools.sys.devpulse.DevPulseChargingTestScreen()
        "devpulse_compass" -> sark.tools.sys.devpulse.DevPulseCompassScreen()
        "devpulse_connectivity" -> sark.tools.sys.devpulse.DevPulseConnectivityScreen()
        "devpulse_earpiece_test" -> sark.tools.sys.devpulse.DevPulseEarSpeakerTestScreen()
        "devpulse_flashlight_test" -> sark.tools.sys.devpulse.DevPulseFlashlightTestScreen()
        "devpulse_gps_test" -> sark.tools.sys.devpulse.DevPulseGpsTestScreen()
        "devpulse_light_sensor" -> sark.tools.sys.devpulse.DevPulseLightSensorTestScreen()
        "devpulse_proximity_test" -> sark.tools.sys.devpulse.DevPulseProximityTestScreen()
        "devpulse_accel_test" -> sark.tools.sys.devpulse.DevPulseAccelerometerTestScreen()
        "devpulse_volume_test" -> sark.tools.sys.devpulse.DevPulseVolumeButtonTestScreen()
        "devpulse_speed_test" -> sark.tools.sys.devpulse.DevPulseSpeedTestScreen()
        "devpulse_battery" -> DevPulseBatteryScreen()
        "devpulse_cpu" -> DevPulseCpuScreen()
        "devpulse_memory" -> DevPulseMemoryScreen()
        "devpulse_display" -> DevPulseDisplayScreen()
        "devpulse_network" -> DevPulseNetworkScreen()
        "devpulse_thermal" -> DevPulseThermalScreen()
        "devpulse_sensors" -> DevPulseSensorsScreen()
        "devpulse_camera" -> DevPulseCameraScreen()
        "devpulse_root" -> DevPulseRootCheckerScreen()
        "devpulse_integrity" -> DevPulseIntegrityScreen()
        "devpulse_app_analyzer" -> DevPulseAppAnalyzerScreen()
        "devpulse_screen_time" -> DevPulseScreenTimeScreen()
        "devpulse_floating_monitors" -> DevPulseFloatingMonitorScreen()
        "quick_tiles_manager", "toolkit_quick_tiles" -> QuickTilesManagementScreen()
        "widgets_manager" -> WidgetsManagementScreen()
        "appmanager_inspector" -> AppManagerInspectorScreen()
        "inure_manager" -> InureManagerScreen()
        "bluetooth_finder" -> sark.tools.sys.device.SysBluetoothFinderScreen()
        "nfc_toolkit" -> sark.tools.sys.device.SysNfcToolkitScreen()
        "screen_grid" -> sark.tools.sys.device.SysScreenGridScreen()
        "vibration_patterns" -> sark.tools.sys.device.SysVibrationPatternsScreen()
        "screen_dimmer" -> sark.tools.sys.device.SysScreenDimmerScreen()
        "system_uptime" -> sark.tools.sys.device.SysSystemUptimeScreen()
        "essentials_tools" -> EssentialsToolsScreen()
        "gsl_manager" -> GslManagerScreen()
        "status" -> SystemToolsScreen("status")
        "telemetry" -> SystemToolsScreen("telemetry")
        "lineage" -> SystemToolsScreen("lineage")
        else -> DevPulseDashboardScreen(onOpenTool = onOpenTool)
    }
}

@Composable
private fun FavoritesTab(
    tools: List<SysToolItem>,
    onOpenTool: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (tools.isEmpty()) {
            Card(shape = RoundedCornerShape(14.dp)) {
                Text(
                    text = "No favorite system tools yet. Tap the star icon on any tool in the Tools tab to pin it here.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            tools.forEach { tool ->
                SysToolCard(
                    tool = tool,
                    isFavorite = true,
                    onClick = { onOpenTool(tool.id) },
                    onToggleFavorite = { onToggleFavorite(tool.id) }
                )
            }
        }
    }
}

@Composable
private fun ToolsTab(
    tools: List<SysToolItem>,
    favoriteIds: Set<String>,
    onOpenTool: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(tools, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) tools
        else tools.filter {
            it.title.lowercase().contains(q) ||
                it.subtitle.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }
    }
    val grouped = remember(filtered) { filtered.groupBy { it.category } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search ${tools.size} system tools…") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )
        grouped.forEach { (category, items) ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "$category (${items.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                items.forEach { tool ->
                    SysToolCard(
                        tool = tool,
                        isFavorite = tool.id in favoriteIds,
                        onClick = { onOpenTool(tool.id) },
                        onToggleFavorite = { onToggleFavorite(tool.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SysToolCard(
    tool: SysToolItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = tool.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(tool.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    tool.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsTab(
    themeMode: sark.tools.sys.ui.SysThemeMode,
    palette: sark.tools.sys.ui.SysPalette,
    onThemeModeChange: (sark.tools.sys.ui.SysThemeMode) -> Unit,
    onPaletteChange: (sark.tools.sys.ui.SysPalette) -> Unit,
) {
    val context = LocalContext.current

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
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Appearance • Material 3 Expressive",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text("Theme Mode", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sark.tools.sys.ui.SysThemeMode.entries.forEach { mode ->
                        androidx.compose.material3.FilterChip(
                            selected = themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            label = { Text(mode.label) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Text("Expressive Palette", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    sark.tools.sys.ui.SysPalette.entries.forEach { p ->
                        androidx.compose.material3.FilterChip(
                            selected = palette == p,
                            onClick = { onPaletteChange(p) },
                            label = { Text(p.label) },
                        )
                    }
                }
            }
        }
        val adbPerms = listOf(
            "DUMP" to "android.permission.DUMP",
            "BATTERY_STATS" to "android.permission.BATTERY_STATS",
            "WRITE_SECURE_SETTINGS" to "android.permission.WRITE_SECURE_SETTINGS",
            "READ_LOGS" to "android.permission.READ_LOGS",
        )
        val pkg = context.packageName
        val grantAllCmd = buildString {
            adbPerms.forEach { (_, perm) -> appendLine("adb shell pm grant $pkg $perm") }
            append("adb shell appops set $pkg GET_USAGE_STATS allow")
        }
        val revokeAllCmd = buildString {
            adbPerms.forEach { (_, perm) -> appendLine("adb shell pm revoke $pkg $perm") }
            append("adb shell appops set $pkg GET_USAGE_STATS default")
        }
        val usageGranted = remember {
            runCatching {
                val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
                @Suppress("DEPRECATION")
                val mode = appOps.unsafeCheckOpNoThrow(
                    android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
                    android.os.Process.myUid(),
                    pkg
                )
                mode == android.app.AppOpsManager.MODE_ALLOWED
            }.getOrDefault(false)
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.adb_guide_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.adb_guide_body),
                    style = MaterialTheme.typography.bodyMedium
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                adbPerms.forEach { (label, perm) ->
                    val granted = context.checkSelfPermission(perm) == android.content.pm.PackageManager.PERMISSION_GRANTED
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = if (granted) "Granted" else "Not granted",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("PACKAGE_USAGE_STATS", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = if (usageGranted) "Granted" else "Not granted",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (usageGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text("Grant all ADB permissions:", style = MaterialTheme.typography.labelLarge)
                Text(grantAllCmd, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { copyToClipboard(context, "ADB Grant All", grantAllCmd) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy Grant")
                    }
                    OutlinedButton(
                        onClick = { copyToClipboard(context, "ADB Revoke All", revokeAllCmd) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy Revoke")
                    }
                }
            }
        }
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Privacy & Security Policy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("• Uses one-time ADB permissions instead of Accessibility Service or Shizuku", style = MaterialTheme.typography.bodyMedium)
                Text("• No Accessibility Service, Shizuku, or root required", style = MaterialTheme.typography.bodyMedium)
                Text("• Separate APK from Sark Tools (sark.tools.sys)", style = MaterialTheme.typography.bodyMedium)
                Text("• ${ALL_SYS_TOOLS.size} integrated system & diagnostic tools", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
