package sark.tools.sys.widgets

import android.app.ActivityManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import android.widget.RemoteViews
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
import sark.tools.sys.devpulse.formatBytes
import java.util.Locale

private fun buildOpenIntent(context: Context, toolId: String): PendingIntent {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        putExtra("open_tool_id", toolId)
    }
    return PendingIntent.getActivity(
        context,
        toolId.hashCode(),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

private fun updateCardWidget(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
    title: String,
    primary: String,
    secondary: String,
    toolId: String
) {
    val pi = buildOpenIntent(context, toolId)
    appWidgetIds.forEach { id ->
        val views = RemoteViews(context.packageName, R.layout.widget_sys_card).apply {
            setTextViewText(R.id.widget_title, title)
            setTextViewText(R.id.widget_primary, primary)
            setTextViewText(R.id.widget_secondary, secondary)
            setOnClickPendingIntent(R.id.widget_root, pi)
        }
        runCatching { appWidgetManager.updateAppWidget(id, views) }
    }
}

class BatteryWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val bi = runCatching { context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) }.getOrNull()
        val level = bi?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = bi?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val tempC = (bi?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10.0
        val status = bi?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val state = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            else -> "Discharging"
        }
        updateCardWidget(
            context, manager, ids,
            title = "BATTERY",
            primary = "$pct%",
            secondary = String.format(Locale.US, "%s • %.1f °C", state, tempC),
            toolId = "devpulse_battery"
        )
    }
}

class SystemDashboardWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val ramText = runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val mi = ActivityManager.MemoryInfo()
            am?.getMemoryInfo(mi)
            val pct = if (mi.totalMem > 0) (((mi.totalMem - mi.availMem) * 100) / mi.totalMem) else 0
            "RAM $pct%"
        }.getOrDefault("RAM --")
        val storageText = runCatching {
            val st = StatFs(Environment.getDataDirectory().path)
            "${formatBytes(st.availableBytes)} free"
        }.getOrDefault("Storage --")
        updateCardWidget(
            context, manager, ids,
            title = "DEVPULSE DASHBOARD",
            primary = ramText,
            secondary = "$storageText • Tap to inspect",
            toolId = "devpulse_dashboard"
        )
    }
}

class StorageWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val (primary, secondary) = runCatching {
            val st = StatFs(Environment.getDataDirectory().path)
            val used = (st.totalBytes - st.availableBytes).coerceAtLeast(0L)
            "${formatBytes(st.availableBytes)} free" to "${formatBytes(used)} / ${formatBytes(st.totalBytes)}"
        }.getOrDefault("--" to "Internal storage")
        updateCardWidget(
            context, manager, ids,
            title = "STORAGE",
            primary = primary,
            secondary = secondary,
            toolId = "devpulse_memory"
        )
    }
}

class QuickLaunchWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        updateCardWidget(
            context, manager, ids,
            title = "SARK SYSTEM TOOLS",
            primary = "Open Suite",
            secondary = "DevPulse • Apps • Quick Tiles",
            toolId = "devpulse_dashboard"
        )
    }
}

private data class SysWidgetSpec(
    val cls: Class<*>,
    val label: String,
    val description: String
)

private val SYS_WIDGETS = listOf(
    SysWidgetSpec(BatteryWidgetProvider::class.java, "Battery Monitor", "Live battery %, charging state & temperature"),
    SysWidgetSpec(SystemDashboardWidgetProvider::class.java, "DevPulse Dashboard", "RAM usage % and free internal storage"),
    SysWidgetSpec(StorageWidgetProvider::class.java, "Storage Usage", "Available vs total internal storage"),
    SysWidgetSpec(QuickLaunchWidgetProvider::class.java, "Quick Launch", "One-tap shortcut to Sark System Tools")
)

@Composable
fun WidgetsManagementScreen() {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "System Widgets (${SYS_WIDGETS.size})") {
            Text(
                text = "Add lightweight offline RemoteViews widgets to your home screen.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SYS_WIDGETS.forEach { spec ->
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
                    Button(onClick = { requestPinWidget(context, spec) }) {
                        Text("Pin")
                    }
                }
            }
        }
    }
}

private fun requestPinWidget(context: Context, spec: SysWidgetSpec) {
    runCatching {
        val awm = AppWidgetManager.getInstance(context)
        val provider = ComponentName(context, spec.cls)
        if (awm.isRequestPinAppWidgetSupported) {
            awm.requestPinAppWidget(provider, null, null)
        } else {
            Toast.makeText(context, "Long-press your home screen → Widgets → Sark System Tools", Toast.LENGTH_LONG).show()
        }
    }.onFailure {
        Toast.makeText(context, "Long-press your home screen → Widgets → Sark System Tools", Toast.LENGTH_LONG).show()
    }
}
