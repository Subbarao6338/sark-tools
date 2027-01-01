package com.toolbox.companion

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.toolbox.core.ui.copyToClipboard
import com.toolbox.devpulse.DevMetricRow
import com.toolbox.devpulse.DevSectionCard
import com.toolbox.devpulse.formatBytes
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class InstalledAppEntry(
    val label: String,
    val packageName: String,
    val versionName: String,
    val targetSdk: Int,
    val minSdk: Int,
    val uid: Int,
    val apkSizeBytes: Long,
    val isSystem: Boolean,
    val lastUpdatedMs: Long,
    val sourceDir: String
)

private fun loadInstalledApps(context: Context): List<InstalledAppEntry> = runCatching {
    val pm = context.packageManager
    val dateNow = 0L
    pm.getInstalledApplications(PackageManager.GET_META_DATA).map { app ->
        val label = runCatching { pm.getApplicationLabel(app).toString() }.getOrDefault(app.packageName)
        val pkgInfo = runCatching { pm.getPackageInfo(app.packageName, 0) }.getOrNull()
        val size = runCatching { File(app.sourceDir).length() }.getOrDefault(0L)
        val minSdk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) app.minSdkVersion else 0
        InstalledAppEntry(
            label = label,
            packageName = app.packageName,
            versionName = pkgInfo?.versionName ?: "?",
            targetSdk = app.targetSdkVersion,
            minSdk = minSdk,
            uid = app.uid,
            apkSizeBytes = size,
            isSystem = (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
            lastUpdatedMs = pkgInfo?.lastUpdateTime ?: dateNow,
            sourceDir = app.sourceDir ?: ""
        )
    }
}.getOrDefault(emptyList())

/** Play-safe App Manager & Inspector ported from legacy/AppManager concepts. */
@Composable
fun AppManagerInspectorScreen() {
    val context = LocalContext.current
    val allApps = remember { loadInstalledApps(context).sortedBy { it.label.lowercase() } }
    var filterTab by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }
    var selectedPkg by remember { mutableStateOf<String?>(null) }
    var deepInspectPkg by remember { mutableStateOf<String?>(null) }

    val filtered = remember(allApps, filterTab, query) {
        allApps.filter { app ->
            val tabMatch = when (filterTab) {
                "User" -> !app.isSystem
                "System" -> app.isSystem
                else -> true
            }
            val qMatch = query.isBlank() ||
                app.label.contains(query, true) ||
                app.packageName.contains(query, true)
            tabMatch && qMatch
        }
    }

    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        deepInspectPkg?.let { pkg ->
            AppDeepManifestCard(packageName = pkg, onClose = { deepInspectPkg = null })
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search ${allApps.size} visible apps...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "User", "System").forEach { tab ->
                FilterChip(
                    selected = filterTab == tab,
                    onClick = { filterTab = tab },
                    label = { Text(tab) }
                )
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.packageName }) { app ->
                val expanded = selectedPkg == app.packageName
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedPkg = if (expanded) null else app.packageName },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(app.label, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(formatBytes(app.apkSizeBytes), style = MaterialTheme.typography.labelMedium, fontFamily = FontFamily.Monospace)
                        }
                        Text(app.packageName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (expanded) {
                            Spacer(modifier = Modifier.height(4.dp))
                            DevMetricRow("Version", app.versionName)
                            DevMetricRow("Target / Min SDK", "${app.targetSdk} / ${app.minSdk}")
                            DevMetricRow("UID", "${app.uid}")
                            DevMetricRow("Type", if (app.isSystem) "System" else "User")
                            DevMetricRow("Updated", if (app.lastUpdatedMs > 0) dateFmt.format(Date(app.lastUpdatedMs)) else "Unknown")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                Button(onClick = { deepInspectPkg = app.packageName }) { Text("Manifest") }
                                OutlinedButton(onClick = {
                                    runCatching {
                                        val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                            data = Uri.parse("package:${app.packageName}")
                                        }
                                        context.startActivity(i)
                                    }
                                }) { Text("App Info") }
                                OutlinedButton(onClick = {
                                    copyToClipboard(context, "Package", app.packageName)
                                }) { Text("Copy") }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Play-safe Inure-style explorer with sorting, aggregate stats & CSV export. */
@Composable
fun InureManagerScreen() {
    val context = LocalContext.current
    val apps = remember { loadInstalledApps(context) }
    var sortBy by remember { mutableStateOf("Name") }

    val sorted = remember(apps, sortBy) {
        when (sortBy) {
            "Size" -> apps.sortedByDescending { it.apkSizeBytes }
            "SDK" -> apps.sortedByDescending { it.targetSdk }
            "Updated" -> apps.sortedByDescending { it.lastUpdatedMs }
            else -> apps.sortedBy { it.label.lowercase() }
        }
    }
    val totalApkBytes = remember(apps) { apps.sumOf { it.apkSizeBytes } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DevSectionCard(title = "Inure-Style Explorer Summary") {
            DevMetricRow("Packages", "${apps.size} (${apps.count { !it.isSystem }} user / ${apps.count { it.isSystem }} sys)")
            DevMetricRow("Total APK Footprint", formatBytes(totalApkBytes))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                Button(onClick = {
                    val csv = buildString {
                        appendLine("name,package,version,targetSdk,apkBytes,type")
                        sorted.forEach { a ->
                            appendLine("\"${a.label.replace("\"", "\"\"")}\",${a.packageName},${a.versionName},${a.targetSdk},${a.apkSizeBytes},${if (a.isSystem) "system" else "user"}")
                        }
                    }
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Installed Apps Export (CSV)")
                        putExtra(Intent.EXTRA_TEXT, csv)
                    }
                    runCatching { context.startActivity(Intent.createChooser(share, "Export App List")) }
                }, modifier = Modifier.weight(1f)) {
                    Text("Export CSV")
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Name", "Size", "SDK", "Updated").forEach { mode ->
                FilterChip(
                    selected = sortBy == mode,
                    onClick = { sortBy = mode },
                    label = { Text(mode) }
                )
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(sorted.take(100), key = { it.packageName }) { app ->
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
                            Text(app.label, fontWeight = FontWeight.Medium)
                            Text("${app.packageName} • v${app.versionName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column {
                            Text(formatBytes(app.apkSizeBytes), style = MaterialTheme.typography.labelMedium, fontFamily = FontFamily.Monospace)
                            Text("API ${app.targetSdk}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

/** DailyTools PDF & Document Hub using native Android PdfDocument (offline, zero network). */
@Composable
fun DailyToolsPdfHubScreen() {
    val context = LocalContext.current
    var docTitle by remember { mutableStateOf("Quick Note") }
    var docBody by remember { mutableStateOf("Generated offline with Sark Tools DailyTools PDF Hub.") }
    var status by remember { mutableStateOf("Ready to generate A4 PDF") }

    val wordCount = remember(docBody) { docBody.trim().split(Regex("\\s+")).count { it.isNotBlank() } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Offline Text-to-PDF Generator") {
            OutlinedTextField(
                value = docTitle,
                onValueChange = { docTitle = it },
                label = { Text("Document title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = docBody,
                onValueChange = { docBody = it },
                label = { Text("Body text") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            )
            DevMetricRow("Word Count", "$wordCount words")
            DevMetricRow("Page Size", "A4 (595 × 842 pt)")
            DevMetricRow("Status", status)
            Button(
                onClick = {
                    val result = runCatching {
                        val doc = PdfDocument()
                        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                        val page = doc.startPage(pageInfo)
                        val canvas = page.canvas
                        val titlePaint = Paint().apply {
                            color = AndroidColor.BLACK
                            textSize = 20f
                            isFakeBoldText = true
                        }
                        val bodyPaint = Paint().apply {
                            color = AndroidColor.DKGRAY
                            textSize = 12f
                        }
                        canvas.drawText(docTitle, 40f, 60f, titlePaint)
                        var y = 96f
                        docBody.lines().forEach { line ->
                            canvas.drawText(line.take(90), 40f, y, bodyPaint)
                            y += 18f
                        }
                        doc.finishPage(page)
                        val outFile = File(context.cacheDir, "dailytools_${System.currentTimeMillis()}.pdf")
                        FileOutputStream(outFile).use { doc.writeTo(it) }
                        doc.close()
                        outFile
                    }
                    status = result.fold(
                        onSuccess = { file ->
                            Toast.makeText(context, "Saved PDF: ${file.name}", Toast.LENGTH_SHORT).show()
                            "Saved to cache/${file.name} (${formatBytes(file.length())})"
                        },
                        onFailure = { "Error: ${it.message}" }
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Generate A4 PDF")
            }
        }
    }
}
