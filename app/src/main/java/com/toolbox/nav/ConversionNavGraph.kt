package com.toolbox.nav

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.toolbox.conversion.EpicConvertersCalculatorsScreen
import com.toolbox.conversion.algebra.MatrixCalcScreen
import com.toolbox.conversion.aspectratio.AspectRatioScreen
import com.toolbox.conversion.basiccalc.BasicCalculatorScreen
import com.toolbox.conversion.billsplit.BillSplitScreen
import com.toolbox.conversion.bmi.BmiCalculatorScreen
import com.toolbox.conversion.bmr.BmrCalculatorScreen
import com.toolbox.conversion.calculator.CalculatorScreen
import com.toolbox.conversion.contrast.ContrastCheckerScreen
import com.toolbox.conversion.currency.CurrencyConverterScreen
import com.toolbox.conversion.datecalc.DateCalculatorScreen
import com.toolbox.conversion.devsuite.ColorConverterScreen
import com.toolbox.conversion.devsuite.HtmlEntityScreen
import com.toolbox.conversion.devsuite.JsonFormatterScreen
import com.toolbox.conversion.devsuite.RegexTesterScreen
import com.toolbox.conversion.devsuite.TimestampConverterScreen
import com.toolbox.conversion.devsuite.UuidGeneratorScreen
import com.toolbox.conversion.discount.DiscountCalculatorScreen
import com.toolbox.conversion.emi.EmiCalculatorScreen
import com.toolbox.conversion.financial.FinancialCalculatorScreen
import com.toolbox.conversion.formula.FormulaScreen
import com.toolbox.conversion.fraction.FractionCalculatorScreen
import com.toolbox.conversion.fuel.FuelCalculatorScreen
import com.toolbox.conversion.gst.GstCalculatorScreen
import com.toolbox.conversion.healthsuite.IdealWeightCalculatorScreen
import com.toolbox.conversion.healthsuite.PregnancyCalculatorScreen
import com.toolbox.conversion.healthsuite.SleepCycleScreen
import com.toolbox.conversion.healthsuite.WaterReminderScreen
import com.toolbox.conversion.mathutils.MathUtilitiesScreen
import com.toolbox.conversion.numberbase.BinaryBitwiseScreen
import com.toolbox.conversion.numberbase.NumberBaseScreen
import com.toolbox.conversion.paint.PaintCalculatorScreen
import com.toolbox.conversion.percentage.PercentageScreen
import com.toolbox.conversion.ratio.RatioCalculatorScreen
import com.toolbox.conversion.recipe.RecipeScalerScreen
import com.toolbox.conversion.screwbolt.ResistorColorCalcScreen
import com.toolbox.conversion.screwbolt.ScrewBoltScreen
import com.toolbox.conversion.tipcalculator.TipCalculatorScreen
import com.toolbox.conversion.unitcircle.UnitCircleScreen
import com.toolbox.conversion.unitconverter.UnitCategory
import com.toolbox.conversion.unitconverter.UnitConverterScreen
import com.toolbox.conversion.unitprice.UnitPriceScreen
import com.toolbox.conversion.units.DataStorageConverterScreen
import com.toolbox.conversion.units.DedicatedUnitConverterScreen
import com.toolbox.conversion.units.LengthConverterScreen
import com.toolbox.conversion.units.TemperatureConverterScreen
import com.toolbox.conversion.units.WeightConverterScreen
import com.toolbox.conversion.wiregauge.WireGaugeScreen

/** Unit, math, finance, and domain converter routes. */
@OptIn(ExperimentalSharedTransitionApi::class)
internal fun NavGraphBuilder.conversionNavGraph(
    navController: NavController,
    sharedTransitionScope: SharedTransitionScope,
    startDest: Any,
    isDefaultTool: Boolean,
) {
    composable<UnitConverter> { ToolScreen("Unit Converter", "unit_converter", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is UnitConverter) { UnitConverterScreen() } }
    composable<PercentageCalculator> { ToolScreen("Percentage", "percentage", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is PercentageCalculator) { PercentageScreen() } }
    composable<TipCalculator> { ToolScreen("Tip Calculator", "tip_calculator", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is TipCalculator) { TipCalculatorScreen() } }
    composable<NumberBase> { ToolScreen("Number Base", "number_base", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is NumberBase) { NumberBaseScreen() } }
    composable<ScientificCalculator> { ToolScreen("Calculator", "scientific_calculator", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is ScientificCalculator) { CalculatorScreen() } }
    composable<DateCalculator> { ToolScreen("Date/Age Calculator", "date_calculator", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is DateCalculator) { DateCalculatorScreen() } }
    composable<BmiCalculator> { ToolScreen("BMI Calculator", "bmi_calculator", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is BmiCalculator) { BmiCalculatorScreen() } }
    composable<AspectRatio> { ToolScreen("Aspect Ratio", "aspect_ratio", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is AspectRatio) { AspectRatioScreen() } }
    composable<EmiCalculator> { ToolScreen("Loan/EMI Calculator", "emi_calculator", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is EmiCalculator) { EmiCalculatorScreen() } }
    composable<FormulaReference> { ToolScreen("Formulas", "formula_reference", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is FormulaReference) { FormulaScreen() } }
    composable<WireGauge> { ToolScreen("Wire Gauge", "wire_gauge", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is WireGauge) { WireGaugeScreen() } }
    composable<PaintCalculator> { ToolScreen("Paint Calculator", "paint_calculator", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is PaintCalculator) { PaintCalculatorScreen() } }
    composable<ScrewBolt> { ToolScreen("Screw & Bolt", "screw_bolt", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is ScrewBolt) { ScrewBoltScreen() } }
    composable<UnitCircle> { ToolScreen("Unit Circle", "unit_circle", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is UnitCircle) { UnitCircleScreen() } }
    composable<UnitPrice> { ToolScreen("Unit Price", "unit_price", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is UnitPrice, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { UnitPriceScreen() } }
    composable<BillSplit> { ToolScreen("Bill Split", "bill_split", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is BillSplit, accent = androidx.compose.ui.graphics.Color(0xFF43A047)) { BillSplitScreen() } }
    composable<CurrencyConverter> { ToolScreen("Currency", "currency_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF1976D2)) { CurrencyConverterScreen() } }
    composable<FuelCalculator> { ToolScreen("Fuel Economy", "fuel_calculator", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFFE65100)) { FuelCalculatorScreen() } }
    composable<DiscountCalculator> { ToolScreen("Discount Calculator", "discount_calculator", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFFD81B60)) { DiscountCalculatorScreen() } }
    composable<GstCalculator> { ToolScreen("GST / Tax Calculator", "gst_calculator", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF1976D2)) { GstCalculatorScreen() } }
    composable<FinancialCalculators> { ToolScreen("Financial Calculators", "financial_calculators", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { FinancialCalculatorScreen() } }
    composable<MathUtilities> { ToolScreen("Math Utilities", "math_utilities", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF6B5BAE)) { MathUtilitiesScreen() } }
    composable<BmrCalculator> { ToolScreen("BMR & Calories", "bmr_calculator", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF1976D2)) { BmrCalculatorScreen() } }
    composable<ContrastChecker> { ToolScreen("Contrast Checker", "contrast_checker", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF0097A7)) { ContrastCheckerScreen() } }
    composable<RecipeScaler> { ToolScreen("Recipe Scaler", "recipe_scaler", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFFE65100)) { RecipeScalerScreen() } }
    composable<LengthConverter> { ToolScreen("Length Converter", "length_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { LengthConverterScreen() } }
    composable<WeightConverter> { ToolScreen("Weight Converter", "weight_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { WeightConverterScreen() } }
    composable<TemperatureConverter> { ToolScreen("Temperature Converter", "temperature_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { TemperatureConverterScreen() } }
    composable<StorageConverter> { ToolScreen("Data Storage Converter", "storage_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { DataStorageConverterScreen() } }
    composable<VolumeConverter> { ToolScreen("Volume Converter", "volume_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { DedicatedUnitConverterScreen(UnitCategory.Volume, "Volume") } }
    composable<SpeedConverter> { ToolScreen("Speed Converter", "speed_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { DedicatedUnitConverterScreen(UnitCategory.Speed, "Speed") } }
    composable<AreaConverter> { ToolScreen("Area Converter", "area_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { DedicatedUnitConverterScreen(UnitCategory.Area, "Area") } }
    composable<TimeConverter> { ToolScreen("Time Converter", "time_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { DedicatedUnitConverterScreen(UnitCategory.Time, "Time") } }
    composable<PressureConverter> { ToolScreen("Pressure Converter", "pressure_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { DedicatedUnitConverterScreen(UnitCategory.Pressure, "Pressure") } }
    composable<EnergyConverter> { ToolScreen("Energy Converter", "energy_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { DedicatedUnitConverterScreen(UnitCategory.Energy, "Energy") } }
    composable<PowerConverter> { ToolScreen("Power Converter", "power_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { DedicatedUnitConverterScreen(UnitCategory.Power, "Power") } }
    composable<ForceConverter> { ToolScreen("Force Converter", "force_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { DedicatedUnitConverterScreen(UnitCategory.Force, "Force") } }
    composable<TorqueConverter> { ToolScreen("Torque Converter", "torque_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { DedicatedUnitConverterScreen(UnitCategory.Torque, "Torque") } }
    composable<DensityConverter> { ToolScreen("Density Converter", "density_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { DedicatedUnitConverterScreen(UnitCategory.Density, "Density") } }
    composable<FuelEconomyConverter> { ToolScreen("Fuel Economy Converter", "fuel_economy_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { DedicatedUnitConverterScreen(UnitCategory.FuelEconomy, "Fuel Economy") } }
    composable<AngleConverter> { ToolScreen("Angle Converter", "angle_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { DedicatedUnitConverterScreen(UnitCategory.Angle, "Angle") } }
    composable<FrequencyConverter> { ToolScreen("Frequency Converter", "frequency_converter", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFF2E7D32)) { DedicatedUnitConverterScreen(UnitCategory.Frequency, "Frequency") } }
    composable<EquationSolver> { ToolScreen("Equation Solver", "equation_solver", navController, sharedTransitionScope, this@composable) { com.toolbox.conversion.algebra.EquationSolverScreen() } }
    composable<GeometryCalculator> { ToolScreen("Geometry & Shapes", "geometry_calculator", navController, sharedTransitionScope, this@composable) { com.toolbox.conversion.geometry.GeometryCalculatorScreen() } }
    composable<InvestmentCalculator> { ToolScreen("Investment & TVM", "investment_calculator", navController, sharedTransitionScope, this@composable) { com.toolbox.conversion.financial.InvestmentCalculatorScreen() } }
    composable<GpaCalculator> { ToolScreen("GPA / CGPA", "gpa_calculator", navController, sharedTransitionScope, this@composable) { com.toolbox.conversion.gpa.GpaCalculatorScreen() } }
    composable<BasicCalculator> { ToolScreen("Basic Calculator", "basic_calculator", navController, sharedTransitionScope, this@composable) { BasicCalculatorScreen() } }
    composable<FractionCalculator> { ToolScreen("Fraction Calculator", "fraction_calculator", navController, sharedTransitionScope, this@composable) { FractionCalculatorScreen() } }
    composable<RatioCalculator> { ToolScreen("Ratio & Proportion", "ratio_calculator", navController, sharedTransitionScope, this@composable) { RatioCalculatorScreen() } }
    composable<JsonFormatter> { ToolScreen("JSON Formatter", "json_formatter", navController, sharedTransitionScope, this@composable) { JsonFormatterScreen() } }
    composable<UuidGenerator> { ToolScreen("UUID Generator", "uuid_generator", navController, sharedTransitionScope, this@composable) { UuidGeneratorScreen() } }
    composable<ColorConverter> { ToolScreen("Color Converter", "color_converter", navController, sharedTransitionScope, this@composable) { ColorConverterScreen() } }
    composable<HtmlEntityTool> { ToolScreen("HTML Entities", "html_entity_tool", navController, sharedTransitionScope, this@composable) { HtmlEntityScreen() } }
    composable<TimestampConverter> { ToolScreen("Timestamp Converter", "timestamp_converter", navController, sharedTransitionScope, this@composable) { TimestampConverterScreen() } }
    composable<RegexTester> { ToolScreen("Regex Tester", "regex_tester", navController, sharedTransitionScope, this@composable) { RegexTesterScreen() } }
    composable<WaterReminder> { ToolScreen("Water Tracker", "water_reminder", navController, sharedTransitionScope, this@composable) { WaterReminderScreen() } }
    composable<PregnancyCalculator> { ToolScreen("Pregnancy Calculator", "pregnancy_calculator", navController, sharedTransitionScope, this@composable) { PregnancyCalculatorScreen() } }
    composable<IdealWeightCalculator> { ToolScreen("Ideal Weight", "ideal_weight_calculator", navController, sharedTransitionScope, this@composable) { IdealWeightCalculatorScreen() } }
    composable<SleepCycleCalculator> { ToolScreen("Sleep Cycle", "sleep_cycle_calculator", navController, sharedTransitionScope, this@composable) { SleepCycleScreen() } }
    composable<MatrixCalc> { ToolScreen("Matrix Calculator", "matrix_calc", navController, sharedTransitionScope, this@composable) { MatrixCalcScreen() } }
    composable<BinaryBitwise> { ToolScreen("Bitwise Calculator", "binary_bitwise", navController, sharedTransitionScope, this@composable) { BinaryBitwiseScreen() } }
    composable<ResistorColorCalc> { ToolScreen("Resistor Color Code", "resistor_color_calc", navController, sharedTransitionScope, this@composable) { ResistorColorCalcScreen() } }
    composable<EpicDatediff> { ToolScreen("Date Difference", "datediff", navController, sharedTransitionScope, this@composable) { com.toolbox.conversion.EpicConvertersCalculatorsScreen("datediff") } }
    composable<EpicSubnet> { ToolScreen("Subnet Calculator", "subnet", navController, sharedTransitionScope, this@composable) { com.toolbox.conversion.EpicConvertersCalculatorsScreen("subnet") } }
    composable<EpicWordRank> { ToolScreen("Word Rank Calculator", "word-rank", navController, sharedTransitionScope, this@composable) { com.toolbox.conversion.EpicConvertersCalculatorsScreen("word-rank") } }
    composable<EpicJsonCsv> { ToolScreen("JSON ↔ CSV Converter", "json-csv", navController, sharedTransitionScope, this@composable) { com.toolbox.conversion.EpicConvertersCalculatorsScreen("json-csv") } }
    composable<EpicXmlJson> { ToolScreen("XML ↔ JSON Converter", "xml-json", navController, sharedTransitionScope, this@composable) { com.toolbox.conversion.EpicConvertersCalculatorsScreen("xml-json") } }
    composable<EpicYaml> { ToolScreen("YAML ↔ JSON Converter", "yaml", navController, sharedTransitionScope, this@composable) { com.toolbox.conversion.EpicConvertersCalculatorsScreen("yaml") } }
    composable<EpicBase64> { ToolScreen("Base64 Converter", "base64", navController, sharedTransitionScope, this@composable) { com.toolbox.conversion.EpicConvertersCalculatorsScreen("base64") } }
    composable<EpicTimezone> { ToolScreen("Timezone Converter", "timezone", navController, sharedTransitionScope, this@composable) { com.toolbox.conversion.EpicConvertersCalculatorsScreen("timezone") } }
    composable<EpicBatch> { ToolScreen("Batch Converter", "batch", navController, sharedTransitionScope, this@composable) { com.toolbox.conversion.EpicConvertersCalculatorsScreen("batch") } }
    composable<TsvConverterDest> { ToolScreen("TSV Converter", "tsv_converter", navController, sharedTransitionScope, this@composable) { com.toolbox.conversion.TsvConverterScreen() } }
}
