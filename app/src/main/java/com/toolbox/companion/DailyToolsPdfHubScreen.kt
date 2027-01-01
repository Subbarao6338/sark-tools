package com.toolbox.companion

import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.toolbox.devpulse.DevMetricRow
import com.toolbox.devpulse.DevSectionCard
import com.toolbox.devpulse.formatBytes
import java.io.File
import java.io.FileOutputStream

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
