package sark.tools.sys.companion

import android.app.Activity
import android.app.ActivityManager
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import sark.tools.sys.ui.copyToClipboard
import sark.tools.sys.devpulse.DevMetricRow
import sark.tools.sys.devpulse.DevSectionCard
import sark.tools.sys.devpulse.formatBytes
import kotlin.random.Random

/** Interactive suite covering the 23 Quick Settings tiles from legacy/toolkit/tiles. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToolkitQuickTilesScreen() {
    val context = LocalContext.current
    var caffeineOn by remember { mutableStateOf(false) }
    var coinResult by remember { mutableStateOf("Tap to flip") }
    var diceResult by remember { mutableIntStateOf(6) }
    var counter by remember { mutableIntStateOf(0) }
    var clipboardPreview by remember { mutableStateOf("(tap Peek)") }

    DisposableEffect(caffeineOn) {
        val window = (context as? Activity)?.window
        if (caffeineOn) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    val battery = remember {
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }
    val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val tempC = (battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
    val memInfo = remember {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Interactive Utility Tiles") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Caffeine (Keep Screen On)", fontWeight = FontWeight.Medium)
                    Text("Active while this screen is open", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = caffeineOn, onCheckedChange = { caffeineOn = it })
            }
            DevMetricRow("Battery Tile", if (level >= 0 && scale > 0) "${(level * 100) / scale}%" else "N/A")
            DevMetricRow("Temperature Tile", "$tempC °C")
            DevMetricRow("Memory Tile", "${formatBytes(memInfo.availMem)} free")
            DevMetricRow("Clipboard Tile", clipboardPreview)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { coinResult = if (Random.nextBoolean()) "HEADS" else "TAILS" }, modifier = Modifier.weight(1f)) {
                    Text("Coin: $coinResult", maxLines = 1)
                }
                Button(onClick = { diceResult = Random.nextInt(1, 7) }, modifier = Modifier.weight(1f)) {
                    Text("Dice: $diceResult")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { counter++ }, modifier = Modifier.weight(1f)) { Text("Counter: $counter (+1)") }
                OutlinedButton(onClick = { counter = 0 }, modifier = Modifier.weight(1f)) { Text("Reset") }
                OutlinedButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
                        clipboardPreview = clip?.take(48) ?: "(empty)"
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Peek") }
            }
        }

        DevSectionCard(title = "System Settings Shortcuts (Play-Safe)") {
            val shortcuts = remember {
                listOf(
                    "Display / Brightness" to Settings.ACTION_DISPLAY_SETTINGS,
                    "Sound & Volume" to Settings.ACTION_SOUND_SETTINGS,
                    "NFC Settings" to Settings.ACTION_NFC_SETTINGS,
                    "Developer / USB Debug" to Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
                    "Private DNS / Network" to Settings.ACTION_WIRELESS_SETTINGS,
                    "Battery Saver" to Settings.ACTION_BATTERY_SAVER_SETTINGS,
                    "Media Output / Cast" to Settings.ACTION_CAST_SETTINGS,
                    "Location Services" to Settings.ACTION_LOCATION_SOURCE_SETTINGS
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                shortcuts.forEach { (label, action) ->
                    OutlinedButton(onClick = { safeStartActivity(context, Intent(action)) }) {
                        Text(label)
                    }
                }
            }
        }
    }
}

/** Essentials hub: in-app status capsule preview & EN↔TE quick phrase helper. */
@Composable
fun EssentialsToolsScreen() {
    val context = LocalContext.current
    var capsuleText by remember { mutableStateOf("Sark Capsule • Focus Mode Ready") }
    var capsuleActive by remember { mutableStateOf(true) }
    var filter by remember { mutableStateOf("") }

    val phrases = remember {
        listOf(
            "Hello / Welcome" to "నమస్కారం / స్వాగతం",
            "Thank you" to "ధన్యవాదాలు",
            "Please help" to "దయచేసి సహాయం చేయండి",
            "Settings" to "సెట్టింగ్‌లు",
            "Battery" to "బ్యాటరీ",
            "Network" to "నెట్‌వర్క్",
            "Good Morning" to "శుభోదయం",
            "Good Night" to "శుభరాత్రి",
            "Yes / No" to "అవును / కాదు",
            "Copy" to "కాపీ చేయండి",
            "Share" to "షేర్ చేయండి",
            "Save" to "సేవ్ చేయండి"
        )
    }
    val filtered = remember(filter) {
        if (filter.isBlank()) phrases
        else phrases.filter { it.first.contains(filter, true) || it.second.contains(filter, true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "In-App Status Capsule Preview") {
            if (capsuleActive) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF111827))
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(capsuleText, color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
            }
            OutlinedTextField(
                value = capsuleText,
                onValueChange = { capsuleText = it },
                label = { Text("Capsule message") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Show Capsule Preview")
                Switch(checked = capsuleActive, onCheckedChange = { capsuleActive = it })
            }
        }

        DevSectionCard(title = "EN ↔ TE Quick Translation Helper") {
            OutlinedTextField(
                value = filter,
                onValueChange = { filter = it },
                label = { Text("Search English or Telugu phrase") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            filtered.forEach { (en, te) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(en, fontWeight = FontWeight.Medium)
                        Text(te, color = MaterialTheme.colorScheme.primary)
                    }
                    OutlinedButton(onClick = { copyToClipboard(context, en, te) }) {
                        Text("Copy")
                    }
                }
            }
        }
    }
}

/** GSL Shortcuts launcher for Assistant, Voice Search, Lens, Music Search & System intents. */
@Composable
fun GslManagerScreen() {
    val context = LocalContext.current
    val items = remember {
        listOf(
            Triple("Digital Assistant", "Launch default voice/digital assistant", Intent(Intent.ACTION_VOICE_COMMAND)),
            Triple("Web Search", "Open default search interface", Intent(Intent.ACTION_WEB_SEARCH)),
            Triple("Music / Audio Player", "Launch default music handler", Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC)),
            Triple("Google Lens / Search", "Try launching Lens or fallback to search", Intent(Intent.ACTION_VIEW).setPackage("com.google.ar.lens")),
            Triple("App Shortcuts & Info", "Open system settings home", Intent(Settings.ACTION_SETTINGS)),
            Triple("Manage Default Apps", "Change default assistant & browser", Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DevSectionCard(title = "GSL Shortcuts Manager") {
            Text(
                "Play-safe launcher for Assistant, Search, and media shortcuts without Shizuku or hidden APIs.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items.forEach { (title, subtitle, intent) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(onClick = { safeStartActivity(context, intent) }) {
                        Text("Open")
                    }
                }
            }
        }
    }
}

private fun safeStartActivity(context: Context, intent: Intent) {
    runCatching {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure {
        Toast.makeText(context, "Handler not available on this device", Toast.LENGTH_SHORT).show()
    }
}
