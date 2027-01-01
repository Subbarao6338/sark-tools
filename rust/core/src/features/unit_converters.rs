//! Pure wasm32-safe unit conversion engine covering linear and temperature units.

use sark_tools_common::CoreError;

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum UnitCategory {
    Length,
    Weight,
    Temperature,
    Storage,
    Volume,
    Speed,
    Area,
    Time,
    Pressure,
    Energy,
    Power,
    Angle,
    Frequency,
}

fn factor_to_base(category: UnitCategory, unit: &str) -> Result<f64, CoreError> {
    let u = unit.trim().to_ascii_lowercase();
    let factor = match (category, u.as_str()) {
        // Length -> meters
        (UnitCategory::Length, "m" | "meter" | "meters") => 1.0,
        (UnitCategory::Length, "km" | "kilometer" | "kilometers") => 1_000.0,
        (UnitCategory::Length, "cm" | "centimeter" | "centimeters") => 0.01,
        (UnitCategory::Length, "mm" | "millimeter" | "millimeters") => 0.001,
        (UnitCategory::Length, "in" | "inch" | "inches") => 0.0254,
        (UnitCategory::Length, "ft" | "foot" | "feet") => 0.3048,
        (UnitCategory::Length, "yd" | "yard" | "yards") => 0.9144,
        (UnitCategory::Length, "mi" | "mile" | "miles") => 1_609.344,

        // Weight -> kilograms
        (UnitCategory::Weight, "kg" | "kilogram" | "kilograms") => 1.0,
        (UnitCategory::Weight, "g" | "gram" | "grams") => 0.001,
        (UnitCategory::Weight, "mg" | "milligram" | "milligrams") => 0.000_001,
        (UnitCategory::Weight, "lb" | "lbs" | "pound" | "pounds") => 0.453_592_37,
        (UnitCategory::Weight, "oz" | "ounce" | "ounces") => 0.028_349_523_125,
        (UnitCategory::Weight, "t" | "tonne" | "metric_ton") => 1_000.0,

        // Storage -> bytes (binary IEC basis for KiB/MiB/GiB/TiB, SI decimal for KB/MB/GB/TB)
        (UnitCategory::Storage, "b" | "byte" | "bytes") => 1.0,
        (UnitCategory::Storage, "kb") => 1_000.0,
        (UnitCategory::Storage, "mb") => 1_000_000.0,
        (UnitCategory::Storage, "gb") => 1_000_000_000.0,
        (UnitCategory::Storage, "tb") => 1_000_000_000_000.0,
        (UnitCategory::Storage, "kib") => 1_024.0,
        (UnitCategory::Storage, "mib") => 1_048_576.0,
        (UnitCategory::Storage, "gib") => 1_073_741_824.0,
        (UnitCategory::Storage, "tib") => 1_099_511_627_776.0,

        // Volume -> liters
        (UnitCategory::Volume, "l" | "liter" | "liters") => 1.0,
        (UnitCategory::Volume, "ml" | "milliliter" | "milliliters") => 0.001,
        (UnitCategory::Volume, "m3" | "cubic_meter") => 1_000.0,
        (UnitCategory::Volume, "gal" | "gallon" | "us_gal") => 3.785_411_784,
        (UnitCategory::Volume, "cup" | "us_cup") => 0.236_588_236_5,

        // Speed -> m/s
        (UnitCategory::Speed, "m/s" | "mps") => 1.0,
        (UnitCategory::Speed, "km/h" | "kph" | "kmh") => 1.0 / 3.6,
        (UnitCategory::Speed, "mph") => 0.447_04,
        (UnitCategory::Speed, "kn" | "knot" | "knots") => 0.514_444_444_4,

        // Area -> m^2
        (UnitCategory::Area, "m2" | "sqm") => 1.0,
        (UnitCategory::Area, "km2" | "sqkm") => 1_000_000.0,
        (UnitCategory::Area, "cm2" | "sqcm") => 0.000_1,
        (UnitCategory::Area, "ft2" | "sqft") => 0.092_903_04,
        (UnitCategory::Area, "ac" | "acre" | "acres") => 4_046.856_422_4,
        (UnitCategory::Area, "ha" | "hectare" | "hectares") => 10_000.0,

        // Time -> seconds
        (UnitCategory::Time, "ms" | "millisecond") => 0.001,
        (UnitCategory::Time, "s" | "sec" | "second" | "seconds") => 1.0,
        (UnitCategory::Time, "min" | "minute" | "minutes") => 60.0,
        (UnitCategory::Time, "h" | "hr" | "hour" | "hours") => 3_600.0,
        (UnitCategory::Time, "d" | "day" | "days") => 86_400.0,
        (UnitCategory::Time, "wk" | "week" | "weeks") => 604_800.0,

        // Pressure -> pascal
        (UnitCategory::Pressure, "pa") => 1.0,
        (UnitCategory::Pressure, "kpa") => 1_000.0,
        (UnitCategory::Pressure, "bar") => 100_000.0,
        (UnitCategory::Pressure, "psi") => 6_894.757_293_168,
        (UnitCategory::Pressure, "atm") => 101_325.0,

        // Energy -> joule
        (UnitCategory::Energy, "j" | "joule") => 1.0,
        (UnitCategory::Energy, "kj" | "kilojoule") => 1_000.0,
        (UnitCategory::Energy, "cal") => 4.184,
        (UnitCategory::Energy, "kcal") => 4_184.0,
        (UnitCategory::Energy, "wh") => 3_600.0,
        (UnitCategory::Energy, "kwh") => 3_600_000.0,

        // Power -> watt
        (UnitCategory::Power, "w" | "watt") => 1.0,
        (UnitCategory::Power, "kw" | "kilowatt") => 1_000.0,
        (UnitCategory::Power, "mw" | "megawatt") => 1_000_000.0,
        (UnitCategory::Power, "hp" | "horsepower") => 745.699_871_582_3,

        // Angle -> radians
        (UnitCategory::Angle, "rad" | "radian" | "radians") => 1.0,
        (UnitCategory::Angle, "deg" | "degree" | "degrees") => std::f64::consts::PI / 180.0,
        (UnitCategory::Angle, "grad" | "gon") => std::f64::consts::PI / 200.0,
        (UnitCategory::Angle, "turn") => std::f64::consts::TAU,

        // Frequency -> hertz
        (UnitCategory::Frequency, "hz") => 1.0,
        (UnitCategory::Frequency, "khz") => 1_000.0,
        (UnitCategory::Frequency, "mhz") => 1_000_000.0,
        (UnitCategory::Frequency, "ghz") => 1_000_000_000.0,

        _ => return Err(CoreError::InvalidInput(format!("unsupported unit: {unit}"))),
    };
    Ok(factor)
}

/// Convert a value between two units in the given category.
pub fn convert_unit(
    category: UnitCategory,
    value: f64,
    from: &str,
    to: &str,
) -> Result<f64, CoreError> {
    if !value.is_finite() {
        return Err(CoreError::InvalidInput("value must be finite".to_string()));
    }
    if category == UnitCategory::Temperature {
        return convert_temperature(value, from, to);
    }
    let from_factor = factor_to_base(category, from)?;
    let to_factor = factor_to_base(category, to)?;
    Ok((value * from_factor) / to_factor)
}

/// Convert temperature between Celsius (`c`), Fahrenheit (`f`), and Kelvin (`k`).
pub fn convert_temperature(value: f64, from: &str, to: &str) -> Result<f64, CoreError> {
    if !value.is_finite() {
        return Err(CoreError::InvalidInput("value must be finite".to_string()));
    }
    let celsius = match from.trim().to_ascii_lowercase().as_str() {
        "c" | "celsius" => value,
        "f" | "fahrenheit" => (value - 32.0) * 5.0 / 9.0,
        "k" | "kelvin" => value - 273.15,
        other => return Err(CoreError::InvalidInput(format!("unsupported unit: {other}"))),
    };
    match to.trim().to_ascii_lowercase().as_str() {
        "c" | "celsius" => Ok(celsius),
        "f" | "fahrenheit" => Ok(celsius * 9.0 / 5.0 + 32.0),
        "k" | "kelvin" => Ok(celsius + 273.15),
        other => Err(CoreError::InvalidInput(format!("unsupported unit: {other}"))),
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn approx_eq(a: f64, b: f64, tol: f64) {
        assert!((a - b).abs() < tol, "expected {a} ≈ {b} (diff {})", (a - b).abs());
    }

    #[test]
    fn converts_length_and_speed() {
        approx_eq(convert_unit(UnitCategory::Length, 1.0, "mi", "km").unwrap(), 1.609344, 1e-6);
        approx_eq(convert_unit(UnitCategory::Speed, 36.0, "km/h", "m/s").unwrap(), 10.0, 1e-6);
    }

    #[test]
    fn converts_temperature_accurately() {
        approx_eq(convert_temperature(0.0, "c", "f").unwrap(), 32.0, 1e-9);
        approx_eq(convert_temperature(100.0, "c", "k").unwrap(), 373.15, 1e-9);
        approx_eq(convert_temperature(212.0, "f", "c").unwrap(), 100.0, 1e-9);
    }

    #[test]
    fn converts_si_and_iec_storage() {
        approx_eq(convert_unit(UnitCategory::Storage, 1.0, "GiB", "MiB").unwrap(), 1024.0, 1e-6);
        approx_eq(convert_unit(UnitCategory::Storage, 1.0, "GB", "MB").unwrap(), 1000.0, 1e-6);
    }

    #[test]
    fn rejects_invalid_units_and_non_finite() {
        assert!(convert_unit(UnitCategory::Length, 1.0, "lightyear", "m").is_err());
        assert!(convert_unit(UnitCategory::Length, f64::NAN, "m", "km").is_err());
    }
}
