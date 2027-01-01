package com.toolbox.omnitoolbox

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.toolbox.devpulse.DevMetricRow
import com.toolbox.devpulse.DevSectionCard
import java.util.Locale

// --- Pure helpers for Food & Sports (also JVM-testable) ---
fun computeBakersHydrationPct(flourGrams: Double, waterGrams: Double): Double {
    if (flourGrams <= 0.0) return 0.0
    return (waterGrams / flourGrams) * 100.0
}

fun computeCoffeeWaterGrams(coffeeGrams: Double, ratio: Double): Double {
    if (coffeeGrams <= 0.0 || ratio <= 0.0) return 0.0
    return coffeeGrams * ratio
}

fun celsiusToGasMark(tempC: Double): String = when {
    tempC < 130 -> "Below 1"
    tempC < 145 -> "1"
    tempC < 160 -> "2"
    tempC < 175 -> "3"
    tempC < 185 -> "4"
    tempC < 195 -> "5"
    tempC < 210 -> "6"
    tempC < 225 -> "7"
    tempC < 235 -> "8"
    else -> "9+"
}

fun computeCooperVo2Max(distanceMeters12Min: Double): Double {
    return ((distanceMeters12Min - 504.9) / 44.73).coerceAtLeast(0.0)
}

fun computeOneRepMaxEpley(weightKg: Double, reps: Int): Double {
    if (weightKg <= 0.0 || reps <= 0) return 0.0
    if (reps == 1) return weightKg
    return weightKg * (1.0 + reps / 30.0)
}

fun computeOneRepMaxBrzycki(weightKg: Double, reps: Int): Double {
    if (weightKg <= 0.0 || reps <= 0) return 0.0
    if (reps >= 37) return weightKg
    return weightKg * (36.0 / (37.0 - reps))
}

fun computeKarvonenZoneBpm(maxHr: Int, restingHr: Int, intensityPct: Double): Int {
    val hrr = (maxHr - restingHr).coerceAtLeast(0)
    return (restingHr + hrr * intensityPct).toInt()
}

/** Food & Cooking suite: Baker's hydration, coffee brew ratio, oven temp & gas mark. */
@Composable
fun OmniFoodCookingCard() {
    var flourG by remember { mutableStateOf("500") }
    var waterG by remember { mutableStateOf("350") }
    var coffeeG by remember { mutableStateOf("18") }
    var brewMode by remember { mutableStateOf("Pour-Over") }
    var ovenC by remember { mutableFloatStateOf(180f) }

    val flour = flourG.toDoubleOrNull() ?: 500.0
    val water = waterG.toDoubleOrNull() ?: 350.0
    val coffee = coffeeG.toDoubleOrNull() ?: 18.0
    val ratio = when (brewMode) {
        "Espresso" -> 2.0
        "French Press" -> 15.0
        "Cold Brew" -> 8.0
        else -> 16.0
    }
    val ovenF = ovenC * 9f / 5f + 32f

    DevSectionCard(title = "Food & Cooking (Hydration • Coffee • Oven)") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = flourG, onValueChange = { flourG = it }, label = { Text("Flour (g)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(value = waterG, onValueChange = { waterG = it }, label = { Text("Water (g)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        DevMetricRow("Dough Hydration", String.format(Locale.US, "%.1f%%", computeBakersHydrationPct(flour, water)))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("Pour-Over", "Espresso", "French Press", "Cold Brew").forEach { mode ->
                if (brewMode == mode) {
                    Button(onClick = { brewMode = mode }, modifier = Modifier.weight(1f)) { Text(mode.take(5), maxLines = 1) }
                } else {
                    OutlinedButton(onClick = { brewMode = mode }, modifier = Modifier.weight(1f)) { Text(mode.take(5), maxLines = 1) }
                }
            }
        }
        OutlinedTextField(value = coffeeG, onValueChange = { coffeeG = it }, label = { Text("Coffee Dose (g) — ratio 1:${ratio.toInt()}") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        DevMetricRow("Target Brew Water", String.format(Locale.US, "%.0f g / mL", computeCoffeeWaterGrams(coffee, ratio)))
        Text("Oven Temp: ${ovenC.toInt()} °C")
        Slider(value = ovenC, onValueChange = { ovenC = it }, valueRange = 110f..260f)
        DevMetricRow("Conversion", String.format(Locale.US, "%.0f °F • Gas Mark %s", ovenF, celsiusToGasMark(ovenC.toDouble())))
    }
}

/** Sports & Fitness suite: Cooper VO2 Max, One-Rep Max (Epley/Brzycki), Karvonen HR zones. */
@Composable
fun OmniSportsFitnessCard() {
    var cooperMeters by remember { mutableFloatStateOf(2400f) }
    var liftKg by remember { mutableFloatStateOf(80f) }
    var reps by remember { mutableFloatStateOf(5f) }
    var age by remember { mutableFloatStateOf(28f) }
    var restingHr by remember { mutableFloatStateOf(62f) }

    val maxHr = (220 - age.toInt()).coerceAtLeast(100)
    val vo2 = computeCooperVo2Max(cooperMeters.toDouble())
    val epley = computeOneRepMaxEpley(liftKg.toDouble(), reps.toInt())
    val brzycki = computeOneRepMaxBrzycki(liftKg.toDouble(), reps.toInt())

    DevSectionCard(title = "Sports & Fitness (VO2 Max • 1RM • HR Zones)") {
        Text("Cooper 12-min Distance: ${cooperMeters.toInt()} m")
        Slider(value = cooperMeters, onValueChange = { cooperMeters = it }, valueRange = 1000f..4000f)
        DevMetricRow("Est. VO2 Max", String.format(Locale.US, "%.1f mL/kg/min", vo2))

        Text("Lift: ${liftKg.toInt()} kg × ${reps.toInt()} reps")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Slider(value = liftKg, onValueChange = { liftKg = it }, valueRange = 10f..250f, modifier = Modifier.weight(1f))
            Slider(value = reps, onValueChange = { reps = it }, valueRange = 1f..15f, modifier = Modifier.weight(1f))
        }
        DevMetricRow("1RM (Epley / Brzycki)", String.format(Locale.US, "%.1f / %.1f kg", epley, brzycki))

        Text("Age: ${age.toInt()} • Resting HR: ${restingHr.toInt()} bpm (Est. Max $maxHr)")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Slider(value = age, onValueChange = { age = it }, valueRange = 14f..80f, modifier = Modifier.weight(1f))
            Slider(value = restingHr, onValueChange = { restingHr = it }, valueRange = 40f..100f, modifier = Modifier.weight(1f))
        }
        DevMetricRow("Zone 2 (Aerobic 60–70%)", "${computeKarvonenZoneBpm(maxHr, restingHr.toInt(), 0.60)}–${computeKarvonenZoneBpm(maxHr, restingHr.toInt(), 0.70)} bpm")
        DevMetricRow("Zone 4 (Threshold 80–90%)", "${computeKarvonenZoneBpm(maxHr, restingHr.toInt(), 0.80)}–${computeKarvonenZoneBpm(maxHr, restingHr.toInt(), 0.90)} bpm")
    }
}
