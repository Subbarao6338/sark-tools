//! Pure wasm32-safe text utilities (stats, dedupe/sort, roman numerals, case conversion).

use std::collections::HashSet;

use sark_tools_common::CoreError;

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct TextStats {
    pub chars: usize,
    pub chars_no_whitespace: usize,
    pub words: usize,
    pub lines: usize,
}

pub fn text_stats(input: &str) -> TextStats {
    let chars = input.chars().count();
    let chars_no_whitespace = input.chars().filter(|c| !c.is_whitespace()).count();
    let words = input.split_whitespace().count();
    let lines = if input.is_empty() { 0 } else { input.lines().count() };
    TextStats {
        chars,
        chars_no_whitespace,
        words,
        lines,
    }
}

pub fn sort_and_dedupe_lines(input: &str, dedupe: bool, case_sensitive: bool) -> String {
    let mut lines: Vec<&str> = input.lines().collect();
    if case_sensitive {
        lines.sort_unstable();
    } else {
        lines.sort_unstable_by_key(|s| s.to_ascii_lowercase());
    }
    if dedupe {
        let mut seen = HashSet::new();
        lines.retain(|line| {
            let key = if case_sensitive {
                (*line).to_string()
            } else {
                line.to_ascii_lowercase()
            };
            seen.insert(key)
        });
    }
    lines.join("\n")
}

pub fn to_roman(num: u32) -> Result<String, CoreError> {
    if num == 0 || num > 3999 {
        return Err(CoreError::InvalidInput("number must be between 1 and 3999".to_string()));
    }
    const TABLE: &[(u32, &str)] = &[
        (1000, "M"),
        (900, "CM"),
        (500, "D"),
        (400, "CD"),
        (100, "C"),
        (90, "XC"),
        (50, "L"),
        (40, "XL"),
        (10, "X"),
        (9, "IX"),
        (5, "V"),
        (4, "IV"),
        (1, "I"),
    ];
    let mut rem = num;
    let mut out = String::new();
    for &(val, sym) in TABLE {
        while rem >= val {
            out.push_str(sym);
            rem -= val;
        }
    }
    Ok(out)
}

pub fn from_roman(input: &str) -> Result<u32, CoreError> {
    let s = input.trim().to_ascii_uppercase();
    if s.is_empty() {
        return Err(CoreError::InvalidInput("empty roman numeral".to_string()));
    }
    let val_of = |b: u8| -> Result<u32, CoreError> {
        match b {
            b'I' => Ok(1),
            b'V' => Ok(5),
            b'X' => Ok(10),
            b'L' => Ok(50),
            b'C' => Ok(100),
            b'D' => Ok(500),
            b'M' => Ok(1000),
            _ => Err(CoreError::InvalidInput(format!("invalid roman symbol: {}", b as char))),
        }
    };
    let bytes = s.as_bytes();
    let mut total = 0u32;
    for i in 0..bytes.len() {
        let curr = val_of(bytes[i])?;
        let next = if i + 1 < bytes.len() {
            val_of(bytes[i + 1])?
        } else {
            0
        };
        if curr < next {
            total = total.saturating_sub(curr);
        } else {
            total += curr;
        }
    }
    if to_roman(total)? != s {
        return Err(CoreError::InvalidInput(format!("non-canonical roman numeral: {input}")));
    }
    Ok(total)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn stats_count_correctly() {
        let s = text_stats("hello world\nsecond line");
        assert_eq!(s.words, 4);
        assert_eq!(s.lines, 2);
        assert_eq!(s.chars_no_whitespace, 20);
    }

    #[test]
    fn sort_dedupe_works() {
        assert_eq!(sort_and_dedupe_lines("banana\napple\nApple\ncherry", true, false), "apple\nbanana\ncherry");
    }

    #[test]
    fn roman_round_trip() {
        assert_eq!(to_roman(2027).unwrap(), "MMXXVII");
        assert_eq!(from_roman("MCMXCIV").unwrap(), 1994);
        assert!(to_roman(0).is_err());
        assert!(from_roman("IIII").is_err());
    }
}
