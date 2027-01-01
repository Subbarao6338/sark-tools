package sark.tools.sys

import android.content.Context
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
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PermDeviceInformation
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SecurityUpdateGood
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shortcut
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import sark.tools.sys.devpulse.DevPulseDisplayScreen
import sark.tools.sys.devpulse.DevPulseFloatingMonitorScreen
import sark.tools.sys.devpulse.DevPulseHardwareTestsScreen
import sark.tools.sys.devpulse.DevPulseIntegrityScreen
import sark.tools.sys.devpulse.DevPulseMainScreen
import sark.tools.sys.devpulse.DevPulseMemoryScreen
import sark.tools.sys.devpulse.DevPulseNetworkScreen
import sark.tools.sys.devpulse.DevPulseRootCheckerScreen
import sark.tools.sys.devpulse.DevPulseScreenTimeScreen
import sark.tools.sys.devpulse.DevPulseSensorsScreen
import sark.tools.sys.devpulse.DevPulseThermalScreen
import sark.tools.sys.systemtools.SystemToolsScreen
import sark.tools.sys.ui.copyToClipboard

private data class SysToolItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val icon: ImageVector
)

private val ALL_SYS_TOOLS = listOf(
    // Device Diagnostics (DevPulse)
    SysToolItem("devpulse_main", "DevPulse Suite", "Full hardware & system diagnostics hub", "Device Diagnostics", Icons.Filled.MonitorHeart),
    SysToolItem("devpulse_battery", "Battery Telemetry", "Health, voltage, temperature & charge state", "Device Diagnostics", Icons.Filled.BatteryChargingFull),
    SysToolItem("devpulse_cpu", "CPU Monitor", "Cores, frequencies & live load", "Device Diagnostics", Icons.Filled.Speed),
    SysToolItem("devpulse_memory", "Memory & Storage", "RAM & internal storage breakdown", "Device Diagnostics", Icons.Filled.Memory),
    SysToolItem("devpulse_display", "Display Specs", "Resolution, DPI, refresh rate & HDR", "Device Diagnostics", Icons.Filled.PhoneAndroid),
    SysToolItem("devpulse_network", "Network Telemetry", "Interfaces, IP & link capabilities", "Device Diagnostics", Icons.Filled.NetworkCheck),
    SysToolItem("devpulse_thermal", "Thermal Monitor", "Thermal zones & throttling status", "Device Diagnostics", Icons.Filled.Thermostat),
    SysToolItem("devpulse_sensors", "Sensors Diagnostic", "Live hardware sensor inventory", "Device Diagnostics", Icons.Filled.Sensors),
    SysToolItem("devpulse_camera", "Camera Specs", "Camera2 sensors, focal lengths & hardware level", "Device Diagnostics", Icons.Filled.CameraAlt),
    SysToolItem("devpulse_tests", "Hardware Tests", "Vibration, audio, flashlight & sensor checks", "Device Diagnostics", Icons.Filled.Build),
    SysToolItem("devpulse_root", "Root Checker", "SU binary & build tags inspection", "Device Diagnostics", Icons.Filled.Security),
    SysToolItem("devpulse_integrity", "Play Integrity", "Local device integrity checks", "Device Diagnostics", Icons.Filled.VerifiedUser),
    SysToolItem("devpulse_app_analyzer", "App Analyzer", "Installed package permissions & SDK summary", "Device Diagnostics", Icons.Filled.Apps),
    SysToolItem("devpulse_screen_time", "Screen Time Stats", "UsageStats app activity breakdown", "Device Diagnostics", Icons.Filled.Timer),
    SysToolItem("devpulse_floating_monitors", "Floating Monitors", "Overlay monitor configuration", "Device Diagnostics", Icons.Filled.Storage),

    // App & Package Inspectors
    SysToolItem("appmanager_inspector", "App Manager", "Deep APK manifest, permissions & signing cert inspector", "App Inspectors", Icons.Filled.SecurityUpdateGood),
    SysToolItem("inure_manager", "Inure Manager", "Components, services & package explorer", "App Inspectors", Icons.Filled.PermDeviceInformation),

    // System Status & Telemetry
    SysToolItem("status", "System Status", "Heap allocation & processor health", "System Status", Icons.Filled.MonitorHeart),
    SysToolItem("telemetry", "Live Telemetry", "Offline-first operational diagnostics", "System Status", Icons.Filled.Speed),
    SysToolItem("lineage", "Data Lineage", "Local input/output data pipeline map", "System Status", Icons.Filled.Storage),

    // Quick Utilities & Tiles
    SysToolItem("toolkit_quick_tiles", "Toolkit Tiles", "Quick Settings tiles & toggle shortcuts", "System Utilities", Icons.Filled.DashboardCustomize),
    SysToolItem("essentials_tools", "Essentials Tools", "System utility actions & quick intents", "System Utilities", Icons.Filled.Tune),
    SysToolItem("gsl_manager", "GSL Shortcuts", "Shortcut launcher & action manager", "System Utilities", Icons.Filled.Shortcut),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                SystemToolsRoot()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SystemToolsRoot() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("sys_tools_prefs", Context.MODE_PRIVATE) }
    var selectedTab by remember { mutableIntStateOf(1) }
    var activeToolId by remember { mutableStateOf<String?>(null) }
    var favoriteIds by remember {
        mutableStateOf(prefs.getStringSet("favorites", setOf("devpulse_main", "appmanager_inspector", "status"))?.toSet() ?: emptySet())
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
                    else -> SettingsTab()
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
        "devpulse_main" -> DevPulseMainScreen(onOpenTool = onOpenTool)
        "devpulse_battery" -> DevPulseBatteryScreen()
        "devpulse_cpu" -> DevPulseCpuScreen()
        "devpulse_memory" -> DevPulseMemoryScreen()
        "devpulse_display" -> DevPulseDisplayScreen()
        "devpulse_network" -> DevPulseNetworkScreen()
        "devpulse_thermal" -> DevPulseThermalScreen()
        "devpulse_sensors" -> DevPulseSensorsScreen()
        "devpulse_camera" -> DevPulseCameraScreen()
        "devpulse_tests" -> DevPulseHardwareTestsScreen()
        "devpulse_root" -> DevPulseRootCheckerScreen()
        "devpulse_integrity" -> DevPulseIntegrityScreen()
        "devpulse_app_analyzer" -> DevPulseAppAnalyzerScreen()
        "devpulse_screen_time" -> DevPulseScreenTimeScreen()
        "devpulse_floating_monitors" -> DevPulseFloatingMonitorScreen()
        "appmanager_inspector" -> AppManagerInspectorScreen()
        "inure_manager" -> InureManagerScreen()
        "toolkit_quick_tiles" -> ToolkitQuickTilesScreen()
        "essentials_tools" -> EssentialsToolsScreen()
        "gsl_manager" -> GslManagerScreen()
        "status" -> SystemToolsScreen("status")
        "telemetry" -> SystemToolsScreen("telemetry")
        "lineage" -> SystemToolsScreen("lineage")
        else -> SystemToolsScreen("status")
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
    val grouped = remember(tools) { tools.groupBy { it.category } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
private fun SettingsTab() {
    val context = LocalContext.current
    val grantCmd = "adb shell pm grant sark.tools.sys android.permission.DUMP"
    val revokeCmd = "adb shell pm revoke sark.tools.sys android.permission.DUMP"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(shape = RoundedCornerShape(14.dp)) {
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
                Text("Grant DUMP permission:", style = MaterialTheme.typography.labelLarge)
                Text(grantCmd, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = { copyToClipboard(context, "ADB Grant", grantCmd) }) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Grant Command")
                }
                Text("Revoke DUMP permission:", style = MaterialTheme.typography.labelLarge)
                Text(revokeCmd, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = { copyToClipboard(context, "ADB Revoke", revokeCmd) }) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Revoke Command")
                }
            }
        }
        Card(shape = RoundedCornerShape(14.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Privacy & Security Policy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("• Zero INTERNET permission (strictly offline)", style = MaterialTheme.typography.bodyMedium)
                Text("• No Accessibility Service, Shizuku, or root required", style = MaterialTheme.typography.bodyMedium)
                Text("• Separate APK from Sark Tools (sark.tools.sys)", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
