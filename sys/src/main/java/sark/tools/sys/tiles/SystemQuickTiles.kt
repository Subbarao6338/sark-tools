package sark.tools.sys.tiles

import android.app.PendingIntent
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import sark.tools.sys.MainActivity
import sark.tools.sys.R
import sark.tools.sys.devpulse.DevSectionCard

/** Base launcher Quick Settings tile that opens a specific Sark System Tools screen safely on API 29-36. */
abstract class SysToolLaunchTileService(private val toolId: String) : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = Tile.STATE_INACTIVE
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("open_tool_id", toolId)
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pi = PendingIntent.getActivity(
                    this,
                    toolId.hashCode(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                startActivityAndCollapse(pi)
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(intent)
            }
        }
    }
}

class FlashlightTileService : TileService() {
    private var isTorchOn = false

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = if (isTorchOn) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        runCatching {
            val cm = getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
            val id = cm.cameraIdList.firstOrNull { cid ->
                cm.getCameraCharacteristics(cid).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return
            isTorchOn = !isTorchOn
            cm.setTorchMode(id, isTorchOn)
            qsTile?.apply {
                state = if (isTorchOn) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
                updateTile()
            }
        }
    }
}

class BatteryTileService : SysToolLaunchTileService("devpulse_battery")
class CpuTileService : SysToolLaunchTileService("devpulse_cpu")
class MemoryTileService : SysToolLaunchTileService("devpulse_memory")
class WifiAnalyzerTileService : SysToolLaunchTileService("devpulse_wifi")
class SystemDashboardTileService : SysToolLaunchTileService("devpulse_dashboard")

private data class SysTileSpec(
    val cls: Class<*>,
    val label: String,
    val description: String,
    val iconRes: Int
)

private val SYS_TILES = listOf(
    SysTileSpec(FlashlightTileService::class.java, "Flashlight", "Instant Camera2 torch toggle", R.drawable.ic_tile_flashlight),
    SysTileSpec(BatteryTileService::class.java, "Battery", "Open Battery Telemetry", R.drawable.ic_tile_battery),
    SysTileSpec(CpuTileService::class.java, "CPU Monitor", "Open CPU frequencies & load", R.drawable.ic_tile_cpu),
    SysTileSpec(MemoryTileService::class.java, "RAM & Storage", "Open Memory & Storage specs", R.drawable.ic_tile_memory),
    SysTileSpec(WifiAnalyzerTileService::class.java, "Wi-Fi Analyzer", "Open Wi-Fi RSSI & channel info", R.drawable.ic_tile_wifi),
    SysTileSpec(SystemDashboardTileService::class.java, "Sys Dashboard", "Open DevPulse executive dashboard", R.drawable.ic_tile_dashboard)
)

@Composable
fun QuickTilesManagementScreen() {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Quick Settings Tiles (${SYS_TILES.size})") {
            Text(
                text = "Tap Add to pin a tile directly into your Android Quick Settings shade (Android 13+).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SYS_TILES.forEach { spec ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(spec.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(spec.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { requestAddTile(context, spec) }) {
                        Text("Add")
                    }
                }
            }
        }
    }
}

private fun requestAddTile(context: Context, spec: SysTileSpec) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        runCatching {
            val sbm = context.getSystemService(StatusBarManager::class.java)
            val component = ComponentName(context, spec.cls)
            sbm?.requestAddTileService(
                component,
                spec.label,
                Icon.createWithResource(context, spec.iconRes),
                context.mainExecutor
            ) { result ->
                val msg = when (result) {
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> "${spec.label} added to Quick Settings"
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> "${spec.label} is already added"
                    else -> "Dismissed or unavailable"
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }.onFailure {
            Toast.makeText(context, "Pull down Quick Settings → Edit to add ${spec.label}", Toast.LENGTH_LONG).show()
        }
    } else {
        Toast.makeText(context, "Pull down Quick Settings → Edit to add ${spec.label}", Toast.LENGTH_LONG).show()
    }
}
