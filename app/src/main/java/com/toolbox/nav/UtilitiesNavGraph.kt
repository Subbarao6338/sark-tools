package com.toolbox.nav

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.toolbox.automation.AutomationScreen
import com.toolbox.conversion.aspectratio.AspectRatioScreen
import com.toolbox.datalab.DataLabScreen
import com.toolbox.datetime.EpicDateTimeScreen
import com.toolbox.datetime.moonphase.MoonPhaseScreen
import com.toolbox.datetime.timediff.TimeDiffScreen
import com.toolbox.datetime.workingdays.WorkingDaysScreen
import com.toolbox.devtools.EpicDevToolsScreen
import com.toolbox.education.BrainGamesScreen
import com.toolbox.education.ChemistryGamesScreen
import com.toolbox.education.EducationHubScreen
import com.toolbox.education.PeriodicTableScreen
import com.toolbox.education.ScienceLabsScreen
import com.toolbox.healthfitness.BodyFatCalcScreen
import com.toolbox.healthfitness.MacroCalcScreen
import com.toolbox.healthfitness.PaceCalcScreen
import com.toolbox.healthfitness.TargetHeartRateScreen
import com.toolbox.healthfitness.WaterIntakeCalcScreen
import com.toolbox.labs.deadpixel.DeadPixelTesterScreen
import com.toolbox.labs.dimmer.ScreenDimmerScreen
import com.toolbox.labs.touch.TouchTesterScreen
import com.toolbox.lifestyle.LifestyleScreen
import com.toolbox.networktools.EpicNetworkToolsScreen
import com.toolbox.securityprivacy.AesEncryptionScreen
import com.toolbox.securityprivacy.ChecksumVerifierScreen
import com.toolbox.securityprivacy.PasswordAuditScreen
import com.toolbox.securityprivacy.SteganographyScreen
import com.toolbox.securityprivacy.UuidValidatorScreen
import com.toolbox.systemtools.SystemToolsScreen
import com.toolbox.telephony.call.CallLogsAnalyticsScreen
import com.toolbox.telephony.sms.MessagesAnalyticsScreen

/** Health, dev, security, datetime, widgets, system, and misc tool routes. */
@OptIn(ExperimentalSharedTransitionApi::class)
internal fun NavGraphBuilder.utilitiesNavGraph(
    navController: NavController,
    sharedTransitionScope: SharedTransitionScope,
    startDest: Any,
    isDefaultTool: Boolean,
) {
    composable<DeadPixelTester> { ToolScreen("Dead Pixel Tester", "dead_pixel_tester", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is DeadPixelTester) { DeadPixelTesterScreen() } }
    composable<TouchTester> { ToolScreen("Touch Tester", "touch_tester", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is TouchTester) { TouchTesterScreen() } }
    composable<ScreenDimmer> { ToolScreen("Screen Dimmer", "screen_dimmer", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is ScreenDimmer) { ScreenDimmerScreen() } }
    composable<CallLogsAnalytics> { ToolScreen("Call Logs Analytics", "call_logs_analytics", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is CallLogsAnalytics, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { CallLogsAnalyticsScreen() } }
    composable<EducationHub> { ToolScreen("Education", "education_hub", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is EducationHub, accent = androidx.compose.ui.graphics.Color(0xFF5E35B1)) { EducationHubScreen() } }
    composable<PeriodicTableNav> { ToolScreen("Periodic Table", "periodic_table", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is PeriodicTableNav, accent = androidx.compose.ui.graphics.Color(0xFF00897B)) { PeriodicTableScreen() } }
    composable<ChemistryGamesNav> { ToolScreen("Chemistry Games", "chemistry_games", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is ChemistryGamesNav, accent = androidx.compose.ui.graphics.Color(0xFFD81B60)) { ChemistryGamesScreen() } }
    composable<ScienceLabsNav> { ToolScreen("Science Labs", "science_labs", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is ScienceLabsNav, accent = androidx.compose.ui.graphics.Color(0xFF3949AB)) { ScienceLabsScreen() } }
    composable<BrainGamesNav> { ToolScreen("Brain & IQ Games", "brain_games", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is BrainGamesNav, accent = androidx.compose.ui.graphics.Color(0xFF8E24AA)) { BrainGamesScreen() } }
    composable<MessagesAnalytics> { ToolScreen("Messages Analytics", "messages_analytics", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is MessagesAnalytics, accent = androidx.compose.ui.graphics.Color(0xFFF57F17)) { MessagesAnalyticsScreen() } }
    composable<TimeDiff> { ToolScreen("Time Planner", "time_diff", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF0288D1)) { TimeDiffScreen() } }
    composable<MoonPhase> { ToolScreen("Moon & Sun", "moon_phase", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF0288D1)) { MoonPhaseScreen() } }
    composable<WidgetsManager> {
        com.toolbox.widgets.WidgetsManagementScreen(onBack = { navController.popBackStack() })
    }
    composable<QuickTilesManager> {
        com.toolbox.tiles.QuickTilesManagementScreen(onBack = { navController.popBackStack() })
    }
    composable<ShortcutsManager> {
        com.toolbox.core.shortcuts.ShortcutsManagementScreen(onBack = { navController.popBackStack() })
    }
    composable<WorkingDaysCalculator> { ToolScreen("Working Days", "working_days_calculator", navController, sharedTransitionScope, this@composable) { WorkingDaysScreen() } }
    composable<WaterIntakeCalc> { ToolScreen("Hydration Calculator", "water_intake_calc", navController, sharedTransitionScope, this@composable) { WaterIntakeCalcScreen() } }
    composable<BodyFatCalc> { ToolScreen("Body Fat Calculator", "body_fat_calc", navController, sharedTransitionScope, this@composable) { BodyFatCalcScreen() } }
    composable<TargetHeartRate> { ToolScreen("Target Heart Rate", "target_heart_rate", navController, sharedTransitionScope, this@composable) { TargetHeartRateScreen() } }
    composable<MacroCalc> { ToolScreen("Macro Calculator", "macro_calc", navController, sharedTransitionScope, this@composable) { MacroCalcScreen() } }
    composable<PaceCalc> { ToolScreen("Running Pace", "pace_calc", navController, sharedTransitionScope, this@composable) { PaceCalcScreen() } }
    composable<PasswordAudit> { ToolScreen("Password Auditor", "password_audit", navController, sharedTransitionScope, this@composable) { PasswordAuditScreen() } }
    composable<AesEncryption> { ToolScreen("AES-256 Encryptor", "aes_encryption", navController, sharedTransitionScope, this@composable) { AesEncryptionScreen() } }
    composable<ChecksumVerifier> { ToolScreen("Checksum Verifier", "checksum_verifier", navController, sharedTransitionScope, this@composable) { ChecksumVerifierScreen() } }
    composable<Steganography> { ToolScreen("Text Steganography", "steganography", navController, sharedTransitionScope, this@composable) { SteganographyScreen() } }
    composable<UuidValidator> { ToolScreen("UUID Inspector", "uuid_validator", navController, sharedTransitionScope, this@composable) { UuidValidatorScreen() } }
    composable<EpicAgentIngest> { ToolScreen("Code Ingestion", "agent-ingest", navController, sharedTransitionScope, this@composable) { com.toolbox.automation.AutomationScreen("agent-ingest") } }
    composable<EpicAgentGenerate> { ToolScreen("Test Generation", "agent-generate", navController, sharedTransitionScope, this@composable) { com.toolbox.automation.AutomationScreen("agent-generate") } }
    composable<EpicAgentResults> { ToolScreen("View Results", "agent-results", navController, sharedTransitionScope, this@composable) { com.toolbox.automation.AutomationScreen("agent-results") } }
    composable<EpicAgentSetup> { ToolScreen("API Setup", "agent-setup", navController, sharedTransitionScope, this@composable) { com.toolbox.automation.AutomationScreen("agent-setup") } }
    composable<EpicNotionIngest> { ToolScreen("Notion Ingest", "notion-ingest", navController, sharedTransitionScope, this@composable) { com.toolbox.automation.AutomationScreen("notion-ingest") } }
    composable<EpicNotionFolder> { ToolScreen("Folder Sync", "notion-folder", navController, sharedTransitionScope, this@composable) { com.toolbox.automation.AutomationScreen("notion-folder") } }
    composable<EpicNotionScraper> { ToolScreen("Web Scraper", "notion-scraper", navController, sharedTransitionScope, this@composable) { com.toolbox.automation.AutomationScreen("notion-scraper") } }
    composable<EpicNotionHistory> { ToolScreen("Sync History", "notion-history", navController, sharedTransitionScope, this@composable) { com.toolbox.automation.AutomationScreen("notion-history") } }
    composable<EpicNotionSetup> { ToolScreen("Integration Setup", "notion-setup", navController, sharedTransitionScope, this@composable) { com.toolbox.automation.AutomationScreen("notion-setup") } }
    composable<EpicViewer> { ToolScreen("Data Viewer", "viewer", navController, sharedTransitionScope, this@composable) { com.toolbox.datalab.DataLabScreen("viewer") } }
    composable<EpicScience> { ToolScreen("Data Science Hub", "science", navController, sharedTransitionScope, this@composable) { com.toolbox.datalab.DataLabScreen("science") } }
    composable<EpicAdvData> { ToolScreen("Advanced Data Hub", "adv-data", navController, sharedTransitionScope, this@composable) { com.toolbox.datalab.DataLabScreen("adv-data") } }
    composable<EpicReconcile> { ToolScreen("Reconciliation Tool", "reconcile", navController, sharedTransitionScope, this@composable) { com.toolbox.datalab.DataLabScreen("reconcile") } }
    composable<EpicMock> { ToolScreen("Mock Data Generator", "mock", navController, sharedTransitionScope, this@composable) { com.toolbox.datalab.DataLabScreen("mock") } }
    composable<EpicSynthetic> { ToolScreen("Synthetic Data Tool", "synthetic", navController, sharedTransitionScope, this@composable) { com.toolbox.datalab.DataLabScreen("synthetic") } }
    composable<EpicPomodoro> { ToolScreen("Pomodoro Timer", "pomodoro", navController, sharedTransitionScope, this@composable) { com.toolbox.datetime.EpicDateTimeScreen("pomodoro") } }
    composable<EpicCountdown> { ToolScreen("Countdown Timer", "countdown", navController, sharedTransitionScope, this@composable) { com.toolbox.datetime.EpicDateTimeScreen("countdown") } }
    composable<EpicPanchangam> { ToolScreen("Telugu Panchangam", "panchangam", navController, sharedTransitionScope, this@composable) { com.toolbox.datetime.EpicDateTimeScreen("panchangam") } }
    composable<EpicApiTester> { ToolScreen("REST API Tester", "api-tester", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.EpicDevToolsScreen("api-tester") } }
    composable<EpicSql> { ToolScreen("SQL Formatter", "sql", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.EpicDevToolsScreen("sql") } }
    composable<EpicXmlFmt> { ToolScreen("XML Formatter", "xml-fmt", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.EpicDevToolsScreen("xml-fmt") } }
    composable<EpicJsonTs> { ToolScreen("JSON to TS Interface", "json-ts", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.EpicDevToolsScreen("json-ts") } }
    composable<EpicKusto> { ToolScreen("KQL Formatter", "kusto", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.EpicDevToolsScreen("kusto") } }
    composable<EpicDiff> { ToolScreen("Diff Viewer", "diff", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.EpicDevToolsScreen("diff") } }
    composable<EpicJwt> { ToolScreen("JWT Debugger", "jwt", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.EpicDevToolsScreen("jwt") } }
    composable<EpicUrl> { ToolScreen("URL Tool", "url", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.EpicDevToolsScreen("url") } }
    composable<EpicCron> { ToolScreen("Cron Parser", "cron", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.EpicDevToolsScreen("cron") } }
    composable<EpicMinifier> { ToolScreen("Code Minifier", "minifier", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.EpicDevToolsScreen("minifier") } }
    composable<EpicQrBarcode> { ToolScreen("QR & Barcode Generator", "qr-barcode", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.EpicDevToolsScreen("qr-barcode") } }
    composable<EpicInspiration> { ToolScreen("Code Inspiration", "inspiration", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.EpicDevToolsScreen("inspiration") } }
    composable<EpicMdTable> { ToolScreen("Markdown Table", "md-table", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.EpicDevToolsScreen("md-table") } }
    composable<EpicSqlBuilder> { ToolScreen("SQL Builder", "sql-builder", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.EpicDevToolsScreen("sql-builder") } }
    composable<EpicFashionGuide> { ToolScreen("Fashion Styling Guide", "fashion-guide", navController, sharedTransitionScope, this@composable) { com.toolbox.lifestyle.LifestyleScreen("fashion-guide") } }
    composable<EpicClothesGuide> { ToolScreen("Clothes & Care Guide", "clothes-guide", navController, sharedTransitionScope, this@composable) { com.toolbox.lifestyle.LifestyleScreen("clothes-guide") } }
    composable<EpicTraditionalGuide> { ToolScreen("Traditional & Ethnic Guide", "traditional-guide", navController, sharedTransitionScope, this@composable) { com.toolbox.lifestyle.LifestyleScreen("traditional-guide") } }
    composable<EpicWorldwide> { ToolScreen("World Fashion Guide", "worldwide", navController, sharedTransitionScope, this@composable) { com.toolbox.lifestyle.LifestyleScreen("worldwide") } }
    composable<EpicPing> { ToolScreen("Ping Tester", "ping", navController, sharedTransitionScope, this@composable) { com.toolbox.networktools.EpicNetworkToolsScreen("ping") } }
    composable<EpicDns> { ToolScreen("DNS Lookup", "dns", navController, sharedTransitionScope, this@composable) { com.toolbox.networktools.EpicNetworkToolsScreen("dns") } }
    composable<EpicWhois> { ToolScreen("WHOIS Record", "whois", navController, sharedTransitionScope, this@composable) { com.toolbox.networktools.EpicNetworkToolsScreen("whois") } }
    composable<EpicIpInfo> { ToolScreen("IP Information", "ip-info", navController, sharedTransitionScope, this@composable) { com.toolbox.networktools.EpicNetworkToolsScreen("ip-info") } }
    composable<EpicGeo> { ToolScreen("Geolocation Tool", "geo", navController, sharedTransitionScope, this@composable) { com.toolbox.networktools.EpicNetworkToolsScreen("geo") } }
    composable<EpicSsl> { ToolScreen("SSL Checker", "ssl", navController, sharedTransitionScope, this@composable) { com.toolbox.networktools.EpicNetworkToolsScreen("ssl") } }
    composable<EpicAnonymizer> { ToolScreen("PII Anonymizer", "anonymizer", navController, sharedTransitionScope, this@composable) { com.toolbox.networktools.EpicNetworkToolsScreen("anonymizer") } }
    composable<EpicSecurity> { ToolScreen("Hash & HMAC Generator", "security", navController, sharedTransitionScope, this@composable) { com.toolbox.networktools.EpicNetworkToolsScreen("security") } }
    composable<EpicRsa> { ToolScreen("RSA Key Generator", "rsa", navController, sharedTransitionScope, this@composable) { com.toolbox.networktools.EpicNetworkToolsScreen("rsa") } }
    composable<EpicOtp> { ToolScreen("OTP Generator", "otp", navController, sharedTransitionScope, this@composable) { com.toolbox.networktools.EpicNetworkToolsScreen("otp") } }
    composable<EpicSizeGuide> { ToolScreen("Size & Body Guide", "size-guide", navController, sharedTransitionScope, this@composable) { com.toolbox.lifestyle.LifestyleScreen("size-guide") } }
    composable<EpicShoes> { ToolScreen("Footwear Guide", "shoes", navController, sharedTransitionScope, this@composable) { com.toolbox.lifestyle.LifestyleScreen("shoes") } }
    composable<EpicAccessories> { ToolScreen("Accessories Guide", "accessories", navController, sharedTransitionScope, this@composable) { com.toolbox.lifestyle.LifestyleScreen("accessories") } }
    composable<EpicStatus> { ToolScreen("System Status", "status", navController, sharedTransitionScope, this@composable) { com.toolbox.systemtools.SystemToolsScreen("status") } }
    composable<EpicTelemetry> { ToolScreen("Live Telemetry", "telemetry", navController, sharedTransitionScope, this@composable) { com.toolbox.systemtools.SystemToolsScreen("telemetry") } }
    composable<EpicLineage> { ToolScreen("Data Lineage", "lineage", navController, sharedTransitionScope, this@composable) { com.toolbox.systemtools.SystemToolsScreen("lineage") } }
    composable<EpicBluetooth> { ToolScreen("Bluetooth Scanner", "bluetooth", navController, sharedTransitionScope, this@composable) { com.toolbox.networktools.EpicNetworkToolsScreen("bluetooth") } }
    composable<DigitalClockWidgetConfig> {
        com.toolbox.widgets.WidgetsManagementScreen(onBack = { navController.popBackStack() }, initialTab = 1)
    }
    composable<CsvCleanerDest> { ToolScreen("CSV Cleaner", "csv_cleaner", navController, sharedTransitionScope, this@composable) { com.toolbox.datalab.CsvCleanerScreen() } }
    composable<AspectRatioCalcDest> { ToolScreen("Aspect Ratio Pro", "aspect_ratio_calc", navController, sharedTransitionScope, this@composable) { com.toolbox.calculators.AspectRatioScreen() } }
    composable<FileChecksumDest> { ToolScreen("Multi Checksum", "file_checksum_calc", navController, sharedTransitionScope, this@composable) { com.toolbox.securityprivacy.FileChecksumScreen() } }
    composable<SystemUptimeDest> { ToolScreen("System Uptime", "system_uptime", navController, sharedTransitionScope, this@composable) { com.toolbox.device.SystemUptimeScreen() } }
    composable<ColorContrastMatrixDest> { ToolScreen("WCAG Contrast", "color_contrast_matrix", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.ColorContrastMatrixScreen() } }
    composable<BaseConverterProDest> { ToolScreen("Base Converter Pro", "base_converter_pro", navController, sharedTransitionScope, this@composable) { com.toolbox.programmingtools.BaseConverterProScreen() } }
    composable<WifiChannelScannerDest> { ToolScreen("Wi-Fi Channels", "wifi_channel_scanner", navController, sharedTransitionScope, this@composable) { com.toolbox.networktools.WifiChannelScannerScreen() } }
    composable<CalorieBurnCalcDest> { ToolScreen("Calorie Burn", "calorie_burn_calc", navController, sharedTransitionScope, this@composable) { com.toolbox.healthfitness.CalorieBurnCalcScreen() } }
    composable<QuoteGeneratorDest> { ToolScreen("Daily Quotes", "quote_generator", navController, sharedTransitionScope, this@composable) { com.toolbox.lifestyle.QuoteGeneratorScreen() } }
    composable<UrlBuilderDest> { ToolScreen("URL Builder", "url_builder", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.UrlBuilderScreen() } }
    composable<CronExplainerDest> { ToolScreen("Cron Explainer", "cron_explainer", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.CronExplainerScreen() } }
    composable<JsonSchemaValidatorDest> { ToolScreen("Schema Validator", "json_schema_validator", navController, sharedTransitionScope, this@composable) { com.toolbox.devtools.JsonSchemaValidatorScreen() } }
    composable<DevPulseMainDest> {
        val devPulseVm: com.hamraj37.devpulse.ui.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        ToolScreen("DevPulse Suite", "devpulse_main", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.MainScreen(viewModel = devPulseVm)
        }
    }
    composable<DevPulseBatteryDest> {
        val devPulseVm: com.hamraj37.devpulse.ui.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        val dpUiState by devPulseVm.uiState.collectAsState()
        ToolScreen("Battery Telemetry", "devpulse_battery", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.screens.BatteryScreen(batteryInfo = dpUiState.batteryInfo)
        }
    }
    composable<DevPulseCpuDest> {
        val devPulseVm: com.hamraj37.devpulse.ui.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        val dpUiState by devPulseVm.uiState.collectAsState()
        ToolScreen("CPU Monitor", "devpulse_cpu", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.screens.CpuScreen(cpuInfo = dpUiState.cpuInfo)
        }
    }
    composable<DevPulseMemoryDest> {
        val devPulseVm: com.hamraj37.devpulse.ui.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        val dpUiState by devPulseVm.uiState.collectAsState()
        ToolScreen("Memory & Storage", "devpulse_memory", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.screens.MemoryScreen(memoryInfo = dpUiState.memoryInfo)
        }
    }
    composable<DevPulseDisplayDest> {
        val devPulseVm: com.hamraj37.devpulse.ui.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        val dpUiState by devPulseVm.uiState.collectAsState()
        ToolScreen("Display Specs", "devpulse_display", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.screens.DisplayScreen(displayInfo = dpUiState.displayInfo)
        }
    }
    composable<DevPulseNetworkDest> {
        val devPulseVm: com.hamraj37.devpulse.ui.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        val dpUiState by devPulseVm.uiState.collectAsState()
        ToolScreen("Network Telemetry", "devpulse_network", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.screens.NetworkScreen(networkInfo = dpUiState.networkInfo)
        }
    }
    composable<DevPulseThermalDest> {
        val devPulseVm: com.hamraj37.devpulse.ui.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        val dpUiState by devPulseVm.uiState.collectAsState()
        ToolScreen("Thermal Monitor", "devpulse_thermal", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.screens.ThermalScreen(thermalInfo = dpUiState.thermalInfo)
        }
    }
    composable<DevPulseSensorsDest> {
        val devPulseVm: com.hamraj37.devpulse.ui.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        val dpUiState by devPulseVm.uiState.collectAsState()
        ToolScreen("Sensors Diagnostic", "devpulse_sensors", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.screens.SensorsScreen(sensorInfo = dpUiState.sensorInfo)
        }
    }
    composable<DevPulseCameraDest> {
        val devPulseVm: com.hamraj37.devpulse.ui.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        val dpUiState by devPulseVm.uiState.collectAsState()
        ToolScreen("Camera Specs", "devpulse_camera", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.screens.CameraScreen(
                cameraInfo = dpUiState.cameraInfo,
                selectedCameraId = dpUiState.selectedCameraId,
                onSelectCamera = devPulseVm::selectCamera
            )
        }
    }
    composable<DevPulseTestsDest> {
        val devPulseVm: com.hamraj37.devpulse.ui.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        val dpUiState by devPulseVm.uiState.collectAsState()
        ToolScreen("Hardware Tests", "devpulse_tests", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.screens.TestsScreen(
                testsList = dpUiState.testsList,
                onUpdateTestStatus = devPulseVm::updateTestStatus
            )
        }
    }
    composable<DevPulseRootDest> {
        val devPulseVm: com.hamraj37.devpulse.ui.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        val dpUiState by devPulseVm.uiState.collectAsState()
        ToolScreen("Root Checker", "devpulse_root", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.screens.RootCheckerScreen(
                uiState = dpUiState,
                onBack = { navController.popBackStack() }
            )
        }
    }
    composable<DevPulseIntegrityDest> {
        ToolScreen("Play Integrity", "devpulse_integrity", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.screens.PlayIntegrityScreen(onBack = { navController.popBackStack() })
        }
    }
    composable<DevPulseAppAnalyzerDest> {
        val devPulseVm: com.hamraj37.devpulse.ui.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        val dpUiState by devPulseVm.uiState.collectAsState()
        ToolScreen("App Analyzer", "devpulse_app_analyzer", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.screens.AppAnalyzerScreen(
                uiState = dpUiState,
                onBack = { navController.popBackStack() }
            )
        }
    }
    composable<DevPulseScreenTimeDest> {
        ToolScreen("Screen Time Stats", "devpulse_screen_time", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.screens.ScreenTimeScreen(onBack = { navController.popBackStack() })
        }
    }
    composable<DevPulseFloatingMonitorsDest> {
        ToolScreen("Floating Monitors", "devpulse_floating_monitors", navController, sharedTransitionScope, this@composable) {
            com.hamraj37.devpulse.ui.screens.FloatingMonitorsScreen(onBack = { navController.popBackStack() })
        }
    }
    composable<OmniHomeDest> {
        val innerNavController = androidx.navigation.compose.rememberNavController()
        ToolScreen("Omni Toolbox Hub", "omni_home", navController, sharedTransitionScope, this@composable) {
            omni.toolbox.ui.screens.HomeScreen(
                navController = innerNavController,
                showCategoryCounts = true,
                favorites = emptySet(),
                onToggleFavorite = {}
            )
        }
    }
    composable<OmniBallisticsDest> {
        val innerNavController = androidx.navigation.compose.rememberNavController()
        ToolScreen("Ballistics Simulator", "omni_ballistics", navController, sharedTransitionScope, this@composable) {
            omni.toolbox.ui.screens.science.BallisticsScreen(navController = innerNavController)
        }
    }
    composable<OmniPrimeCheckerDest> {
        val innerNavController = androidx.navigation.compose.rememberNavController()
        ToolScreen("Prime Number Checker", "omni_prime_checker", navController, sharedTransitionScope, this@composable) {
            omni.toolbox.ui.screens.science.PrimeCheckerScreen(navController = innerNavController)
        }
    }
    composable<OmniStarMapDest> {
        val innerNavController = androidx.navigation.compose.rememberNavController()
        ToolScreen("Star Map & Constellations", "omni_star_map", navController, sharedTransitionScope, this@composable) {
            omni.toolbox.ui.screens.astronomy.StarMapScreen(navController = innerNavController)
        }
    }
    composable<OmniMoonPhaseDest> {
        val innerNavController = androidx.navigation.compose.rememberNavController()
        ToolScreen("Moon Phase Pro", "omni_moon_phase", navController, sharedTransitionScope, this@composable) {
            omni.toolbox.ui.screens.astronomy.MoonPhaseScreen(navController = innerNavController)
        }
    }
    composable<OmniTidesDest> {
        val innerNavController = androidx.navigation.compose.rememberNavController()
        ToolScreen("Ocean Tides Predictor", "omni_tides", navController, sharedTransitionScope, this@composable) {
            omni.toolbox.ui.screens.environment.TidesScreen(navController = innerNavController)
        }
    }
    composable<OmniSignalMirrorDest> {
        val innerNavController = androidx.navigation.compose.rememberNavController()
        ToolScreen("Signal Mirror SOS", "omni_signal_mirror", navController, sharedTransitionScope, this@composable) {
            omni.toolbox.ui.screens.survival.SignalMirrorScreen(navController = innerNavController)
        }
    }
    composable<OmniSurvivalGuideDest> {
        val innerNavController = androidx.navigation.compose.rememberNavController()
        ToolScreen("Outdoor Survival Guide", "omni_survival_guide", navController, sharedTransitionScope, this@composable) {
            omni.toolbox.ui.screens.outdoor.SurvivalGuideScreen(navController = innerNavController)
        }
    }
    composable<OmniBeaconNavDest> {
        val innerNavController = androidx.navigation.compose.rememberNavController()
        ToolScreen("Beacon Navigation", "omni_beacon_nav", navController, sharedTransitionScope, this@composable) {
            omni.toolbox.ui.screens.outdoor.BeaconNavigationScreen(navController = innerNavController)
        }
    }
    composable<OmniWeatherForecastDest> {
        val innerNavController = androidx.navigation.compose.rememberNavController()
        ToolScreen("Barometric Weather Forecast", "omni_weather_forecast", navController, sharedTransitionScope, this@composable) {
            omni.toolbox.ui.screens.environment.WeatherForecastScreen(navController = innerNavController)
        }
    }
    composable<OmniTeluguPanchangamDest> {
        val innerNavController = androidx.navigation.compose.rememberNavController()
        val omniVm: omni.toolbox.viewmodel.OmniViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        ToolScreen("Telugu Panchangam", "omni_telugu_panchangam", navController, sharedTransitionScope, this@composable) {
            omni.toolbox.ui.screens.utility.TeluguPanchangamScreen(navController = innerNavController, viewModel = omniVm)
        }
    }
    composable<ToolkitQuickTilesDest> {
        ToolScreen("Toolkit Tiles", "toolkit_quick_tiles", navController, sharedTransitionScope, this@composable) {
            com.toolbox.tiles.QuickTilesManagementScreen(onBack = { navController.popBackStack() })
        }
    }
    composable<EssentialsToolsDest> {
        val context = androidx.compose.ui.platform.LocalContext.current
        ToolScreen("Essentials Tools", "essentials_tools", navController, sharedTransitionScope, this@composable) {
            androidx.compose.foundation.layout.Box(
                modifier = androidx.compose.foundation.layout.Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                androidx.compose.material3.Button(
                    onClick = {
                        try {
                            val intent = android.content.Intent(context, com.sameerasw.essentials.MainActivity::class.java)
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // Handle fallback
                        }
                    }
                ) {
                    androidx.compose.material3.Text("Launch Essentials Suite")
                }
            }
        }
    }
    composable<GslManagerDest> {
        val context = androidx.compose.ui.platform.LocalContext.current
        ToolScreen("GSL Shortcuts", "gsl_manager", navController, sharedTransitionScope, this@composable) {
            androidx.compose.foundation.layout.Box(
                modifier = androidx.compose.foundation.layout.Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                androidx.compose.material3.Button(
                    onClick = {
                        try {
                            val intent = android.content.Intent(context, com.wstxda.gsl.activity.ManagerActivity::class.java)
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // Handle fallback
                        }
                    }
                ) {
                    androidx.compose.material3.Text("Launch GSL Manager")
                }
            }
        }
    }
    composable<AppManagerInspectorDest> {
        val context = androidx.compose.ui.platform.LocalContext.current
        ToolScreen("App Manager", "appmanager_inspector", navController, sharedTransitionScope, this@composable) {
            androidx.compose.foundation.layout.Box(
                modifier = androidx.compose.foundation.layout.Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                androidx.compose.material3.Button(
                    onClick = {
                        try {
                            val intent = android.content.Intent(context, io.github.muntashirakon.AppManager.main.MainActivity::class.java)
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // Handle fallback
                        }
                    }
                ) {
                    androidx.compose.material3.Text("Launch App Manager")
                }
            }
        }
    }
    composable<InureManagerDest> {
        val context = androidx.compose.ui.platform.LocalContext.current
        ToolScreen("Inure Manager", "inure_manager", navController, sharedTransitionScope, this@composable) {
            androidx.compose.foundation.layout.Box(
                modifier = androidx.compose.foundation.layout.Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                androidx.compose.material3.Button(
                    onClick = {
                        try {
                            val intent = android.content.Intent(context, app.simple.inure.activities.app.MainActivity::class.java)
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // Handle fallback
                        }
                    }
                ) {
                    androidx.compose.material3.Text("Launch Inure Manager")
                }
            }
        }
    }
}
