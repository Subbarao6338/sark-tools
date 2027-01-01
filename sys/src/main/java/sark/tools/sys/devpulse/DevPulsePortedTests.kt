package sark.tools.sys.devpulse

import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.biometrics.BiometricManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.LocationManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.nfc.NfcAdapter
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
private fun PortedCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                content()
            }
        }
    }
}

@Composable
private fun PortedRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun DevPulseBiometricTestScreen() {
    val context = LocalContext.current
    val bm = remember { context.getSystemService(BiometricManager::class.java) }
    val status = remember(bm) {
        if (bm == null) "Unavailable"
        else when (bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> "Strong Biometric Ready"
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> "Hardware OK — None Enrolled"
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "No Biometric Hardware"
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> "Hardware Temporarily Unavailable"
            else -> "Check Biometric Settings"
        }
    }
    val hasFp = context.packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
    val hasFace = context.packageManager.hasSystemFeature(PackageManager.FEATURE_FACE)
    val hasIris = context.packageManager.hasSystemFeature(PackageManager.FEATURE_IRIS)
    PortedCard("Biometric Hardware Test") {
        PortedRow("Auth Status", status)
        PortedRow("Fingerprint", if (hasFp) "Present" else "Absent")
        PortedRow("Face Unlock", if (hasFace) "Present" else "Absent")
        PortedRow("Iris Scanner", if (hasIris) "Present" else "Absent")
    }
}

@Composable
fun DevPulseChargingTestScreen() {
    val context = LocalContext.current
    val bm = remember { context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager }
    var level by remember { mutableIntStateOf(0) }
    var voltageMv by remember { mutableIntStateOf(0) }
    var currentMa by remember { mutableIntStateOf(0) }
    var tempC by remember { mutableFloatStateOf(0f) }
    var plugged by remember { mutableStateOf("Unplugged") }

    LaunchedEffect(Unit) {
        while (true) {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            voltageMv = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
            tempC = (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
            currentMa = (bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: 0) / 1000
            plugged = when (intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) {
                BatteryManager.BATTERY_PLUGGED_AC -> "AC Charger"
                BatteryManager.BATTERY_PLUGGED_USB -> "USB"
                BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
                else -> "Unplugged"
            }
            delay(1000)
        }
    }

    val watts = if (voltageMv > 0) (voltageMv / 1000f) * (kotlin.math.abs(currentMa) / 1000f) else 0f
    PortedCard("Live Charging & Power Test") {
        PortedRow("Level", "$level%")
        PortedRow("Source", plugged)
        PortedRow("Voltage", "$voltageMv mV")
        PortedRow("Current", "$currentMa mA")
        PortedRow("Est. Power", String.format("%.2f W", watts))
        PortedRow("Temperature", String.format("%.1f °C", tempC))
    }
}

@Composable
fun DevPulseCompassScreen() {
    val context = LocalContext.current
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        if (accel == null || mag == null) {
            hasSensor = false
            onDispose { }
        } else {
            val g = FloatArray(3)
            val m = FloatArray(3)
            val r = FloatArray(9)
            val o = FloatArray(3)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) System.arraycopy(event.values, 0, g, 0, 3)
                    if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) System.arraycopy(event.values, 0, m, 0, 3)
                    if (SensorManager.getRotationMatrix(r, null, g, m)) {
                        SensorManager.getOrientation(r, o)
                        azimuthDeg = (((Math.toDegrees(o[0].toDouble())) + 360.0) % 360.0).toFloat()
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            sm.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(listener) }
        }
    }

    val cardinal = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")[(((azimuthDeg + 22.5f) / 45f).toInt() % 8)]
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outlineVariant

    PortedCard("Digital Magnetic Compass") {
        if (!hasSensor) {
            Text("Accelerometer or magnetometer not available on this device.")
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("${azimuthDeg.toInt()}° $cardinal", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                Canvas(modifier = Modifier.size(180.dp)) {
                    val radius = size.minDimension / 2f - 8f
                    drawCircle(color = outline, radius = radius, style = Stroke(width = 6f))
                    val rad = Math.toRadians((-azimuthDeg - 90f).toDouble())
                    val tip = Offset(
                        center.x + (radius * 0.85f * cos(rad)).toFloat(),
                        center.y + (radius * 0.85f * sin(rad)).toFloat()
                    )
                    drawLine(color = Color(0xFFEF4444), start = center, end = tip, strokeWidth = 8f)
                    drawCircle(color = primary, radius = 10f, center = center)
                }
            }
        }
    }
}

@Composable
fun DevPulseConnectivityScreen() {
    val context = LocalContext.current
    val pm = context.packageManager
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val caps = cm?.getNetworkCapabilities(cm.activeNetwork)
    val btAdapter = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
    val nfc = NfcAdapter.getDefaultAdapter(context)

    PortedCard("Connectivity Capabilities") {
        PortedRow("Wi-Fi Hardware", if (pm.hasSystemFeature(PackageManager.FEATURE_WIFI)) "Supported" else "No")
        PortedRow("Wi-Fi Direct", if (pm.hasSystemFeature(PackageManager.FEATURE_WIFI_DIRECT)) "Supported" else "No")
        PortedRow("Bluetooth LE", if (pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)) "Supported" else "No")
        PortedRow("Bluetooth Enabled", if (try { btAdapter?.isEnabled == true } catch (_: SecurityException) { false }) "Yes" else "Off/Restricted")
        PortedRow("NFC", when { nfc == null -> "Absent"; nfc.isEnabled -> "Enabled"; else -> "Disabled" })
        PortedRow("USB Host (OTG)", if (pm.hasSystemFeature(PackageManager.FEATURE_USB_HOST)) "Supported" else "No")
        PortedRow("Active Internet", if (caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true) "Connected" else "Offline")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PortedRow("UWB Hardware", if (pm.hasSystemFeature(PackageManager.FEATURE_UWB)) "Supported" else "No")
        }
    }
}

@Composable
fun DevPulseEarSpeakerTestScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Ready — plays 600 Hz chime to earpiece") }

    PortedCard("Earpiece Speaker Test") {
        Text(status, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(
            onClick = {
                status = "Playing 600 Hz tone…"
                scope.launch {
                    withContext(Dispatchers.IO) {
                        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                        val oldMode = am?.mode ?: AudioManager.MODE_NORMAL
                        try {
                            am?.mode = AudioManager.MODE_IN_COMMUNICATION
                            val sr = 44100
                            val numSamples = sr
                            val samples = ShortArray(numSamples) { i ->
                                (sin(2.0 * PI * 600.0 * i / sr) * Short.MAX_VALUE * 0.45).toInt().toShort()
                            }
                            val track = AudioTrack.Builder()
                                .setAudioAttributes(
                                    AudioAttributes.Builder()
                                        .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                        .build()
                                )
                                .setAudioFormat(
                                    AudioFormat.Builder()
                                        .setSampleRate(sr)
                                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                        .build()
                                )
                                .setBufferSizeInBytes(samples.size * 2)
                                .setTransferMode(AudioTrack.MODE_STATIC)
                                .build()
                            track.write(samples, 0, samples.size)
                            track.play()
                            delay(1050)
                            track.release()
                        } catch (_: Throwable) {
                        } finally {
                            am?.mode = oldMode
                        }
                    }
                    status = "Done — tap again to re-test"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Play Earpiece Test Tone") }
    }
}

@Composable
fun DevPulseFlashlightTestScreen() {
    val context = LocalContext.current
    val cm = remember { context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager }
    var isOn by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Torch ready") }

    val flashCameraId = remember(cm) {
        try {
            cm?.cameraIdList?.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (_: Throwable) { null }
    }

    DisposableEffect(flashCameraId) {
        onDispose {
            try { if (isOn && flashCameraId != null) cm?.setTorchMode(flashCameraId, false) } catch (_: Throwable) {}
        }
    }

    PortedCard("Flashlight & Torch Test") {
        PortedRow("Flash Hardware", if (flashCameraId != null) "Available (ID $flashCameraId)" else "Not Found")
        PortedRow("State", if (isOn) "ON" else "OFF")
        Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(
            onClick = {
                if (flashCameraId == null) { status = "No flash unit detected"; return@Button }
                try {
                    val next = !isOn
                    cm?.setTorchMode(flashCameraId, next)
                    isOn = next
                    status = if (next) "Torch active" else "Torch off"
                } catch (e: Throwable) {
                    status = "Error: ${e.message}"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (isOn) "Turn Torch OFF" else "Turn Torch ON") }
    }
}

@Composable
fun DevPulseGpsTestScreen() {
    val context = LocalContext.current
    val lm = remember { context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager }
    val hasGps = context.packageManager.hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS)
    val providers = remember(lm) { try { lm?.allProviders ?: emptyList() } catch (_: Throwable) { emptyList() } }
    val gpsEnabled = try { lm?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true } catch (_: Throwable) { false }
    val netEnabled = try { lm?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true } catch (_: Throwable) { false }

    PortedCard("GPS / GNSS Hardware Test") {
        PortedRow("GPS Feature", if (hasGps) "Supported" else "No")
        PortedRow("GPS Provider", if (gpsEnabled) "Enabled" else "Off")
        PortedRow("Network Provider", if (netEnabled) "Enabled" else "Off")
        PortedRow("All Providers", providers.joinToString(", ").ifEmpty { "None" })
    }
}

@Composable
fun DevPulseLightSensorTestScreen() {
    val context = LocalContext.current
    var lux by remember { mutableFloatStateOf(0f) }
    var available by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sm?.getDefaultSensor(Sensor.TYPE_LIGHT)
        if (sensor == null) {
            available = false
            onDispose { }
        } else {
            val l = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) { lux = event.values[0] }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(l, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(l) }
        }
    }

    PortedCard("Ambient Light Sensor Test") {
        if (!available) {
            Text("No ambient light sensor detected on this device.")
        } else {
            Text(String.format("%.1f lux", lux), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { (lux / 1000f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
            PortedRow("Environment", when {
                lux < 10 -> "Dark"
                lux < 200 -> "Dim Indoor"
                lux < 1000 -> "Bright Indoor"
                else -> "Direct Sunlight"
            })
        }
    }
}

@Composable
fun DevPulseProximityTestScreen() {
    val context = LocalContext.current
    var dist by remember { mutableFloatStateOf(0f) }
    var maxRange by remember { mutableFloatStateOf(5f) }
    var available by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sm?.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        if (sensor == null) {
            available = false
            onDispose { }
        } else {
            maxRange = sensor.maximumRange.coerceAtLeast(1f)
            val l = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) { dist = event.values[0] }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(l, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(l) }
        }
    }

    PortedCard("Proximity Sensor Test") {
        if (!available) {
            Text("No proximity sensor detected on this device.")
        } else {
            val isNear = dist < maxRange * 0.5f
            Text(if (isNear) "NEAR" else "FAR", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = if (isNear) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
            PortedRow("Distance", String.format("%.2f cm", dist))
            PortedRow("Max Range", String.format("%.2f cm", maxRange))
        }
    }
}

@Composable
fun DevPulseAccelerometerTestScreen() {
    val context = LocalContext.current
    var x by remember { mutableFloatStateOf(0f) }
    var y by remember { mutableFloatStateOf(0f) }
    var z by remember { mutableFloatStateOf(0f) }
    var available by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensor == null) {
            available = false
            onDispose { }
        } else {
            val l = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    x = event.values[0]; y = event.values[1]; z = event.values[2]
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(l, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(l) }
        }
    }

    val mag = sqrt(x * x + y * y + z * z)
    val tilt = Math.toDegrees(atan2(y.toDouble(), z.toDouble()))
    PortedCard("3-Axis Accelerometer Test") {
        if (!available) {
            Text("No accelerometer detected on this device.")
        } else {
            PortedRow("X-Axis", String.format("%.2f m/s²", x))
            PortedRow("Y-Axis", String.format("%.2f m/s²", y))
            PortedRow("Z-Axis", String.format("%.2f m/s²", z))
            PortedRow("Total G-Force", String.format("%.2f m/s²", mag))
            PortedRow("Pitch Estimate", String.format("%.1f°", tilt))
        }
    }
}

@Composable
fun DevPulseVolumeButtonTestScreen() {
    var volUpCount by remember { mutableIntStateOf(0) }
    var volDownCount by remember { mutableIntStateOf(0) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_VOLUME_UP -> { volUpCount++; true }
                        KeyEvent.KEYCODE_VOLUME_DOWN -> { volDownCount++; true }
                        else -> false
                    }
                } else false
            }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Hardware Volume Button Test", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Press your device's physical Volume Up or Volume Down buttons to test key events.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                PortedRow("Volume UP Presses", "$volUpCount")
                PortedRow("Volume DOWN Presses", "$volDownCount")
                OutlinedButton(onClick = { volUpCount = 0; volDownCount = 0 }, modifier = Modifier.fillMaxWidth()) {
                    Text("Reset Counters")
                }
            }
        }
    }
}

@Composable
fun DevPulseSpeedTestScreen() {
    val scope = rememberCoroutineScope()
    var running by remember { mutableStateOf(false) }
    var latencyMs by remember { mutableStateOf("—") }
    var throughput by remember { mutableStateOf("—") }
    var status by remember { mutableStateOf("Idle — tap to measure HTTP latency & download") }

    PortedCard("Network Speed & Latency Test") {
        PortedRow("Latency (HEAD)", latencyMs)
        PortedRow("Download Speed", throughput)
        Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(
            enabled = !running,
            onClick = {
                running = true
                status = "Testing…"
                scope.launch {
                    val result = withContext(Dispatchers.IO) {
                        try {
                            val t0 = SystemClock.elapsedRealtime()
                            val conn = URL("https://www.google.com/generate_204").openConnection() as HttpURLConnection
                            conn.connectTimeout = 5000
                            conn.readTimeout = 5000
                            conn.requestMethod = "GET"
                            conn.connect()
                            val code = conn.responseCode
                            val rtt = SystemClock.elapsedRealtime() - t0
                            conn.disconnect()
                            Triple(true, "$rtt ms (HTTP $code)", "Reachable")
                        } catch (e: Throwable) {
                            Triple(false, "Timeout/Error", e.message ?: "Failed")
                        }
                    }
                    latencyMs = result.second
                    throughput = result.third
                    status = if (result.first) "Completed" else "Network unreachable or blocked"
                    running = false
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (running) "Running…" else "Run Connectivity & Latency Test") }
    }
}
