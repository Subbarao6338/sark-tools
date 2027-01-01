//! Pure wasm32-safe financial, health, and math calculators.

use sark_tools_common::CoreError;

/// Result of a loan / EMI calculation.
#[derive(Debug, Clone, Copy, PartialEq)]
pub struct EmiResult {
    pub monthly_payment: f64,
    pub total_payment: f64,
    pub total_interest: f64,
}

/// Calculate Equated Monthly Installment (EMI) for a fixed-rate loan.
pub fn calculate_emi(
    principal: f64,
    annual_rate_percent: f64,
    months: u32,
) -> Result<EmiResult, CoreError> {
    if !principal.is_finite() || principal <= 0.0 {
        return Err(CoreError::InvalidInput("principal must be positive".to_string()));
    }
    if !annual_rate_percent.is_finite() || annual_rate_percent < 0.0 {
        return Err(CoreError::InvalidInput("annual rate must be non-negative".to_string()));
    }
    if months == 0 {
        return Err(CoreError::InvalidInput("months must be >= 1".to_string()));
    }
    let monthly_payment = if annual_rate_percent == 0.0 {
        principal / f64::from(months)
    } else {
        let r = annual_rate_percent / 12.0 / 100.0;
        let factor = (1.0 + r).powf(f64::from(months));
        principal * r * factor / (factor - 1.0)
    };
    let total_payment = monthly_payment * f64::from(months);
    let total_interest = total_payment - principal;
    Ok(EmiResult {
        monthly_payment,
        total_payment,
        total_interest,
    })
}

/// Calculate compound interest ending balance.
pub fn calculate_compound_interest(
    principal: f64,
    annual_rate_percent: f64,
    years: f64,
    compounds_per_year: u32,
) -> Result<f64, CoreError> {
    if !principal.is_finite() || principal < 0.0 {
        return Err(CoreError::InvalidInput("principal must be non-negative".to_string()));
    }
    if !annual_rate_percent.is_finite() || !years.is_finite() || years < 0.0 {
        return Err(CoreError::InvalidInput("rate and years must be valid".to_string()));
    }
    if compounds_per_year == 0 {
        return Err(CoreError::InvalidInput("compounds_per_year must be >= 1".to_string()));
    }
    let r = annual_rate_percent / 100.0;
    let n = f64::from(compounds_per_year);
    Ok(principal * (1.0 + r / n).powf(n * years))
}

/// Body Mass Index (BMI) calculation (weight in kg, height in cm).
pub fn calculate_bmi(weight_kg: f64, height_cm: f64) -> Result<(f64, &'static str), CoreError> {
    if !weight_kg.is_finite() || weight_kg <= 0.0 {
        return Err(CoreError::InvalidInput("weight must be positive".to_string()));
    }
    if !height_cm.is_finite() || height_cm <= 0.0 {
        return Err(CoreError::InvalidInput("height must be positive".to_string()));
    }
    let h_m = height_cm / 100.0;
    let bmi = weight_kg / (h_m * h_m);
    let category = if bmi < 18.5 {
        "underweight"
    } else if bmi < 25.0 {
        "normal"
    } else if bmi < 30.0 {
        "overweight"
    } else {
        "obese"
    };
    Ok((bmi, category))
}

/// Solve real roots of `a*x^2 + b*x + c = 0`.
pub fn solve_quadratic(a: f64, b: f64, c: f64) -> Result<Vec<f64>, CoreError> {
    if !a.is_finite() || !b.is_finite() || !c.is_finite() {
        return Err(CoreError::InvalidInput("coefficients must be finite".to_string()));
    }
    if a.abs() < f64::EPSILON {
        if b.abs() < f64::EPSILON {
            return Err(CoreError::InvalidInput("not an equation in x".to_string()));
        }
        return Ok(vec![-c / b]);
    }
    let disc = b * b - 4.0 * a * c;
    if disc < 0.0 {
        Ok(vec![])
    } else if disc.abs() < f64::EPSILON {
        Ok(vec![-b / (2.0 * a)])
    } else {
        let sqrt_d = disc.sqrt();
        let mut roots = vec![(-b - sqrt_d) / (2.0 * a), (-b + sqrt_d) / (2.0 * a)];
        roots.sort_by(|x, y| x.total_cmp(y));
        Ok(roots)
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn emi_zero_interest_divides_evenly() {
        let res = calculate_emi(1200.0, 0.0, 12).unwrap();
        assert!((res.monthly_payment - 100.0).abs() < 1e-9);
        assert!(res.total_interest.abs() < 1e-9);
    }

    #[test]
    fn emi_positive_interest_matches_expected() {
        let res = calculate_emi(100_000.0, 12.0, 12).unwrap();
        assert!((res.monthly_payment - 8884.88).abs() < 0.05);
    }

    #[test]
    fn compound_interest_works() {
        let total = calculate_compound_interest(1000.0, 10.0, 2.0, 1).unwrap();
        assert!((total - 1210.0).abs() < 1e-9);
    }

    #[test]
    fn bmi_categories_are_accurate() {
        let (bmi, cat) = calculate_bmi(70.0, 175.0).unwrap();
        assert!((bmi - 22.857).abs() < 0.01);
        assert_eq!(cat, "normal");
    }

    #[test]
    fn quadratic_solver_handles_two_one_zero_and_linear() {
        assert_eq!(solve_quadratic(1.0, -3.0, 2.0).unwrap(), vec![1.0, 2.0]);
        assert_eq!(solve_quadratic(1.0, 2.0, 1.0).unwrap(), vec![-1.0]);
        assert!(solve_quadratic(1.0, 0.0, 1.0).unwrap().is_empty());
        assert_eq!(solve_quadratic(0.0, 2.0, -6.0).unwrap(), vec![3.0]);
    }
}
