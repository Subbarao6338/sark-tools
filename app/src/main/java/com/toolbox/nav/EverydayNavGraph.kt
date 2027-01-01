package com.toolbox.nav

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.material3.Text
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.toolbox.everyday.barcodesuite.BarcodeGeneratorScreen
import com.toolbox.everyday.barcodesuite.ScanHistoryScreen
import com.toolbox.everyday.breathing.BreathingExerciseScreen
import com.toolbox.everyday.colorpicker.ColorPickerScreen
import com.toolbox.everyday.counter.CounterScreen
import com.toolbox.everyday.docscanner.DocumentScannerScreen
import com.toolbox.everyday.duplicatephotos.DuplicatePhotosScreen
import com.toolbox.everyday.eyetest.EyeTestScreen
import com.toolbox.everyday.focustimer.FocusTimerScreen
import com.toolbox.everyday.habits.HabitTrackerScreen
import com.toolbox.everyday.hashencode.HashEncodeScreen
import com.toolbox.everyday.heartrate.HeartRateScreen
import com.toolbox.everyday.interval.IntervalTimerScreen
import com.toolbox.everyday.magnifier.MagnifierScreen
import com.toolbox.everyday.metronome.MetronomeScreen
import com.toolbox.everyday.mirror.MirrorScreen
import com.toolbox.everyday.morse.MorseCodeScreen
import com.toolbox.everyday.morse.MorseTrainerScreen
import com.toolbox.everyday.nfc.NfcToolkitScreen
import com.toolbox.everyday.notepad.NotepadScreen
import com.toolbox.everyday.ocr.OcrScreen
import com.toolbox.everyday.password.PasswordGeneratorScreen
import com.toolbox.everyday.pdftoolkit.PdfToolkitScreen
import com.toolbox.everyday.photocleanup.PhotoCleanupScreen
import com.toolbox.everyday.qrgen.QrGeneratorScreen
import com.toolbox.everyday.qrscanner.QrScannerScreen
import com.toolbox.everyday.random.RandomScreen
import com.toolbox.everyday.randomsuite.PassphraseGeneratorScreen
import com.toolbox.everyday.randomsuite.RandomNamePickerScreen
import com.toolbox.everyday.randomsuite.SpinWheelScreen
import com.toolbox.everyday.screenrecorder.ScreenRecorderScreen
import com.toolbox.everyday.sleeptimer.SleepTimerScreen
import com.toolbox.everyday.statussaver.StatusSaverScreen
import com.toolbox.everyday.stitcher.ScreenshotStitcherScreen
import com.toolbox.everyday.stopwatch.StopwatchTimerScreen
import com.toolbox.everyday.storageanalyzer.StorageAnalyzerScreen
import com.toolbox.everyday.textsuite.EmojiPickerScreen
import com.toolbox.everyday.textsuite.FancyTextScreen
import com.toolbox.everyday.textsuite.FindReplaceScreen
import com.toolbox.everyday.textsuite.LoremIpsumScreen
import com.toolbox.everyday.textsuite.NumberToWordsScreen
import com.toolbox.everyday.textsuite.RomanNumeralsScreen
import com.toolbox.everyday.textsuite.SortDedupeLinesScreen
import com.toolbox.everyday.textsuite.TextDiffScreen
import com.toolbox.everyday.textutils.TextUtilsScreen
import com.toolbox.everyday.tonegenerator.ToneGeneratorScreen
import com.toolbox.everyday.ttsreader.TtsReaderScreen
import com.toolbox.everyday.vibration.VibrationPatternsScreen
import com.toolbox.everyday.voicerecorder.VoiceRecorderScreen
import com.toolbox.everyday.whitenoise.WhiteNoiseScreen
import com.toolbox.everyday.wifiqr.WifiQrShareScreen
import com.toolbox.everyday.worldclock.WorldClockScreen

/** Everyday & productivity tool routes. */
@OptIn(ExperimentalSharedTransitionApi::class)
internal fun NavGraphBuilder.everydayNavGraph(
    navController: NavController,
    sharedTransitionScope: SharedTransitionScope,
    startDest: Any,
    isDefaultTool: Boolean,
) {
    composable<QrScanner> { ToolScreen("QR & Barcode", "qr_scanner", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is QrScanner) { QrScannerScreen() } }
    composable<Counter> { ToolScreen("Counter", "counter", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Counter) { CounterScreen() } }
    composable<StopwatchTimer> { ToolScreen("Stopwatch & Timer", "stopwatch_timer", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is StopwatchTimer) { StopwatchTimerScreen() } }
    composable<RandomGenerator> { ToolScreen("Random Generator", "random_generator", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is RandomGenerator) { RandomScreen() } }
    composable<ColorPicker> { ToolScreen("Color Picker", "color_picker", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is ColorPicker) { ColorPickerScreen() } }
    composable<Magnifier> { ToolScreen("Magnifier", "magnifier", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Magnifier) { MagnifierScreen() } }
    composable<Mirror> { ToolScreen("Mirror", "mirror", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Mirror) { MirrorScreen() } }
    composable<HeartRate> { ToolScreen("Heart Rate", "heart_rate", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is HeartRate) { HeartRateScreen() } }
    composable<BreathingExercise> { ToolScreen("Breathing Exercise", "breathing_exercise", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is BreathingExercise) { BreathingExerciseScreen() } }
    composable<MorseCode> { ToolScreen("Morse Code", "morse_code", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is MorseCode) { MorseCodeScreen() } }
    composable<PasswordGenerator> { ToolScreen("Password Generator", "password_generator", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is PasswordGenerator) { PasswordGeneratorScreen() } }
    composable<WhiteNoise> { ToolScreen("Ambient Sounds", "white_noise", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is WhiteNoise) { WhiteNoiseScreen() } }
    composable<Metronome> { ToolScreen("Metronome", "metronome", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Metronome) { MetronomeScreen() } }
    composable<NfcToolkit> { ToolScreen("NFC Toolkit", "nfc_toolkit", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is NfcToolkit) { NfcToolkitScreen() } }
    composable<ToneGenerator> { ToolScreen("Tone Generator", "tone_generator", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is ToneGenerator) { ToneGeneratorScreen() } }
    composable<WifiQrShare> { ToolScreen("WiFi QR Share", "wifi_qr_share", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is WifiQrShare) { WifiQrShareScreen() } }
    composable<PhotoCleanup> { ToolScreen("Photo Cleanup", "photo_cleanup", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is PhotoCleanup) { PhotoCleanupScreen() } }
    composable<TtsReader> { ToolScreen("TTS Reader", "tts_reader", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is TtsReader) { TtsReaderScreen() } }
    composable<VibrationPatterns> { ToolScreen("Vibration Patterns", "vibration_patterns", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is VibrationPatterns) { VibrationPatternsScreen() } }
    composable<Ocr> { ToolScreen("Text Scanner", "ocr", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Ocr) { OcrScreen() } }
    composable<QrGenerator> { ToolScreen("QR Generator", "qr_generator", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is QrGenerator, accent = androidx.compose.ui.graphics.Color(0xFF00897B)) { QrGeneratorScreen() } }
    composable<Notepad> { ToolScreen("Notepad", "notepad", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Notepad, accent = androidx.compose.ui.graphics.Color(0xFFF9A825)) { NotepadScreen() } }
    composable<FocusTimer> { ToolScreen("Focus Timer", "focus_timer", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is FocusTimer) { FocusTimerScreen() } }
    composable<TextUtils> { ToolScreen("Text Utilities", "text_utilities", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is TextUtils, accent = androidx.compose.ui.graphics.Color(0xFF3949AB)) { TextUtilsScreen() } }
    composable<HashEncode> { ToolScreen("Hash & Encode", "hash_encode", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is HashEncode, accent = androidx.compose.ui.graphics.Color(0xFF5E35B1)) { HashEncodeScreen() } }
    composable<WorldClock> { ToolScreen("World Clock", "world_clock", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is WorldClock, accent = androidx.compose.ui.graphics.Color(0xFF1E88E5)) { WorldClockScreen() } }
    composable<SleepTimer> { ToolScreen("Sleep Timer", "sleep_timer", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is SleepTimer, accent = androidx.compose.ui.graphics.Color(0xFF3F51B5)) { SleepTimerScreen() } }
    composable<HabitTracker> { ToolScreen("Habit Tracker", "habit_tracker", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is HabitTracker, accent = androidx.compose.ui.graphics.Color(0xFFEF6C00)) { HabitTrackerScreen() } }
    composable<EyeTest> { ToolScreen("Eye Test", "eye_test", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is EyeTest, accent = androidx.compose.ui.graphics.Color(0xFF00ACC1)) { EyeTestScreen() } }
    composable<VoiceRecorder> { ToolScreen("Voice Recorder", "voice_recorder", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is VoiceRecorder, accent = androidx.compose.ui.graphics.Color(0xFFD81B60)) { VoiceRecorderScreen() } }
    composable<PdfToolkit> { ToolScreen("PDF Toolkit", "pdf_toolkit", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is PdfToolkit, accent = androidx.compose.ui.graphics.Color(0xFFE53935)) { PdfToolkitScreen() } }
    composable<ScreenshotStitcher> { ToolScreen("Screenshot Stitcher", "screenshot_stitcher", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is ScreenshotStitcher, accent = androidx.compose.ui.graphics.Color(0xFF8E24AA)) { ScreenshotStitcherScreen() } }
    composable<DocumentScanner> { ToolScreen("Document Scanner", "document_scanner", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is DocumentScanner, accent = androidx.compose.ui.graphics.Color(0xFF039BE5)) { DocumentScannerScreen() } }
    composable<ScreenRecorder> { ToolScreen("Screen Recorder", "screen_recorder", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is ScreenRecorder, accent = androidx.compose.ui.graphics.Color(0xFFC62828)) { ScreenRecorderScreen() } }
    composable<StatusSaver> { ToolScreen("Status Saver", "status_saver", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is StatusSaver, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { StatusSaverScreen() } }
    composable<DuplicatePhotos> { ToolScreen("Duplicate Photos", "duplicate_photos", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is DuplicatePhotos, accent = androidx.compose.ui.graphics.Color(0xFFF4511E)) { DuplicatePhotosScreen() } }
    composable<StorageAnalyzer> { ToolScreen("Storage Analyzer", "storage_analyzer", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is StorageAnalyzer, accent = androidx.compose.ui.graphics.Color(0xFF5E35B1)) { StorageAnalyzerScreen() } }
    composable<IntervalTimer> { ToolScreen("Interval Timer", "interval_timer", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFFD32F2F)) { IntervalTimerScreen() } }
    composable<SortDedupeLines> { ToolScreen("Sort & Dedupe Lines", "sort_dedupe_lines", navController, sharedTransitionScope, this@composable) { SortDedupeLinesScreen() } }
    composable<FindReplace> { ToolScreen("Find & Replace", "find_replace", navController, sharedTransitionScope, this@composable) { FindReplaceScreen() } }
    composable<TextDiff> { ToolScreen("Text Diff", "text_diff", navController, sharedTransitionScope, this@composable) { TextDiffScreen() } }
    composable<LoremIpsum> { ToolScreen("Lorem Ipsum", "lorem_ipsum", navController, sharedTransitionScope, this@composable) { LoremIpsumScreen() } }
    composable<NumberToWords> { ToolScreen("Number to Words", "number_to_words", navController, sharedTransitionScope, this@composable) { NumberToWordsScreen() } }
    composable<RomanNumerals> { ToolScreen("Roman Numerals", "roman_numerals", navController, sharedTransitionScope, this@composable) { RomanNumeralsScreen() } }
    composable<FancyText> { ToolScreen("Fancy Text", "fancy_text", navController, sharedTransitionScope, this@composable) { FancyTextScreen() } }
    composable<EmojiPicker> { ToolScreen("Emoji & Symbols", "emoji_picker", navController, sharedTransitionScope, this@composable) { EmojiPickerScreen() } }
    composable<BarcodeGenerator> { ToolScreen("Barcode Generator", "barcode_generator", navController, sharedTransitionScope, this@composable) { BarcodeGeneratorScreen() } }
    composable<ScanHistory> { ToolScreen("Scan History", "scan_history", navController, sharedTransitionScope, this@composable) { ScanHistoryScreen() } }
    composable<SpinWheel> { ToolScreen("Spin the Wheel", "spin_wheel", navController, sharedTransitionScope, this@composable) { SpinWheelScreen() } }
    composable<RandomNamePicker> { ToolScreen("Name / List Picker", "random_name_picker", navController, sharedTransitionScope, this@composable) { RandomNamePickerScreen() } }
    composable<PassphraseGenerator> { ToolScreen("Passphrase Generator", "passphrase_generator", navController, sharedTransitionScope, this@composable) { PassphraseGeneratorScreen() } }
    composable<MorseTrainer> { ToolScreen("Morse Trainer", "morse_trainer", navController, sharedTransitionScope, this@composable) { MorseTrainerScreen() } }
    composable<LoremGeneratorDest> { ToolScreen("Lorem Generator", "lorem_generator", navController, sharedTransitionScope, this@composable) { com.toolbox.everyday.LoremGeneratorScreen() } }
    composable<TextDiffViewerDest> { ToolScreen("Diff Viewer", "text_diff_viewer", navController, sharedTransitionScope, this@composable) { com.toolbox.everyday.TextDiffViewerScreen() } }
}
