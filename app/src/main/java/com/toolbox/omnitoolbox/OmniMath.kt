package com.toolbox.omnitoolbox

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// --- Ballistics ---
data class BallisticsResult(
    val vx: Double,
    val vy: Double,
    val flightTimeSec: Double,
    val rangeM: Double,
    val maxHeightM: Double,
    val impactSpeedMs: Double
)

fun computeBallistics(
    velocityMs: Double,
    angleDeg: Double,
    initialHeightM: Double,
    gravityMs2: Double
): BallisticsResult {
    val g = gravityMs2.coerceAtLeast(0.1)
    val rad = Math.toRadians(angleDeg)
    val vx = velocityMs * cos(rad)
    val vy = velocityMs * sin(rad)
    val disc = (vy * vy + 2.0 * g * initialHeightM).coerceAtLeast(0.0)
    val flightTime = (vy + sqrt(disc)) / g
    val range = vx * flightTime
    val tApex = (vy / g).coerceAtLeast(0.0)
    val maxHeight = initialHeightM + vy * tApex - 0.5 * g * tApex * tApex
    val impactVy = vy - g * flightTime
    return BallisticsResult(
        vx = vx,
        vy = vy,
        flightTimeSec = flightTime,
        rangeM = range,
        maxHeightM = maxHeight,
        impactSpeedMs = sqrt(vx * vx + impactVy * impactVy)
    )
}

// --- Number Theory / Primes ---
fun isPrimeNumber(n: Long): Boolean {
    if (n < 2) return false
    if (n == 2L || n == 3L) return true
    if (n % 2L == 0L || n % 3L == 0L) return false
    var i = 5L
    while (i * i <= n) {
        if (n % i == 0L || n % (i + 2) == 0L) return false
        i += 6L
    }
    return true
}

fun primeFactors(n: Long): List<Long> {
    if (n <= 1L) return emptyList()
    var rem = n
    val out = mutableListOf<Long>()
    var d = 2L
    while (d * d <= rem) {
        while (rem % d == 0L) {
            out.add(d)
            rem /= d
        }
        d = if (d == 2L) 3L else d + 2L
    }
    if (rem > 1) out.add(rem)
    return out
}

fun findNextPrime(n: Long): Long {
    var c = if (n < 2) 2L else n + 1L
    while (!isPrimeNumber(c)) c++
    return c
}

fun findPrevPrime(n: Long): Long {
    var c = n - 1L
    while (c >= 2 && !isPrimeNumber(c)) c--
    return c
}

fun sieveOfEratosthenes(limit: Int): List<Int> {
    if (limit < 2) return emptyList()
    val composite = BooleanArray(limit + 1)
    var p = 2
    while (p * p <= limit) {
        if (!composite[p]) {
            var m = p * p
            while (m <= limit) {
                composite[m] = true
                m += p
            }
        }
        p++
    }
    return (2..limit).filter { !composite[it] }
}

// --- Astronomy ---
data class MoonPhaseInfo(
    val ageDays: Double,
    val illuminationPct: Double,
    val name: String,
    val daysToNew: Double,
    val daysToFull: Double
)

fun computeMoonPhase(date: LocalDate): MoonPhaseInfo {
    val synodic = 29.53058867
    val refNewMoon = LocalDate.of(2000, 1, 6)
    val days = ChronoUnit.DAYS.between(refNewMoon, date).toDouble()
    val age = ((days % synodic) + synodic) % synodic
    val illum = (1.0 - cos(2.0 * PI * age / synodic)) * 50.0
    val name = when {
        age < 1.845 -> "New Moon"
        age < 5.537 -> "Waxing Crescent"
        age < 9.228 -> "First Quarter"
        age < 12.920 -> "Waxing Gibbous"
        age < 16.611 -> "Full Moon"
        age < 20.302 -> "Waning Gibbous"
        age < 23.994 -> "Last Quarter"
        age < 27.685 -> "Waning Crescent"
        else -> "New Moon"
    }
    val toNew = (synodic - age) % synodic
    val toFull = ((synodic / 2.0) - age + synodic) % synodic
    return MoonPhaseInfo(age, illum, name, toNew, toFull)
}

// --- Navigation & Weather ---
fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    return 2 * r * atan2(sqrt(a), sqrt((1 - a).coerceAtLeast(0.0)))
}

fun initialBearingDeg(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val phi1 = Math.toRadians(lat1)
    val phi2 = Math.toRadians(lat2)
    val dLon = Math.toRadians(lon2 - lon1)
    val y = sin(dLon) * cos(phi2)
    val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLon)
    return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
}

fun barometricAltitudeM(pressureHpa: Double, seaLevelHpa: Double = 1013.25): Double {
    if (pressureHpa <= 0.0 || seaLevelHpa <= 0.0) return 0.0
    return 44330.0 * (1.0 - (pressureHpa / seaLevelHpa).pow(0.1903))
}

// --- Electronics ---
data class LedResistorResult(
    val resistanceOhms: Double,
    val powerWatts: Double,
    val nearestStandardOhms: Int
)

fun computeLedResistor(supplyV: Double, forwardV: Double, currentMa: Double): LedResistorResult {
    val amps = (currentMa / 1000.0).coerceAtLeast(1e-6)
    val vDrop = (supplyV - forwardV).coerceAtLeast(0.0)
    val r = vDrop / amps
    val p = vDrop * amps
    val e12 = listOf(10, 12, 15, 18, 22, 27, 33, 39, 47, 56, 68, 82, 100, 120, 150, 180, 220, 270, 330, 390, 470, 560, 680, 820, 1000, 1200, 1500, 2200, 3300, 4700)
    val standard = e12.firstOrNull { it >= r } ?: e12.last()
    return LedResistorResult(r, p, standard)
}

fun computeVoltageDivider(vin: Double, r1Ohms: Double, r2Ohms: Double): Double {
    val total = r1Ohms + r2Ohms
    if (total <= 0.0) return 0.0
    return vin * (r2Ohms / total)
}

fun computeRcTimeConstantMs(resistanceOhms: Double, capacitanceUf: Double): Double {
    return resistanceOhms * (capacitanceUf * 1e-6) * 1000.0
}

// --- Engineering & Physics ---
fun computePendulumPeriodSec(lengthM: Double, gravityMs2: Double = 9.80665): Double {
    if (lengthM <= 0.0 || gravityMs2 <= 0.0) return 0.0
    return 2.0 * PI * sqrt(lengthM / gravityMs2)
}

fun computeFreeFallHeightM(timeSec: Double, gravityMs2: Double = 9.80665): Double {
    if (timeSec <= 0.0) return 0.0
    return 0.5 * gravityMs2 * timeSec * timeSec
}

fun computeKineticEnergyJ(massKg: Double, velocityMs: Double): Double {
    if (massKg <= 0.0) return 0.0
    return 0.5 * massKg * velocityMs * velocityMs
}

// --- Automotive ---
fun computeVehicleSpeedKmh(rpm: Double, gearRatio: Double, finalDrive: Double, tireDiameterMm: Double): Double {
    if (gearRatio <= 0.0 || finalDrive <= 0.0 || tireDiameterMm <= 0.0) return 0.0
    val wheelRpm = rpm / (gearRatio * finalDrive)
    val circumferenceM = PI * (tireDiameterMm / 1000.0)
    return wheelRpm * circumferenceM * 60.0 / 1000.0
}

fun computeBrakingDistanceM(speedKmh: Double, frictionCoeff: Double = 0.7): Double {
    val v = speedKmh / 3.6
    val mu = frictionCoeff.coerceAtLeast(0.05)
    return (v * v) / (2.0 * mu * 9.80665)
}

// --- Photography ---
fun computeExposureValue(aperture: Double, shutterSec: Double, iso: Double = 100.0): Double {
    if (aperture <= 0.0 || shutterSec <= 0.0 || iso <= 0.0) return 0.0
    val ev100 = kotlin.math.ln((aperture * aperture) / shutterSec) / kotlin.math.ln(2.0)
    val isoComp = kotlin.math.ln(iso / 100.0) / kotlin.math.ln(2.0)
    return ev100 - isoComp
}

fun computeHyperfocalDistanceM(focalLengthMm: Double, aperture: Double, cocMm: Double = 0.03): Double {
    if (aperture <= 0.0 || cocMm <= 0.0) return 0.0
    val hMm = (focalLengthMm * focalLengthMm) / (aperture * cocMm) + focalLengthMm
    return hMm / 1000.0
}

// --- Outdoor Field Tools ---
fun computeLightningDistanceKm(flashToBangSec: Double, speedOfSoundMs: Double = 343.0): Double {
    if (flashToBangSec <= 0.0) return 0.0
    return (flashToBangSec * speedOfSoundMs) / 1000.0
}

fun computeOptimalSolarTiltDeg(latitudeDeg: Double, season: String = "Year-Round"): Double {
    val lat = abs(latitudeDeg).coerceIn(0.0, 90.0)
    return when (season) {
        "Summer" -> (lat - 15.0).coerceIn(0.0, 90.0)
        "Winter" -> (lat + 15.0).coerceIn(0.0, 90.0)
        else -> (lat * 0.87).coerceIn(0.0, 90.0)
    }
}

// --- Music ---
fun midiToFrequencyHz(midiNote: Int, a4Hz: Double = 440.0): Double {
    return a4Hz * 2.0.pow((midiNote - 69) / 12.0)
}
