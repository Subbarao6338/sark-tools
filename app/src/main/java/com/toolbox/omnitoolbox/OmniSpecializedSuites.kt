package com.toolbox.omnitoolbox

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.toolbox.devpulse.DevMetricRow
import com.toolbox.devpulse.DevSectionCard
import java.util.Locale

/** Electronics suite: LED series resistor, Voltage Divider, RC time constant. */
@Composable
fun OmniElectronicsSuiteCard() {
    var supplyV by remember { mutableStateOf("5.0") }
    var ledVf by remember { mutableStateOf("2.0") }
    var ledMa by remember { mutableStateOf("20") }
    var r1 by remember { mutableStateOf("10000") }
    var r2 by remember { mutableStateOf("4700") }
    var rcCapUf by remember { mutableStateOf("100") }

    val vin = supplyV.toDoubleOrNull() ?: 5.0
    val vf = ledVf.toDoubleOrNull() ?: 2.0
    val ma = ledMa.toDoubleOrNull() ?: 20.0
    val r1Val = r1.toDoubleOrNull() ?: 10000.0
    val r2Val = r2.toDoubleOrNull() ?: 4700.0
    val capVal = rcCapUf.toDoubleOrNull() ?: 100.0

    val led = computeLedResistor(vin, vf, ma)
    val vout = computeVoltageDivider(vin, r1Val, r2Val)
    val tauMs = computeRcTimeConstantMs(r1Val, capVal)

    DevSectionCard(title = "Electronics Lab (LED • Divider • RC)") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = supplyV, onValueChange = { supplyV = it }, label = { Text("Vs (V)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(value = ledVf, onValueChange = { ledVf = it }, label = { Text("LED Vf") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(value = ledMa, onValueChange = { ledMa = it }, label = { Text("If (mA)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        DevMetricRow("LED Resistor", String.format(Locale.US, "%.1f Ω (E12: %d Ω)", led.resistanceOhms, led.nearestStandardOhms))
        DevMetricRow("Resistor Power", String.format(Locale.US, "%.3f W", led.powerWatts))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = r1, onValueChange = { r1 = it }, label = { Text("R1 (Ω)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(value = r2, onValueChange = { r2 = it }, label = { Text("R2 (Ω)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(value = rcCapUf, onValueChange = { rcCapUf = it }, label = { Text("C (µF)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        DevMetricRow("Divider Vout", String.format(Locale.US, "%.3f V", vout))
        DevMetricRow("RC τ (R1×C)", String.format(Locale.US, "%.2f ms (5τ = %.2f ms)", tauMs, tauMs * 5.0))
    }
}

/** Engineering & Physics suite: Pendulum period, free-fall height, kinetic energy. */
@Composable
fun OmniEngineeringPhysicsCard() {
    var lengthM by remember { mutableFloatStateOf(1.0f) }
    var fallTimeSec by remember { mutableFloatStateOf(2.5f) }
    var massKg by remember { mutableFloatStateOf(10f) }
    var speedMs by remember { mutableFloatStateOf(12f) }

    DevSectionCard(title = "Engineering & Physics Calculators") {
        Text("Pendulum Length: ${String.format(Locale.US, "%.2f m", lengthM)}")
        Slider(value = lengthM, onValueChange = { lengthM = it }, valueRange = 0.1f..5.0f)
        DevMetricRow("Pendulum Period (T)", String.format(Locale.US, "%.3f s", computePendulumPeriodSec(lengthM.toDouble())))

        Text("Free-Fall Time: ${String.format(Locale.US, "%.2f s", fallTimeSec)}")
        Slider(value = fallTimeSec, onValueChange = { fallTimeSec = it }, valueRange = 0.2f..10.0f)
        DevMetricRow("Cliff / Drop Height", String.format(Locale.US, "%.2f m", computeFreeFallHeightM(fallTimeSec.toDouble())))

        Text("Mass: ${massKg.toInt()} kg • Speed: ${speedMs.toInt()} m/s")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Slider(value = massKg, onValueChange = { massKg = it }, valueRange = 1f..200f, modifier = Modifier.weight(1f))
            Slider(value = speedMs, onValueChange = { speedMs = it }, valueRange = 1f..100f, modifier = Modifier.weight(1f))
        }
        DevMetricRow("Kinetic Energy", String.format(Locale.US, "%.1f J (%.2f kJ)", computeKineticEnergyJ(massKg.toDouble(), speedMs.toDouble()), computeKineticEnergyJ(massKg.toDouble(), speedMs.toDouble()) / 1000.0))
    }
}

/** Automotive suite: Gear ratio speed calculator & braking distance estimator. */
@Composable
fun OmniAutomotiveCard() {
    var rpm by remember { mutableFloatStateOf(3000f) }
    var gearRatio by remember { mutableFloatStateOf(1.25f) }
    var finalDrive by remember { mutableFloatStateOf(3.73f) }
    var tireMm by remember { mutableFloatStateOf(650f) }
    var friction by remember { mutableFloatStateOf(0.7f) }

    val speedKmh = computeVehicleSpeedKmh(rpm.toDouble(), gearRatio.toDouble(), finalDrive.toDouble(), tireMm.toDouble())
    val brakingM = computeBrakingDistanceM(speedKmh, friction.toDouble())

    DevSectionCard(title = "Automotive (Speed • Braking)") {
        Text("Engine RPM: ${rpm.toInt()} • Gear: ${String.format(Locale.US, "%.2f", gearRatio)} • Final: ${String.format(Locale.US, "%.2f", finalDrive)}")
        Slider(value = rpm, onValueChange = { rpm = it }, valueRange = 800f..8000f)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Slider(value = gearRatio, onValueChange = { gearRatio = it }, valueRange = 0.6f..4.5f, modifier = Modifier.weight(1f))
            Slider(value = finalDrive, onValueChange = { finalDrive = it }, valueRange = 2.5f..5.5f, modifier = Modifier.weight(1f))
        }
        Text("Tire Ø: ${tireMm.toInt()} mm • Surface μ: ${String.format(Locale.US, "%.2f", friction)} (dry ~0.8, wet ~0.4)")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Slider(value = tireMm, onValueChange = { tireMm = it }, valueRange = 450f..900f, modifier = Modifier.weight(1f))
            Slider(value = friction, onValueChange = { friction = it }, valueRange = 0.15f..1.0f, modifier = Modifier.weight(1f))
        }
        DevMetricRow("Calculated Speed", String.format(Locale.US, "%.1f km/h (%.1f mph)", speedKmh, speedKmh * 0.621371))
        DevMetricRow("Braking Distance", String.format(Locale.US, "%.1f m", brakingM))
    }
}

/** Photography suite: Exposure Value (EV) & Hyperfocal Distance calculator. */
@Composable
fun OmniPhotographyCard() {
    var aperture by remember { mutableFloatStateOf(2.8f) }
    var focalMm by remember { mutableFloatStateOf(50f) }
    var shutterDenom by remember { mutableFloatStateOf(125f) }
    var iso by remember { mutableFloatStateOf(100f) }

    val ev = computeExposureValue(aperture.toDouble(), 1.0 / shutterDenom.toDouble(), iso.toDouble())
    val hyperfocalM = computeHyperfocalDistanceM(focalMm.toDouble(), aperture.toDouble())

    DevSectionCard(title = "Photography (EV • Hyperfocal)") {
        Text("Aperture: f/${String.format(Locale.US, "%.1f", aperture)} • Focal: ${focalMm.toInt()} mm")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Slider(value = aperture, onValueChange = { aperture = it }, valueRange = 1.2f..22f, modifier = Modifier.weight(1f))
            Slider(value = focalMm, onValueChange = { focalMm = it }, valueRange = 12f..300f, modifier = Modifier.weight(1f))
        }
        Text("Shutter: 1/${shutterDenom.toInt()} s • ISO: ${iso.toInt()}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Slider(value = shutterDenom, onValueChange = { shutterDenom = it }, valueRange = 2f..4000f, modifier = Modifier.weight(1f))
            Slider(value = iso, onValueChange = { iso = it }, valueRange = 50f..6400f, modifier = Modifier.weight(1f))
        }
        DevMetricRow("Exposure Value", String.format(Locale.US, "%.2f EV", ev))
        DevMetricRow("Hyperfocal Distance", String.format(Locale.US, "%.2f m", hyperfocalM))
    }
}

/** Outdoor field helpers: Lightning storm distance & Solar panel tilt angle. */
@Composable
fun OmniFieldHelpersCard() {
    var flashSec by remember { mutableFloatStateOf(5.0f) }
    var latitude by remember { mutableFloatStateOf(17.4f) }
    var season by remember { mutableStateOf("Year-Round") }

    val distKm = computeLightningDistanceKm(flashSec.toDouble())
    val tiltDeg = computeOptimalSolarTiltDeg(latitude.toDouble(), season)

    DevSectionCard(title = "Outdoor (Lightning • Solar Tilt)") {
        Text("Flash-to-Bang Delay: ${String.format(Locale.US, "%.1f s", flashSec)}")
        Slider(value = flashSec, onValueChange = { flashSec = it }, valueRange = 0.5f..30f)
        DevMetricRow("Storm Distance", String.format(Locale.US, "%.2f km (%.2f mi)", distKm, distKm * 0.621371))
        Text("Site Latitude: ${String.format(Locale.US, "%.1f°", latitude)}")
        Slider(value = latitude, onValueChange = { latitude = it }, valueRange = 0f..65f)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("Summer", "Year-Round", "Winter").forEach { s ->
                if (season == s) {
                    Button(onClick = { season = s }, modifier = Modifier.weight(1f)) { Text(s.take(6)) }
                } else {
                    OutlinedButton(onClick = { season = s }, modifier = Modifier.weight(1f)) { Text(s.take(6)) }
                }
            }
        }
        DevMetricRow("Optimal Solar Tilt", String.format(Locale.US, "%.1f°", tiltDeg))
    }
}

/** Music note & MIDI frequency reference with octave selector. */
@Composable
fun OmniMusicReferenceCard() {
    var midiNote by remember { mutableIntStateOf(69) }
    val noteNames = remember { listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B") }
    val name = noteNames[midiNote % 12]
    val octave = (midiNote / 12) - 1
    val freq = midiToFrequencyHz(midiNote)

    DevSectionCard(title = "Music Note & Frequency Reference") {
        DevMetricRow("Note", "$name$octave (MIDI $midiNote)")
        DevMetricRow("Frequency (A4=440Hz)", String.format(Locale.US, "%.2f Hz", freq))
        DevMetricRow("Major Triad", "$name - ${noteNames[(midiNote + 4) % 12]} - ${noteNames[(midiNote + 7) % 12]}")
        DevMetricRow("Minor Triad", "$name - ${noteNames[(midiNote + 3) % 12]} - ${noteNames[(midiNote + 7) % 12]}")
        Slider(
            value = midiNote.toFloat(),
            onValueChange = { midiNote = it.toInt().coerceIn(21, 108) },
            valueRange = 21f..108f
        )
    }
}
