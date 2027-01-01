package com.toolbox.devtools

import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.Base64
import java.util.Locale

/** Pure JVM-testable advanced utilities ported from legacy/epic-tools. */
object EpicAdvancedEngine {

    /** Parse a single RFC 4180 CSV line honoring quoted fields and escaped quotes. */
    fun parseCsvLine(line: String, delimiter: Char = ','): List<String> {
        val out = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                inQuotes && ch == '"' && i + 1 < line.length && line[i + 1] == '"' -> {
                    cur.append('"')
                    i++
                }
                ch == '"' -> inQuotes = !inQuotes
                !inQuotes && ch == delimiter -> {
                    out.add(cur.toString().trim())
                    cur.clear()
                }
                else -> cur.append(ch)
            }
            i++
        }
        out.add(cur.toString().trim())
        return out
    }

    /** Convert CSV/TSV text into a GFM Markdown table with alignment ("left", "center", "right"). */
    fun csvToMarkdownTable(csv: String, alignment: String = "left"): String {
        val lines = csv.lines().map { it.trimEnd() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return ""
        val delim = if (lines.first().contains('\t') && !lines.first().contains(',')) '\t' else ','
        val rows = lines.map { parseCsvLine(it, delim) }
        val colCount = rows.maxOf { it.size }
        val sep = when (alignment.lowercase(Locale.US)) {
            "center" -> ":---:"
            "right" -> "---:"
            else -> "---"
        }
        val sb = StringBuilder()
        val header = rows.first()
        sb.append("| ")
        sb.append((0 until colCount).joinToString(" | ") { header.getOrElse(it) { "" } })
        sb.append(" |\n| ")
        sb.append((0 until colCount).joinToString(" | ") { sep })
        sb.append(" |")
        for (r in rows.drop(1)) {
            sb.append("\n| ")
            sb.append((0 until colCount).joinToString(" | ") { r.getOrElse(it) { "" } })
            sb.append(" |")
        }
        return sb.toString()
    }

    /** Convert CSV text into a pretty-printed JSON array of objects (no org.json Android stub dependency). */
    fun csvToJson(csv: String): String {
        val lines = csv.lines().map { it.trimEnd() }.filter { it.isNotBlank() }
        if (lines.size < 2) return "[]"
        val headers = parseCsvLine(lines.first())
        val objects = lines.drop(1).map { line ->
            val vals = parseCsvLine(line)
            val fields = headers.mapIndexed { idx, h ->
                val raw = vals.getOrElse(idx) { "" }
                val escapedKey = escapeJson(h)
                val escapedVal = escapeJson(raw)
                "    \"$escapedKey\": \"$escapedVal\""
            }
            "  {\n${fields.joinToString(",\n")}\n  }"
        }
        return "[\n${objects.joinToString(",\n")}\n]"
    }

    /** Format Kusto Query Language (KQL) with clean pipe-stage line breaks. */
    fun formatKql(kql: String): String {
        if (kql.isBlank()) return ""
        val parts = mutableListOf<String>()
        val cur = StringBuilder()
        var inSingle = false
        var inDouble = false
        var i = 0
        while (i < kql.length) {
            val ch = kql[i]
            when {
                ch == '\'' && !inDouble -> { inSingle = !inSingle; cur.append(ch) }
                ch == '"' && !inSingle -> { inDouble = !inDouble; cur.append(ch) }
                ch == '|' && !inSingle && !inDouble -> {
                    parts.add(cur.toString().trim())
                    cur.clear()
                }
                else -> cur.append(ch)
            }
            i++
        }
        if (cur.isNotBlank()) parts.add(cur.toString().trim())
        return parts.mapIndexed { idx, seg ->
            val normalized = seg.replace(Regex("\\s+"), " ")
            if (idx == 0) normalized else "| $normalized"
        }.joinToString("\n")
    }

    data class CronExplanation(
        val valid: Boolean,
        val summary: String,
        val fields: List<Pair<String, String>>
    )

    /** Validate and explain a standard 5-field cron expression (min hour dom mon dow). */
    fun validateAndExplainCron(expr: String): CronExplanation {
        val parts = expr.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (parts.size != 5) {
            return CronExplanation(
                valid = false,
                summary = "Expected 5 fields (minute hour day-of-month month day-of-week), got ${parts.size}.",
                fields = emptyList()
            )
        }
        val names = listOf("Minute", "Hour", "Day of Month", "Month", "Day of Week")
        val ranges = listOf(0..59, 0..23, 1..31, 1..12, 0..7)
        val descriptions = mutableListOf<Pair<String, String>>()
        for (i in 0..4) {
            val token = parts[i]
            if (!isValidCronField(token, ranges[i])) {
                return CronExplanation(
                    valid = false,
                    summary = "Invalid ${names[i]} field: '$token' (allowed ${ranges[i].first}..${ranges[i].last}).",
                    fields = emptyList()
                )
            }
            descriptions.add(names[i] to describeCronToken(token, names[i]))
        }
        val summary = "Runs at minute=${parts[0]}, hour=${parts[1]}, dom=${parts[2]}, month=${parts[3]}, dow=${parts[4]}."
        return CronExplanation(true, summary, descriptions)
    }

    private fun isValidCronField(field: String, range: IntRange): Boolean {
        return field.split(',').all { part ->
            when {
                part == "*" -> true
                part.startsWith("*/") -> part.removePrefix("*/").toIntOrNull()?.let { it in 1..range.last } == true
                part.contains('-') -> {
                    val stepParts = part.split('/')
                    val bounds = stepParts[0].split('-')
                    if (bounds.size != 2) return@all false
                    val start = bounds[0].toIntOrNull() ?: return@all false
                    val end = bounds[1].toIntOrNull() ?: return@all false
                    val stepOk = stepParts.size == 1 || (stepParts.size == 2 && (stepParts[1].toIntOrNull() ?: 0) >= 1)
                    start in range && end in range && start <= end && stepOk
                }
                else -> part.toIntOrNull()?.let { it in range } == true
            }
        }
    }

    private fun describeCronToken(token: String, label: String): String = when {
        token == "*" -> "Every $label"
        token.startsWith("*/") -> "Every ${token.removePrefix("*/")} units"
        token.contains('-') -> "Range $token"
        token.contains(',') -> "Values $token"
        else -> "At $token"
    }

    /** Strip comments and collapse redundant whitespace for JSON/CSS/JS minification. */
    fun minifyCode(code: String, mode: String = "js"): String {
        if (code.isBlank()) return ""
        var out = code
        if (mode.lowercase(Locale.US) != "json") {
            out = out.replace(Regex("/\\*[\\s\\S]*?\\*/"), "")
            if (mode.lowercase(Locale.US) == "js") {
                out = out.replace(Regex("(?m)//.*$"), "")
            }
        }
        return out
            .replace(Regex("\\s+"), " ")
            .replace(Regex("\\s*([{};:,=])\\s*"), "$1")
            .trim()
    }

    data class JwtDecoded(
        val valid: Boolean,
        val headerJson: String,
        val payloadJson: String,
        val signatureB64: String,
        val expiryInfo: String
    )

    /** Local Base64URL JWT decoder (never contacts any server or verifies secrets). */
    fun decodeJwtSafe(token: String): JwtDecoded {
        val parts = token.trim().split('.')
        if (parts.size < 2 || parts.size > 3) {
            return JwtDecoded(false, "", "", "", "Invalid JWT: expected 2 or 3 dot-separated segments.")
        }
        return try {
            val dec = Base64.getUrlDecoder()
            val header = String(dec.decode(padB64(parts[0])), StandardCharsets.UTF_8)
            val payload = String(dec.decode(padB64(parts[1])), StandardCharsets.UTF_8)
            val sig = parts.getOrElse(2) { "" }
            val expMatch = Regex("\"exp\"\\s*:\\s*(\\d+)").find(payload)
            val expiry = expMatch?.groupValues?.get(1)?.toLongOrNull()?.let { expSec ->
                val instant = Instant.ofEpochSecond(expSec)
                val expired = instant.isBefore(Instant.now())
                "$instant (${if (expired) "EXPIRED" else "active"})"
            } ?: "No exp claim"
            JwtDecoded(true, header, payload, sig, expiry)
        } catch (e: Exception) {
            JwtDecoded(false, "", "", "", "Base64URL decode error: ${e.message}")
        }
    }

    /** Lightweight XML tag-balance validator (checks matching open/close tags). */
    fun validateXmlTagBalance(xml: String): Pair<Boolean, String> {
        val tagRegex = Regex("<(/?)([a-zA-Z0-9_:\\-]+)(?:\\s[^>]*)?(/?)>")
        val stack = ArrayDeque<String>()
        for (match in tagRegex.findAll(xml)) {
            val full = match.value
            if (full.startsWith("<?") || full.startsWith("<!")) continue
            val isClosing = match.groupValues[1] == "/"
            val name = match.groupValues[2]
            val isSelfClosing = match.groupValues[3] == "/"
            if (isSelfClosing) continue
            if (isClosing) {
                if (stack.isEmpty()) return false to "Unexpected closing tag </$name>."
                val top = stack.removeLast()
                if (top != name) return false to "Mismatched tag: expected </$top>, found </$name>."
            } else {
                stack.addLast(name)
            }
        }
        return if (stack.isEmpty()) {
            true to "XML tags are properly balanced."
        } else {
            false to "Unclosed tag(s): ${stack.joinToString { "<$it>" }}"
        }
    }

    private fun padB64(input: String): String {
        val rem = input.length % 4
        return if (rem == 0) input else input + "=".repeat(4 - rem)
    }

    private fun escapeJson(s: String): String = s
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t")
}
