package com.toolbox.devtools

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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

/** Interactive workbench for deeper legacy/epic-tools developer utilities. */
@Composable
fun EpicAdvancedToolsScreen(initialTab: String = "KQL") {
    val context = LocalContext.current
    var tab by remember { mutableStateOf(initialTab) }
    var input by remember(tab) {
        mutableStateOf(
            when (tab) {
                "KQL" -> "StormEvents | where State == 'TEXAS' | summarize Count=count() by EventType | order by Count desc | take 10"
                "CSV->MD" -> "Tool,Category,Status\nUnit Converter,Math,Ported\nKQL Formatter,DevTools,Ported"
                "CSV->JSON" -> "name,role,tier\nSark,Tools,Free\nSys,Diagnostics,Local"
                "Cron" -> "0 */6 * * 1-5"
                "JWT" -> "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IlNhcmsiLCJpYXQiOjE3MDAwMDAwMDB9.sig"
                "Minify" -> "/* header comment */\nbody {\n  color: #111;\n  margin: 0 auto;\n}"
                "XML" -> "<root><item id=\"1\"><name>Alpha</name></item></root>"
                else -> ""
            }
        )
    }

    val output = remember(tab, input) {
        when (tab) {
            "KQL" -> EpicAdvancedEngine.formatKql(input)
            "CSV->MD" -> EpicAdvancedEngine.csvToMarkdownTable(input, "left")
            "CSV->JSON" -> EpicAdvancedEngine.csvToJson(input)
            "Cron" -> {
                val res = EpicAdvancedEngine.validateAndExplainCron(input)
                buildString {
                    appendLine(if (res.valid) "VALID: ${res.summary}" else "INVALID: ${res.summary}")
                    res.fields.forEach { (k, v) -> appendLine("• $k: $v") }
                }.trim()
            }
            "JWT" -> {
                val dec = EpicAdvancedEngine.decodeJwtSafe(input)
                if (!dec.valid) dec.expiryInfo
                else "HEADER:\n${dec.headerJson}\n\nPAYLOAD:\n${dec.payloadJson}\n\nEXPIRY: ${dec.expiryInfo}\nSIG: ${dec.signatureB64}"
            }
            "Minify" -> EpicAdvancedEngine.minifyCode(input, if (input.contains("function") || input.contains("//")) "js" else "css")
            "XML" -> {
                val (ok, msg) = EpicAdvancedEngine.validateXmlTagBalance(input)
                "${if (ok) "OK" else "ERROR"}: $msg"
            }
            else -> ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("KQL", "CSV->MD", "CSV->JSON", "Cron", "JWT", "Minify", "XML").forEach { t ->
                FilterChip(selected = tab == t, onClick = { tab = t }, label = { Text(t) })
            }
        }
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("$tab Input") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Output (Offline / Local)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(output, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { copyToClipboard(context, "Epic $tab Output", output) }) {
                        Text("Copy Output")
                    }
                    OutlinedButton(onClick = { input = "" }) {
                        Text("Clear")
                    }
                }
            }
        }
    }
}
