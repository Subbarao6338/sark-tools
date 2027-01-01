//! Pure wasm32-safe date arithmetic (Howard Hinnant's civil-date algorithm).

use sark_tools_common::CoreError;

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct CivilDate {
    pub year: i32,
    pub month: u8,
    pub day: u8,
}

impl CivilDate {
    pub fn new(year: i32, month: u8, day: u8) -> Result<Self, CoreError> {
        if !(1..=12).contains(&month) {
            return Err(CoreError::InvalidInput("month must be 1..=12".to_string()));
        }
        let max_day = days_in_month(year, month);
        if day == 0 || day > max_day {
            return Err(CoreError::InvalidInput(format!("invalid day {day} for {year}-{month:02}")));
        }
        Ok(Self { year, month, day })
    }

    /// Days since Unix epoch (1970-01-01).
    pub fn to_epoch_days(self) -> i64 {
        let y = i64::from(self.year) - if self.month <= 2 { 1 } else { 0 };
        let era = if y >= 0 { y } else { y - 399 } / 400;
        let yoe = (y - era * 400) as u64;
        let m = u64::from(self.month);
        let d = u64::from(self.day);
        let doy = (153 * (if m > 2 { m - 3 } else { m + 9 }) + 2) / 5 + d - 1;
        let doe = yoe * 365 + yoe / 4 - yoe / 100 + doy;
        era * 146_097 + doe as i64 - 719_468
    }

    pub fn from_epoch_days(days: i64) -> Self {
        let z = days + 719_468;
        let era = if z >= 0 { z } else { z - 146_096 } / 146_097;
        let doe = (z - era * 146_097) as u64;
        let yoe = (doe - doe / 1460 + doe / 36_524 - doe / 146_096) / 365;
        let y = (yoe as i64) + era * 400;
        let doy = doe - (365 * yoe + yoe / 4 - yoe / 100);
        let mp = (5 * doy + 2) / 153;
        let d = (doy - (153 * mp + 2) / 5 + 1) as u8;
        let m = (if mp < 10 { mp + 3 } else { mp - 9 }) as u8;
        let year = (y + if m <= 2 { 1 } else { 0 }) as i32;
        Self { year, month: m, day: d }
    }
}

pub const fn is_leap_year(year: i32) -> bool {
    (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
}

pub const fn days_in_month(year: i32, month: u8) -> u8 {
    match month {
        1 | 3 | 5 | 7 | 8 | 10 | 12 => 31,
        4 | 6 | 9 | 11 => 30,
        2 => {
            if is_leap_year(year) {
                29
            } else {
                28
            }
        }
        _ => 0,
    }
}

pub fn days_between(start: CivilDate, end: CivilDate) -> i64 {
    end.to_epoch_days() - start.to_epoch_days()
}

pub fn add_days(date: CivilDate, days: i64) -> CivilDate {
    CivilDate::from_epoch_days(date.to_epoch_days() + days)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn epoch_round_trip_and_leap_years() {
        let epoch = CivilDate::new(1970, 1, 1).unwrap();
        assert_eq!(epoch.to_epoch_days(), 0);
        assert_eq!(CivilDate::from_epoch_days(0), epoch);

        let leap = CivilDate::new(2024, 2, 29).unwrap();
        assert_eq!(add_days(leap, 1), CivilDate::new(2024, 3, 1).unwrap());
        assert!(CivilDate::new(2025, 2, 29).is_err());
    }

    #[test]
    fn days_between_calculates_exact_difference() {
        let a = CivilDate::new(2026, 1, 1).unwrap();
        let b = CivilDate::new(2027, 1, 1).unwrap();
        assert_eq!(days_between(a, b), 365);
    }
}
