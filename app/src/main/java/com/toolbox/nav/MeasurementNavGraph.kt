package com.toolbox.nav

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.toolbox.lighting.FlashlightScreen
import com.toolbox.lighting.screenflash.ScreenFlashScreen
import com.toolbox.lighting.screengrid.ScreenGridScreen
import com.toolbox.measurement.altitude.AltitudeScreen
import com.toolbox.measurement.barometer.BarometerScreen
import com.toolbox.measurement.battery.BatteryInfoScreen
import com.toolbox.measurement.bluetoothfinder.BluetoothFinderScreen
import com.toolbox.measurement.compass.CompassScreen
import com.toolbox.measurement.deviceinfo.DeviceInfoScreen
import com.toolbox.measurement.gyroscope.GyroscopeScreen
import com.toolbox.measurement.humidity.HumidityScreen
import com.toolbox.measurement.level.LevelScreen
import com.toolbox.measurement.lightmeter.LightMeterScreen
import com.toolbox.measurement.luxguide.LuxGuideScreen
import com.toolbox.measurement.metaldetector.MetalDetectorScreen
import com.toolbox.measurement.networkinfo.NetworkInfoScreen
import com.toolbox.measurement.pitchtuner.PitchTunerScreen
import com.toolbox.measurement.plumbbob.PlumbBobScreen
import com.toolbox.measurement.protractor.ProtractorScreen
import com.toolbox.measurement.ruler.RulerScreen
import com.toolbox.measurement.soundmeter.SoundMeterScreen
import com.toolbox.measurement.spectrum.SpectrumScreen
import com.toolbox.measurement.speedometer.SpeedometerScreen
import com.toolbox.measurement.speedtest.NetworkSpeedTestScreen
import com.toolbox.measurement.vibrometer.VibrometerScreen
import com.toolbox.measurement.wifisignal.WifiSignalScreen
import com.toolbox.motion.pedometer.PedometerScreen

/** Sensor, measurement, lighting, and motion tool routes. */
@OptIn(ExperimentalSharedTransitionApi::class)
internal fun NavGraphBuilder.measurementNavGraph(
    navController: NavController,
    sharedTransitionScope: SharedTransitionScope,
    startDest: Any,
    isDefaultTool: Boolean,
) {
    composable<Level> { ToolScreen("Bubble Level", "level", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Level) { LevelScreen() } }
    composable<Compass> { ToolScreen("Compass", "compass", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Compass) { CompassScreen() } }
    composable<Protractor> { ToolScreen("Protractor", "protractor", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Protractor) { ProtractorScreen() } }
    composable<SoundMeter> { ToolScreen("Sound Meter", "sound_meter", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is SoundMeter) { SoundMeterScreen() } }
    composable<Ruler> { ToolScreen("Ruler", "ruler", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Ruler) { RulerScreen() } }
    composable<Flashlight> { ToolScreen("Flashlight", "flashlight", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Flashlight) { FlashlightScreen() } }
    composable<Vibrometer> { ToolScreen("Vibrometer", "vibrometer", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Vibrometer) { VibrometerScreen() } }
    composable<LightMeter> { ToolScreen("Light Meter", "light_meter", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is LightMeter) { LightMeterScreen() } }
    composable<MetalDetector> { ToolScreen("Metal Detector", "metal_detector", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is MetalDetector) { MetalDetectorScreen() } }
    composable<Barometer> { ToolScreen("Barometer", "barometer", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Barometer) { BarometerScreen() } }
    composable<Humidity> { ToolScreen("Humidity", "humidity", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Humidity) { HumidityScreen() } }
    composable<Pedometer> { ToolScreen("Pedometer", "pedometer", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Pedometer) { PedometerScreen() } }
    composable<Gyroscope> { ToolScreen("Gyroscope", "gyroscope", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Gyroscope) { GyroscopeScreen() } }
    composable<SpectrumAnalyzer> { ToolScreen("Spectrum Analyzer", "spectrum_analyzer", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is SpectrumAnalyzer) { SpectrumScreen() } }
    composable<Speedometer> { ToolScreen("Speedometer", "speedometer", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Speedometer) { SpeedometerScreen() } }
    composable<Altitude> { ToolScreen("Altitude", "altitude", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Altitude) { AltitudeScreen() } }
    composable<PitchTuner> { ToolScreen("Pitch Tuner", "pitch_tuner", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is PitchTuner) { PitchTunerScreen() } }
    composable<ScreenFlash> { ToolScreen("Screen Flash", "screen_flash", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is ScreenFlash) { ScreenFlashScreen() } }
    composable<PlumbBob> { ToolScreen("Plumb Bob", "plumb_bob", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is PlumbBob) { PlumbBobScreen() } }
    composable<WifiSignal> { ToolScreen("WiFi Signal", "wifi_signal", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is WifiSignal) { WifiSignalScreen() } }
    composable<BluetoothFinder> { ToolScreen("Bluetooth Finder", "bluetooth_finder", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is BluetoothFinder, accent = androidx.compose.ui.graphics.Color(0xFF00B0FF)) { BluetoothFinderScreen() } }
    composable<DeviceInfo> { ToolScreen("Device Info", "device_info", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is DeviceInfo) { DeviceInfoScreen() } }
    composable<NetworkInfo> { ToolScreen("Network Info", "network_info", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is NetworkInfo) { NetworkInfoScreen() } }
    composable<ScreenGrid> { ToolScreen("Screen Test Grid", "screen_grid", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is ScreenGrid) { ScreenGridScreen() } }
    composable<BatteryInfo> { ToolScreen("Battery Health", "battery_info", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { BatteryInfoScreen() } }
    composable<NetworkSpeedTest> { ToolScreen("Speed Test", "network_speed_test", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFFD84315)) { NetworkSpeedTestScreen() } }
    composable<LuxGuide> { ToolScreen("Lux & Exposure", "lux_guide", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFFF57F17)) { LuxGuideScreen() } }
}
