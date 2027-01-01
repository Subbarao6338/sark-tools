package sark.tools.sys.companion

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import sark.tools.sys.ui.copyToClipboard
import sark.tools.sys.devpulse.DevMetricRow
import sark.tools.sys.devpulse.DevSectionCard
import java.security.MessageDigest

data class DeepManifestSnapshot(
    val packageName: String,
    val permissions: List<PermissionDetail>,
    val activities: List<ComponentDetail>,
    val services: List<ComponentDetail>,
    val receivers: List<ComponentDetail>,
    val providers: List<ComponentDetail>,
    val signingSha256: String,
    val signingAlgo: String
)

data class PermissionDetail(
    val name: String,
    val granted: Boolean,
    val level: String
)

data class ComponentDetail(
    val name: String,
    val exported: Boolean
)

/** Read-only deep manifest, permission, component & signing-cert inspector (Play-safe, zero root). */
fun inspectPackageDeep(context: Context, packageName: String): DeepManifestSnapshot? = runCatching {
    val pm = context.packageManager
    val flags = PackageManager.GET_PERMISSIONS or
        PackageManager.GET_ACTIVITIES or
        PackageManager.GET_SERVICES or
        PackageManager.GET_RECEIVERS or
        PackageManager.GET_PROVIDERS or
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }
    val info: PackageInfo = pm.getPackageInfo(packageName, flags)

    val perms = info.requestedPermissions?.mapIndexed { idx, permName ->
        val granted = info.requestedPermissionsFlags?.getOrNull(idx)?.let {
            (it and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
        } ?: false
        val level = runCatching {
            val pi = pm.getPermissionInfo(permName, 0)
            @Suppress("DEPRECATION")
            val base = pi.protectionLevel and PermissionInfo.PROTECTION_MASK_BASE
            when (base) {
                PermissionInfo.PROTECTION_DANGEROUS -> "dangerous"
                PermissionInfo.PROTECTION_SIGNATURE -> "signature"
                PermissionInfo.PROTECTION_NORMAL -> "normal"
                else -> "other"
            }
        }.getOrDefault("unknown")
        PermissionDetail(permName, granted, level)
    } ?: emptyList()

    val acts = info.activities?.map { ComponentDetail(it.name.substringAfterLast('.'), it.exported) } ?: emptyList()
    val srvs = info.services?.map { ComponentDetail(it.name.substringAfterLast('.'), it.exported) } ?: emptyList()
    val rcvs = info.receivers?.map { ComponentDetail(it.name.substringAfterLast('.'), it.exported) } ?: emptyList()
    val prvs = info.providers?.map { ComponentDetail(it.name.substringAfterLast('.'), it.exported) } ?: emptyList()

    val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
    } else {
        @Suppress("DEPRECATION")
        info.signatures?.firstOrNull()?.toByteArray()
    }
    val sha256 = certBytes?.let { bytes ->
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString(":") { "%02X".format(it) }
    } ?: "Unavailable"

    DeepManifestSnapshot(
        packageName = packageName,
        permissions = perms,
        activities = acts,
        services = srvs,
        receivers = rcvs,
        providers = prvs,
        signingSha256 = sha256,
        signingAlgo = if (certBytes != null) "SHA-256 Fingerprint" else "Unavailable"
    )
}.getOrNull()

/** Expandable AppManager / Inure deep inspection sheet for a selected package. */
@Composable
fun AppDeepManifestCard(
    packageName: String,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val snap = remember(packageName) { inspectPackageDeep(context, packageName) }
    var section by remember { mutableStateOf("Permissions") }

    DevSectionCard(title = "Manifest Inspector: ${packageName.substringAfterLast('.')}") {
        if (snap == null) {
            Text("Unable to inspect package metadata (restricted visibility on Android 11+).", style = MaterialTheme.typography.bodySmall)
        } else {
            DevMetricRow("Permissions", "${snap.permissions.size} (${snap.permissions.count { it.granted }} granted)")
            DevMetricRow("Activities", "${snap.activities.size} (${snap.activities.count { it.exported }} exported)")
            DevMetricRow("Services / Receivers", "${snap.services.size} / ${snap.receivers.size}")
            DevMetricRow("Providers", "${snap.providers.size}")
            DevMetricRow("Cert", snap.signingAlgo)
            Text(
                snap.signingSha256,
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                listOf("Permissions", "Activities", "Services", "Receivers").forEach { s ->
                    FilterChip(selected = section == s, onClick = { section = s }, label = { Text(s.take(5)) })
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                when (section) {
                    "Permissions" -> snap.permissions.take(40).forEach { p ->
                        val color = when {
                            p.level == "dangerous" && p.granted -> Color(0xFFC62828)
                            p.granted -> Color(0xFF2E7D32)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Text(
                            "${if (p.granted) "✓" else "○"} ${p.name.substringAfterLast('.')} [${p.level}]",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = color
                        )
                    }
                    "Activities" -> snap.activities.take(30).forEach { c ->
                        Text(
                            "${if (c.exported) "EXPOSED" else "internal"} • ${c.name}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    "Services" -> snap.services.take(30).forEach { c ->
                        Text(
                            "${if (c.exported) "EXPOSED" else "internal"} • ${c.name}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    "Receivers" -> snap.receivers.take(30).forEach { c ->
                        Text(
                            "${if (c.exported) "EXPOSED" else "internal"} • ${c.name}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                Button(onClick = {
                    val report = buildString {
                        appendLine("Package: ${snap.packageName}")
                        appendLine("SHA-256: ${snap.signingSha256}")
                        appendLine("Permissions (${snap.permissions.size}):")
                        snap.permissions.forEach { appendLine("  - ${it.name} [${it.level}] granted=${it.granted}") }
                        appendLine("Activities (${snap.activities.size}):")
                        snap.activities.forEach { appendLine("  - ${it.name} exported=${it.exported}") }
                    }
                    copyToClipboard(context, "Manifest Report", report)
                }, modifier = Modifier.weight(1f)) {
                    Text("Copy Report")
                }
                OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f)) {
                    Text("Close")
                }
            }
        }
    }
}
