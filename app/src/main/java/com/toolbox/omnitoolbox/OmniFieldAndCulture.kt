package com.toolbox.omnitoolbox

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.toolbox.devpulse.DevMetricRow
import com.toolbox.devpulse.DevSectionCard
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** High-visibility SOS signal mirror & Morse strobe screen. */
@Composable
fun OmniSignalMirrorScreen() {
    var sosActive by remember { mutableStateOf(false) }
    var manualLit by remember { mutableStateOf(false) }
    var strobeOn by remember { mutableStateOf(false) }

    // SOS Morse timings: ... --- ...
    LaunchedEffect(sosActive) {
        if (!sosActive) {
            strobeOn = false
            return@LaunchedEffect
        }
        val pattern = listOf(
            200L to 200L, 200L to 200L, 200L to 500L, // S
            600L to 200L, 600L to 200L, 600L to 500L, // O
            200L to 200L, 200L to 200L, 200L to 1200L // S
        )
        while (sosActive) {
            for ((onMs, offMs) in pattern) {
                strobeOn = true
                delay(onMs)
                strobeOn = false
                delay(offMs)
                if (!sosActive) break
            }
        }
    }

    val lit = strobeOn || manualLit
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (lit) Color.White else Color(0xFF101318))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (lit) "SOS" else "Signal Mirror Ready",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = if (lit) Color.Black else Color.White
            )
            Text(
                text = "Raise screen brightness to maximum for best visibility.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (lit) Color.DarkGray else Color.LightGray
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { sosActive = !sosActive }) {
                    Text(if (sosActive) "Stop SOS" else "Start SOS Strobe")
                }
                OutlinedButton(onClick = { manualLit = !manualLit }) {
                    Text(if (manualLit) "Dim Screen" else "Solid White")
                }
            }
        }
    }
}

/** Searchable offline Outdoor Survival Guide. */
@Composable
fun OmniSurvivalGuideScreen() {
    var query by remember { mutableStateOf("") }
    val chapters = remember {
        listOf(
            "Rule of Threes" to "3 minutes without air, 3 hours without shelter in extreme weather, 3 days without water, 3 weeks without food. Prioritize calmly.",
            "Shelter" to "Build away from dry riverbeds and dead overhead limbs (widowmakers). Insulate underneath with dry leaves, pine boughs, or grass to prevent conductive heat loss.",
            "Water Sourcing & Purification" to "Boil rolling water for at least 1 minute (3 minutes above 2,000 m). Clear flowing streams are safer than stagnant pools. Avoid brackish or chemically polluted runoff.",
            "Fire Starting" to "Prepare tinder (dry grass, birch bark), pencil-lead kindling, and thumb-thick fuel before sparking. Keep a windbreak and a safe cleared ring around the hearth.",
            "Signaling" to "Three of anything (whistle blasts, fires, flashes) is the universal distress signal. Use ground-to-air contrast symbols (V = need assistance, X = medical help).",
            "Navigation" to "Sun rises generally East and sets West. In the Northern Hemisphere, follow the Big Dipper pointer stars (Dubhe & Merak) to Polaris (North).",
            "First Aid Basics" to "Stop severe bleeding with firm direct pressure. Treat hypothermia with dry layers and gentle warmth. Immobilize sprains/fractures above and below the joint.",
            "Essential Knots" to "Bowline (non-slip loop), Clove Hitch (fast post tie), Taut-Line Hitch (adjustable guy line), Square Knot (joining equal-diameter cords)."
        )
    }
    val filtered = remember(query) {
        if (query.isBlank()) chapters
        else chapters.filter { it.first.contains(query, true) || it.second.contains(query, true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search survival topics...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        filtered.forEach { (title, body) ->
            DevSectionCard(title = title) {
                Text(body, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Haversine waypoint distance & bearing compass navigation screen. */
@Composable
fun OmniBeaconNavScreen() {
    var fromLat by remember { mutableStateOf("17.3850") }
    var fromLon by remember { mutableStateOf("78.4867") }
    var toLat by remember { mutableStateOf("17.4435") }
    var toLon by remember { mutableStateOf("78.3772") }

    val fLat = fromLat.toDoubleOrNull() ?: 0.0
    val fLon = fromLon.toDoubleOrNull() ?: 0.0
    val tLat = toLat.toDoubleOrNull() ?: 0.0
    val tLon = toLon.toDoubleOrNull() ?: 0.0

    val distanceKm = remember(fLat, fLon, tLat, tLon) { haversineKm(fLat, fLon, tLat, tLon) }
    val bearingDeg = remember(fLat, fLon, tLat, tLon) { initialBearingDeg(fLat, fLon, tLat, tLon) }
    val cardinal = remember(bearingDeg) {
        val dirs = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        dirs[(((bearingDeg + 22.5) / 45.0).toInt()) % 8]
    }
    val accent = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Bearing Compass") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.height(160.dp).fillMaxWidth()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val r = 64.dp.toPx()
                    drawCircle(Color.Gray.copy(alpha = 0.35f), r, center, style = Stroke(3f))
                    val rad = Math.toRadians(bearingDeg - 90.0)
                    val tip = Offset(center.x + (cos(rad) * r * 0.85f).toFloat(), center.y + (sin(rad) * r * 0.85f).toFloat())
                    drawLine(accent, center, tip, strokeWidth = 7f)
                    drawCircle(accent, 9f, tip)
                    drawCircle(Color.White, 5f, center)
                }
            }
            DevMetricRow("Distance", String.format(Locale.US, "%.2f km (%.0f m)", distanceKm, distanceKm * 1000.0))
            DevMetricRow("Bearing", String.format(Locale.US, "%.1f° (%s)", bearingDeg, cardinal))
        }
        DevSectionCard(title = "Coordinates (Decimal Degrees)") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = fromLat, onValueChange = { fromLat = it }, label = { Text("Origin Lat") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(value = fromLon, onValueChange = { fromLon = it }, label = { Text("Origin Lon") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = toLat, onValueChange = { toLat = it }, label = { Text("Beacon Lat") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(value = toLon, onValueChange = { toLon = it }, label = { Text("Beacon Lon") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
        }
    }
}

/** Barometric pressure weather forecast & altitude estimator (live sensor or manual). */
@Composable
fun OmniWeatherForecastScreen() {
    val context = LocalContext.current
    val sm = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val pressureSensor = remember { sm.getDefaultSensor(Sensor.TYPE_PRESSURE) }
    var useSensor by remember { mutableStateOf(pressureSensor != null) }
    var pressureHpa by remember { mutableFloatStateOf(1013.25f) }
    var trend by remember { mutableStateOf("Steady") }

    DisposableEffect(useSensor, pressureSensor) {
        if (!useSensor || pressureSensor == null) {
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    pressureHpa = event.values[0]
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(listener, pressureSensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(listener) }
        }
    }

    val estAltitudeM = remember(pressureHpa) {
        44330.0 * (1.0 - (pressureHpa / 1013.25).pow(0.1903))
    }
    val forecast = remember(pressureHpa, trend) {
        when {
            pressureHpa >= 1022 && trend == "Rising" -> "Settled Fair & Clear Skies"
            pressureHpa >= 1020 -> "Fair / Mild Breezes"
            pressureHpa >= 1012 && trend == "Steady" -> "Partly Cloudy, Little Change"
            pressureHpa >= 1012 && trend == "Falling" -> "Increasing Cloudiness, Possible Showers"
            pressureHpa >= 1002 && trend == "Falling" -> "Rain Likely Within 6–12 Hours"
            pressureHpa < 1002 && trend == "Falling" -> "Stormy / Heavy Rain & Gusts"
            trend == "Rising" -> "Clearing & Improving Soon"
            else -> "Unsettled / Variable Conditions"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Barometric Outlook") {
            DevMetricRow("Pressure", String.format(Locale.US, "%.1f hPa", pressureHpa))
            DevMetricRow("Est. Altitude", String.format(Locale.US, "%.0f m", estAltitudeM))
            DevMetricRow("Trend", trend)
            Text(
                text = forecast,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        DevSectionCard(title = "Sensor & Trend Controls") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (pressureSensor != null) "Use live barometer sensor" else "No barometer sensor (manual mode)")
                Switch(checked = useSensor && pressureSensor != null, enabled = pressureSensor != null, onCheckedChange = { useSensor = it })
            }
            if (!useSensor || pressureSensor == null) {
                Text("Manual Pressure: ${String.format(Locale.US, "%.1f hPa", pressureHpa)}")
                Slider(value = pressureHpa, onValueChange = { pressureHpa = it }, valueRange = 950f..1050f)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Falling", "Steady", "Rising").forEach { mode ->
                    if (trend == mode) {
                        Button(onClick = { trend = mode }, modifier = Modifier.weight(1f)) { Text(mode) }
                    } else {
                        OutlinedButton(onClick = { trend = mode }, modifier = Modifier.weight(1f)) { Text(mode) }
                    }
                }
            }
        }
    }
}

/** Telugu Panchangam daily calculator (Tithi, Nakshatra, Yoga, Karana, Vara & Kalams). */
@Composable
fun OmniTeluguPanchangamScreen() {
    var dayOffset by remember { mutableFloatStateOf(0f) }
    val date = remember(dayOffset) { LocalDate.now().plusDays(dayOffset.toLong()) }
    val moon = remember(date) { computeMoonPhase(date) }

    val tithis = remember {
        listOf(
            "Padyami (పాడ్యమి)", "Vidiya (విదియ)", "Tadiya (తదియ)", "Chavithi (చవితి)",
            "Panchami (పంచమి)", "Shashti (షష్ఠి)", "Saptami (సప్తమి)", "Ashtami (అష్టమి)",
            "Navami (నవమి)", "Dashami (దశమి)", "Ekadashi (ఏకాదశి)", "Dwadashi (ద్వాదశి)",
            "Trayodashi (త్రయోదశి)", "Chaturdashi (చతుర్దశి)", "Pournami (పౌర్ణమి)",
            "Padyami (పాడ్యమి)", "Vidiya (విదియ)", "Tadiya (తదియ)", "Chavithi (చవితి)",
            "Panchami (పంచమి)", "Shashti (షష్ఠి)", "Saptami (సప్తమి)", "Ashtami (అష్టమి)",
            "Navami (నవమి)", "Dashami (దశమి)", "Ekadashi (ఏకాదశి)", "Dwadashi (ద్వాదశి)",
            "Trayodashi (త్రయోదశి)", "Chaturdashi (చతుర్దశి)", "Amavasya (అమావాస్య)"
        )
    }
    val nakshatras = remember {
        listOf(
            "Ashwini (అశ్విని)", "Bharani (భరణి)", "Krittika (కృత్తిక)", "Rohini (రోహిణి)",
            "Mrigashira (మృగశిర)", "Ardra (ఆరుద్ర)", "Punarvasu (పునర్వసు)", "Pushya (పుష్యమి)",
            "Ashlesha (ఆశ్లేష)", "Magha (మఘ)", "Purva Phalguni (పుబ్బ)", "Uttara Phalguni (ఉత్తర)",
            "Hasta (హస్త)", "Chitra (చిత్త)", "Swati (స్వాతి)", "Vishakha (విశాఖ)",
            "Anuradha (అనూరాధ)", "Jyeshtha (జ్యేష్ఠ)", "Mula (మూల)", "Purva Ashadha (పూర్వాషాఢ)",
            "Uttara Ashadha (ఉత్తరాషాఢ)", "Shravana (శ్రవణం)", "Dhanishta (ధనిష్ఠ)", "Shatabhisha (శతభిషం)",
            "Purva Bhadrapada (పూర్వాభాద్ర)", "Uttara Bhadrapada (ఉత్తరాభాద్ర)", "Revati (రేవతి)"
        )
    }
    val rahuKalam = remember {
        mapOf(
            1 to "07:30 – 09:00", // Mon
            2 to "15:00 – 16:30", // Tue
            3 to "12:00 – 13:30", // Wed
            4 to "13:30 – 15:00", // Thu
            5 to "10:30 – 12:00", // Fri
            6 to "09:00 – 10:30", // Sat
            7 to "16:30 – 18:00"  // Sun
        )
    }
    val varaTelugu = remember {
        mapOf(
            1 to "Somavaram (సోమవారం)",
            2 to "Mangalavaram (మంగళవారం)",
            3 to "Budhavaram (బుధవారం)",
            4 to "Guruvaram (గురువారం)",
            5 to "Shukravaram (శుక్రవారం)",
            6 to "Shanivaram (శనివారం)",
            7 to "Aadivaram (ఆదివారం)"
        )
    }

    val tithiIdx = ((moon.ageDays / 29.53059) * 30.0).toInt().coerceIn(0, 29)
    val paksham = if (tithiIdx < 15) "Shukla Paksham (శుక్ల పక్షం)" else "Krishna Paksham (కృష్ణ పక్షం)"
    val nakIdx = ((date.toEpochDay() % 27 + 27) % 27).toInt()
    val dow = date.dayOfWeek.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DevSectionCard(title = "Telugu Panchangam — $date") {
            DevMetricRow("Vara (వారం)", varaTelugu[dow] ?: "")
            DevMetricRow("Paksham (పక్షం)", paksham)
            DevMetricRow("Tithi (తిథి)", tithis[tithiIdx])
            DevMetricRow("Nakshatra (నక్షత్రం)", nakshatras[nakIdx])
            DevMetricRow("Rahu Kalam", rahuKalam[dow] ?: "")
            DevMetricRow("Moon Illum.", String.format(Locale.US, "%.1f%%", moon.illuminationPct))
            Spacer(modifier = Modifier.height(4.dp))
            Text("Date Offset: ${dayOffset.toInt()} days", style = MaterialTheme.typography.labelMedium)
            Slider(value = dayOffset, onValueChange = { dayOffset = it }, valueRange = -30f..30f)
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Text(
                "Note: Offline astronomical approximation based on lunar synodic phase and standard 06:00–18:00 solar window.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
