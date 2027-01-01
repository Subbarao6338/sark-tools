package com.toolbox.omnitoolbox

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class OmniMathTest {

    @Test
    fun ballistics_45deg_matchesTheoreticalRange() {
        val res = computeBallistics(velocityMs = 50.0, angleDeg = 45.0, initialHeightM = 0.0, gravityMs2 = 10.0)
        assertEquals(250.0, res.rangeM, 0.05)
        assertEquals(62.5, res.maxHeightM, 0.05)
        assertEquals(7.071, res.flightTimeSec, 0.01)
        assertEquals(50.0, res.impactSpeedMs, 0.05)
    }

    @Test
    fun primes_checkFactorizeNextPrevAndSieve() {
        assertFalse(isPrimeNumber(0))
        assertFalse(isPrimeNumber(1))
        assertTrue(isPrimeNumber(2))
        assertTrue(isPrimeNumber(997))
        assertFalse(isPrimeNumber(999))
        assertEquals(listOf(2L, 2L, 3L, 5L), primeFactors(60))
        assertEquals(1009L, findNextPrime(997))
        assertEquals(991L, findPrevPrime(997))
        assertEquals(listOf(2, 3, 5, 7, 11, 13, 17, 19, 23, 29), sieveOfEratosthenes(30))
    }

    @Test
    fun moonPhase_referenceDateIsNewMoon() {
        val info = computeMoonPhase(LocalDate.of(2000, 1, 6))
        assertEquals("New Moon", info.name)
        assertEquals(0.0, info.ageDays, 0.01)
        assertEquals(0.0, info.illuminationPct, 0.01)
    }

    @Test
    fun navigation_haversineAndBearing() {
        // 1 degree of longitude at the equator is ~111.195 km, due East (90 deg)
        val dist = haversineKm(0.0, 0.0, 0.0, 1.0)
        val bearing = initialBearingDeg(0.0, 0.0, 0.0, 1.0)
        assertEquals(111.195, dist, 0.1)
        assertEquals(90.0, bearing, 0.01)
    }

    @Test
    fun barometer_seaLevelAltitudeIsZero() {
        assertEquals(0.0, barometricAltitudeM(1013.25), 0.1)
        assertTrue(barometricAltitudeM(900.0) > 900.0)
    }

    @Test
    fun electronics_ledDividerAndRc() {
        val led = computeLedResistor(supplyV = 5.0, forwardV = 2.0, currentMa = 20.0)
        assertEquals(150.0, led.resistanceOhms, 0.01)
        assertEquals(150, led.nearestStandardOhms)
        assertEquals(0.06, led.powerWatts, 0.001)
        assertEquals(2.5, computeVoltageDivider(5.0, 1000.0, 1000.0), 0.001)
        assertEquals(1000.0, computeRcTimeConstantMs(10_000.0, 100.0), 0.01)
    }

    @Test
    fun engineeringAndPhysics_formulas() {
        assertEquals(2.006, computePendulumPeriodSec(1.0), 0.01)
        assertEquals(19.613, computeFreeFallHeightM(2.0), 0.01)
        assertEquals(500.0, computeKineticEnergyJ(10.0, 10.0), 0.01)
    }

    @Test
    fun automotive_speedAndBraking() {
        val speed = computeVehicleSpeedKmh(rpm = 3000.0, gearRatio = 1.0, finalDrive = 4.0, tireDiameterMm = 636.62)
        // circumference = 2.0 m, wheel RPM = 750 -> 1500 m/min = 90 km/h
        assertEquals(90.0, speed, 0.2)
        assertTrue(computeBrakingDistanceM(100.0, 0.7) > 50.0)
    }

    @Test
    fun photography_evAndHyperfocal() {
        // f/1.0, 1s, ISO 100 = EV 0
        assertEquals(0.0, computeExposureValue(1.0, 1.0, 100.0), 0.001)
        // f/8, 1/125s, ISO 100 ≈ EV 13
        assertEquals(12.966, computeExposureValue(8.0, 1.0 / 125.0, 100.0), 0.02)
        assertTrue(computeHyperfocalDistanceM(50.0, 8.0) > 10.0)
    }

    @Test
    fun outdoorAndMusic_formulas() {
        assertEquals(1.715, computeLightningDistanceKm(5.0), 0.01)
        assertEquals(20.0, computeOptimalSolarTiltDeg(20.0, "Year-Round"), 3.0)
        assertEquals(440.0, midiToFrequencyHz(69), 0.001)
        assertEquals(261.63, midiToFrequencyHz(60), 0.05)
    }

    @Test
    fun food_formulas() {
        assertEquals(70.0, computeBakersHydrationPct(500.0, 350.0), 0.01)
        assertEquals(288.0, computeCoffeeWaterGrams(18.0, 16.0), 0.01)
        assertEquals("4", celsiusToGasMark(180.0))
    }

    @Test
    fun sports_formulas() {
        assertEquals(42.37, computeCooperVo2Max(2400.0), 0.1)
        assertEquals(93.33, computeOneRepMaxEpley(80.0, 5), 0.1)
        assertEquals(90.0, computeOneRepMaxBrzycki(80.0, 5), 0.1)
        assertEquals(140, computeKarvonenZoneBpm(192, 62, 0.60))
    }
}
