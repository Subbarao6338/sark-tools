package com.toolbox.omnitoolbox

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.toolbox.devpulse.DevMetricRow
import com.toolbox.devpulse.DevSectionCard
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private data class OmniEntry(
    val toolId: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

/** OmniToolbox Hub linking all consolidated Omni utilities. */
@Composable
fun OmniHomeScreen(onOpenTool: (String) -> Unit = {}) {
    val entries = remember {
        listOf(
            OmniEntry("omni_ballistics", "Ballistics Simulator", "Projectile trajectory, range & apex", Icons.Filled.RocketLaunch),
            OmniEntry("omni_prime_checker", "Prime Number Checker", "Primality, factorization & sieve", Icons.Filled.Functions),
            OmniEntry("omni_star_map", "Star Map & Constellations", "Interactive sky dome & major stars", Icons.Filled.Star),
            OmniEntry("omni_moon_phase", "Moon Phase Pro", "Lunar age, illumination & next phases", Icons.Filled.Nightlight),
            OmniEntry("omni_tides", "Ocean Tides Predictor", "24h harmonic tidal curve & extrema", Icons.Filled.Waves),
            OmniEntry("omni_signal_mirror", "Signal Mirror SOS", "High-brightness Morse SOS strobe", Icons.Filled.Flare),
            OmniEntry("omni_survival_guide", "Outdoor Survival Guide", "Offline shelter, water, fire & first aid", Icons.Filled.MenuBook),
            OmniEntry("omni_beacon_nav", "Beacon Navigation", "Waypoints, Haversine distance & bearing", Icons.Filled.Explore),
            OmniEntry("omni_weather_forecast", "Barometric Forecast", "Pressure trend & Zambretti outlook", Icons.Filled.WbCloudy),
            OmniEntry("omni_telugu_panchangam", "Telugu Panchangam", "Tithi, Nakshatra, Yoga & Rahu Kalam", Icons.Filled.CalendarMonth)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DevSectionCard(title = "Omni Toolbox Suite") {
            Text(
                "Consolidated offline science, astronomy, field navigation, and survival utilities ported from OmniToolbox.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        entries.forEach { entry ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenTool(entry.toolId) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(entry.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(entry.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null)
                }
            }
        }
        OmniElectronicsSuiteCard()
        OmniEngineeringPhysicsCard()
        OmniAutomotiveCard()
        OmniPhotographyCard()
        OmniFieldHelpersCard()
        OmniMusicReferenceCard()
        OmniFoodCookingCard()
        OmniSportsFitnessCard()
    }
}

/** Projectile motion / ballistics simulator with real-time trajectory Canvas plot. */
@Composable
fun OmniBallisticsScreen() {
    var velocity by remember { mutableFloatStateOf(50f) }
    var angleDeg by remember { mutableFloatStateOf(45f) }
    var height0 by remember { mutableFloatStateOf(0f) }
    var gravity by remember { mutableFloatStateOf(9.81f) }

    val rad = Math.toRadians(angleDeg.toDouble())
    val vx = velocity * cos(rad)
    val vy = velocity * sin(rad)
    val g = gravity.toDouble().coerceAtLeast(0.1)
    val disc = vy * vy + 2.0 * g * height0.toDouble()
    val flightTime = (vy + sqrt(disc.coerceAtLeast(0.0))) / g
    val range = vx * flightTime
    val tApex = (vy / g).coerceAtLeast(0.0)
    val maxHeight = height0 + (vy * tApex) - (0.5 * g * tApex * tApex)
    val curveColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Trajectory Plot") {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                drawLine(Color.Gray.copy(alpha = 0.4f), Offset(0f, size.height - 8f), Offset(size.width, size.height - 8f), 2f)
                val maxX = range.coerceAtLeast(1.0)
                val maxY = maxHeight.coerceAtLeast(1.0)
                val path = Path()
                val steps = 60
                for (i in 0..steps) {
                    val t = (i.toDouble() / steps) * flightTime
                    val x = vx * t
                    val y = (height0 + vy * t - 0.5 * g * t * t).coerceAtLeast(0.0)
                    val px = (x / maxX * (size.width - 16f)).toFloat() + 8f
                    val py = size.height - 8f - (y / maxY * (size.height - 24f)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                drawPath(path, curveColor, style = Stroke(width = 5f))
            }
            DevMetricRow("Range", String.format(Locale.US, "%.2f m", range))
            DevMetricRow("Max Height", String.format(Locale.US, "%.2f m", maxHeight))
            DevMetricRow("Flight Time", String.format(Locale.US, "%.2f s", flightTime))
            DevMetricRow("Impact Speed", String.format(Locale.US, "%.2f m/s", sqrt(vx * vx + (vy - g * flightTime) * (vy - g * flightTime))))
        }

        DevSectionCard(title = "Parameters") {
            Text("Initial Speed: ${String.format(Locale.US, "%.0f m/s", velocity)}")
            Slider(value = velocity, onValueChange = { velocity = it }, valueRange = 5f..300f)
            Text("Launch Angle: ${String.format(Locale.US, "%.1f°", angleDeg)}")
            Slider(value = angleDeg, onValueChange = { angleDeg = it }, valueRange = 1f..89f)
            Text("Initial Height: ${String.format(Locale.US, "%.0f m", height0)}")
            Slider(value = height0, onValueChange = { height0 = it }, valueRange = 0f..100f)
            Text("Gravity: ${String.format(Locale.US, "%.2f m/s²", gravity)} (Earth 9.81, Moon 1.62, Mars 3.72)")
            Slider(value = gravity, onValueChange = { gravity = it }, valueRange = 1f..25f)
        }
    }
}

/** Prime number checker, factorization, next/prev prime, and range list. */
@Composable
fun OmniPrimeCheckerScreen() {
    var input by remember { mutableStateOf("997") }
    var rangeMax by remember { mutableStateOf("100") }
    val n = input.trim().toLongOrNull()
    val isPrime = remember(n) { n != null && isPrimeNumber(n) }
    val factors = remember(n) { if (n != null && n > 1 && n <= 10_000_000_000L) primeFactors(n) else emptyList() }
    val nextPrime = remember(n) { if (n != null && n >= 0 && n < 1_000_000_000_000L) findNextPrime(n) else null }
    val prevPrime = remember(n) { if (n != null && n > 2 && n < 1_000_000_000_000L) findPrevPrime(n) else null }
    val sievePrimes = remember(rangeMax) {
        val cap = rangeMax.trim().toIntOrNull()?.coerceIn(2, 2000) ?: 100
        sieveOfEratosthenes(cap)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Primality & Factorization") {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it.filter { ch -> ch.isDigit() } },
                label = { Text("Enter integer") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            if (n != null) {
                DevMetricRow("Result", if (isPrime) "PRIME ✓" else "COMPOSITE / NOT PRIME")
                DevMetricRow("Factors", if (factors.isEmpty()) "N/A" else factors.joinToString(" × "))
                DevMetricRow("Previous Prime", prevPrime?.toString() ?: "None")
                DevMetricRow("Next Prime", nextPrime?.toString() ?: "N/A")
            }
        }
        DevSectionCard(title = "Prime Sieve (up to ${rangeMax.toIntOrNull()?.coerceIn(2, 2000) ?: 100})") {
            OutlinedTextField(
                value = rangeMax,
                onValueChange = { rangeMax = it.filter { ch -> ch.isDigit() } },
                label = { Text("Upper bound (max 2000)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Text("Count: ${sievePrimes.size} primes", style = MaterialTheme.typography.labelMedium)
            Text(
                sievePrimes.joinToString(", "),
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/** Interactive sky dome star map with major constellations. */
@Composable
fun OmniStarMapScreen() {
    var rotationDeg by remember { mutableFloatStateOf(0f) }
    var selectedConstellation by remember { mutableStateOf("All") }

    val constellations = remember {
        mapOf(
            "Orion" to listOf(
                Triple(0.28f, 0.35f, "Betelgeuse"),
                Triple(0.42f, 0.38f, "Bellatrix"),
                Triple(0.32f, 0.50f, "Alnitak"),
                Triple(0.35f, 0.52f, "Alnilam"),
                Triple(0.38f, 0.54f, "Mintaka"),
                Triple(0.40f, 0.70f, "Rigel"),
                Triple(0.26f, 0.68f, "Saiph")
            ),
            "Ursa Major" to listOf(
                Triple(0.55f, 0.25f, "Dubhe"),
                Triple(0.62f, 0.28f, "Merak"),
                Triple(0.66f, 0.37f, "Phecda"),
                Triple(0.60f, 0.39f, "Megrez"),
                Triple(0.56f, 0.45f, "Alioth"),
                Triple(0.53f, 0.51f, "Mizar"),
                Triple(0.49f, 0.58f, "Alkaid")
            ),
            "Cassiopeia" to listOf(
                Triple(0.18f, 0.20f, "Caph"),
                Triple(0.24f, 0.25f, "Schedar"),
                Triple(0.30f, 0.19f, "Gamma Cas"),
                Triple(0.36f, 0.24f, "Ruchbah"),
                Triple(0.42f, 0.18f, "Segin")
            ),
            "Crux" to listOf(
                Triple(0.75f, 0.62f, "Gacrux"),
                Triple(0.75f, 0.78f, "Acrux"),
                Triple(0.68f, 0.69f, "Imai"),
                Triple(0.82f, 0.69f, "Mimosa")
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Interactive Sky Dome") {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = minOf(size.width, size.height) * 0.46f
                drawCircle(Color(0xFF0A1026), radius = radius, center = center)
                drawCircle(Color(0xFF283A6E), radius = radius * 0.66f, center = center, style = Stroke(1.5f))
                drawCircle(Color(0xFF283A6E), radius = radius * 0.33f, center = center, style = Stroke(1.5f))

                val rotRad = Math.toRadians(rotationDeg.toDouble())
                constellations.forEach { (name, stars) ->
                    val highlight = selectedConstellation == "All" || selectedConstellation == name
                    val pts = stars.map { (nx, ny, _) ->
                        val dx = (nx - 0.5f) * 1.65f * radius
                        val dy = (ny - 0.5f) * 1.65f * radius
                        val rx = dx * cos(rotRad).toFloat() - dy * sin(rotRad).toFloat()
                        val ry = dx * sin(rotRad).toFloat() + dy * cos(rotRad).toFloat()
                        Offset(center.x + rx, center.y + ry)
                    }
                    val lineCol = if (highlight) Color(0xFF81D4FA) else Color(0xFF455A64).copy(alpha = 0.35f)
                    val starCol = if (highlight) Color(0xFFFFF9C4) else Color.Gray.copy(alpha = 0.35f)
                    for (i in 0 until pts.size - 1) {
                        drawLine(lineCol, pts[i], pts[i + 1], strokeWidth = if (highlight) 2.5f else 1f)
                    }
                    pts.forEach { p -> drawCircle(starCol, radius = if (highlight) 5f else 2.5f, center = p) }
                }
            }
            Text("Sky Rotation (Sidereal Hour): ${rotationDeg.toInt()}°")
            Slider(value = rotationDeg, onValueChange = { rotationDeg = it }, valueRange = 0f..360f)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("All", "Orion", "Ursa Major", "Cassiopeia", "Crux").forEach { name ->
                    Button(
                        onClick = { selectedConstellation = name },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(name.take(5), maxLines = 1, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        DevSectionCard(title = "Visible Reference Stars") {
            constellations.filter { selectedConstellation == "All" || it.key == selectedConstellation }
                .forEach { (name, stars) ->
                    DevMetricRow(name, stars.joinToString { it.third })
                }
        }
    }
}

/** Astronomical Moon Phase calculator with visual lunar disc Canvas. */
@Composable
fun OmniMoonPhaseScreen() {
    var dayOffset by remember { mutableFloatStateOf(0f) }
    val targetDate = remember(dayOffset) { LocalDate.now().plusDays(dayOffset.toLong()) }
    val info = remember(targetDate) { computeMoonPhase(targetDate) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "${info.name} — $targetDate") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Canvas(modifier = Modifier.height(140.dp).width(140.dp)) {
                    val r = minOf(size.width, size.height) * 0.44f
                    val c = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(Color(0xFF1A2338), radius = r, center = c)
                    val waxing = info.ageDays < 14.765
                    drawArc(
                        color = Color(0xFFFFF59D),
                        startAngle = if (waxing) -90f else 90f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(c.x - r, c.y - r),
                        size = Size(r * 2f, r * 2f)
                    )
                    val illumFrac = info.illuminationPct / 100.0
                    val rx = (r * kotlin.math.abs(1.0 - 2.0 * illumFrac)).toFloat().coerceAtLeast(1f)
                    val overlayColor = if (illumFrac < 0.5) Color(0xFF1A2338) else Color(0xFFFFF59D)
                    drawOval(
                        color = overlayColor,
                        topLeft = Offset(c.x - rx, c.y - r),
                        size = Size(rx * 2f, r * 2f)
                    )
                }
            }
            DevMetricRow("Illumination", String.format(Locale.US, "%.1f%%", info.illuminationPct))
            DevMetricRow("Lunar Age", String.format(Locale.US, "%.2f days", info.ageDays))
            DevMetricRow("Cycle", "29.53 days")
            DevMetricRow("Days to New Moon", String.format(Locale.US, "%.1f", info.daysToNew))
            DevMetricRow("Days to Full Moon", String.format(Locale.US, "%.1f", info.daysToFull))
            Text("Offset from today: ${dayOffset.toInt()} days", style = MaterialTheme.typography.labelMedium)
            Slider(value = dayOffset, onValueChange = { dayOffset = it }, valueRange = -30f..30f)
        }
    }
}

/** 24-hour harmonic ocean tide predictor curve. */
@Composable
fun OmniTidesScreen() {
    var amplitude by remember { mutableFloatStateOf(1.8f) }
    var meanLevel by remember { mutableFloatStateOf(1.2f) }
    var phaseShiftHours by remember { mutableFloatStateOf(2f) }
    val todayMoon = remember { computeMoonPhase(LocalDate.now()) }
    val springNeapFactor = remember(todayMoon) {
        val lunarRad = (todayMoon.ageDays / 29.53059) * 2.0 * PI
        0.75 + 0.35 * kotlin.math.abs(cos(lunarRad))
    }
    val waveColor = MaterialTheme.colorScheme.primary

    val samples = remember(amplitude, meanLevel, phaseShiftHours, springNeapFactor) {
        (0..48).map { i ->
            val h = i * 0.5
            // Principal lunar semidiurnal (M2: 12.42h) + solar semidiurnal (S2: 12.00h)
            val m2 = cos(2.0 * PI * (h - phaseShiftHours) / 12.42) * amplitude * springNeapFactor
            val s2 = cos(2.0 * PI * (h - phaseShiftHours) / 12.00) * (amplitude * 0.3)
            h to (meanLevel + m2 + s2).coerceAtLeast(0.0)
        }
    }
    val maxTide = samples.maxByOrNull { it.second }
    val minTide = samples.minByOrNull { it.second }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "24h Harmonic Tide Curve") {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                val peak = samples.maxOf { it.second }.coerceAtLeast(1.0)
                val path = Path()
                samples.forEachIndexed { idx, (h, level) ->
                    val x = (h / 24.0 * size.width).toFloat()
                    val y = size.height - 10f - (level / (peak * 1.15) * (size.height - 20f)).toFloat()
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, color = waveColor, style = Stroke(width = 5f))
            }
            maxTide?.let { DevMetricRow("High Tide", String.format(Locale.US, "%.2f m @ %02d:%02d", it.second, it.first.toInt(), ((it.first % 1) * 60).toInt())) }
            minTide?.let { DevMetricRow("Low Tide", String.format(Locale.US, "%.2f m @ %02d:%02d", it.second, it.first.toInt(), ((it.first % 1) * 60).toInt())) }
            DevMetricRow("Tide Regime", if (springNeapFactor > 0.98) "Spring Tide (Higher)" else "Neap / Moderate")
        }
        DevSectionCard(title = "Coastal Parameters") {
            Text("Base Amplitude: ${String.format(Locale.US, "%.1f m", amplitude)}")
            Slider(value = amplitude, onValueChange = { amplitude = it }, valueRange = 0.5f..5.0f)
            Text("Mean Sea Level: ${String.format(Locale.US, "%.1f m", meanLevel)}")
            Slider(value = meanLevel, onValueChange = { meanLevel = it }, valueRange = 0.5f..4.0f)
            Text("High-Tide Phase Shift: ${String.format(Locale.US, "%.1f h", phaseShiftHours)}")
            Slider(value = phaseShiftHours, onValueChange = { phaseShiftHours = it }, valueRange = 0f..12f)
        }
    }
}
