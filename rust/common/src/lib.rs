//! Shared wasm32-safe models, localization (English & Telugu), and traits
//! used by both Sark Tools (`app.sark.tools`) and Sark System Tools (`sark.tools.sys`).

use std::fmt;

/// The two app families maintained in this repository.
#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash)]
pub enum AppFamily {
    /// Standard toolbox (`app.sark.tools` on Android, `Sark Tools` on desktop/web).
    Tools,
    /// System tools (`sark.tools.sys` on every platform, zero network permission).
    Sys,
}

impl AppFamily {
    pub const fn identifier(self) -> &'static str {
        match self {
            AppFamily::Tools => "app.sark.tools",
            AppFamily::Sys => "sark.tools.sys",
        }
    }
}

/// Supported target platforms.
#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash)]
pub enum Platform {
    Android,
    Windows,
    Linux,
    Web,
}

/// Availability status of a tool on a given platform.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum PlatformSupport {
    Supported,
    Limited(&'static str),
    NotApplicable(&'static str),
}

impl PlatformSupport {
    pub const fn is_available(self) -> bool {
        !matches!(self, PlatformSupport::NotApplicable(_))
    }

    pub const fn label(self) -> &'static str {
        match self {
            PlatformSupport::Supported => "supported",
            PlatformSupport::Limited(_) => "limited",
            PlatformSupport::NotApplicable(_) => "n/a",
        }
    }
}

/// Supported app locales: strictly English and Telugu only.
#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash, Default)]
pub enum Locale {
    #[default]
    En,
    Te,
}

impl Locale {
    pub const fn code(self) -> &'static str {
        match self {
            Locale::En => "en",
            Locale::Te => "te",
        }
    }

    pub fn from_code(code: &str) -> Self {
        match code.trim().to_ascii_lowercase().as_str() {
            "te" | "te-in" | "telugu" => Locale::Te,
            _ => Locale::En,
        }
    }
}

/// Permission tier for System Tools operations.
#[derive(Debug, Clone, Copy, PartialEq, Eq, PartialOrd, Ord, Hash)]
pub enum PermissionTier {
    /// Tier 0: Normal invoking user, no elevation or special access.
    Tier0Normal,
    /// Tier 1: On-demand elevated helper (UAC / polkit) or one-time ADB grant.
    Tier1OnDemand,
    /// Tier 2: Optional persistent helper / background service with visible indicator.
    Tier2Persistent,
}

/// Platform support matrix for a single tool descriptor.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct PlatformMatrix {
    pub android: PlatformSupport,
    pub windows: PlatformSupport,
    pub linux: PlatformSupport,
    pub web: PlatformSupport,
}

impl PlatformMatrix {
    pub const ALL_SUPPORTED: Self = Self {
        android: PlatformSupport::Supported,
        windows: PlatformSupport::Supported,
        linux: PlatformSupport::Supported,
        web: PlatformSupport::Supported,
    };

    pub const fn for_platform(self, platform: Platform) -> PlatformSupport {
        match platform {
            Platform::Android => self.android,
            Platform::Windows => self.windows,
            Platform::Linux => self.linux,
            Platform::Web => self.web,
        }
    }
}

/// Canonical registry entry shared by core, adapters, and UIs.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct ToolDescriptor {
    pub id: &'static str,
    pub category: &'static str,
    pub family: AppFamily,
    pub title_en: &'static str,
    pub title_te: &'static str,
    pub instructions_en: &'static str,
    pub instructions_te: &'static str,
    pub platforms: PlatformMatrix,
    pub supports_quick_tile: bool,
    pub supports_home_shortcut: bool,
}

impl ToolDescriptor {
    pub const fn title(self, locale: Locale) -> &'static str {
        match locale {
            Locale::En => self.title_en,
            Locale::Te => self.title_te,
        }
    }

    pub const fn instructions(self, locale: Locale) -> &'static str {
        match locale {
            Locale::En => self.instructions_en,
            Locale::Te => self.instructions_te,
        }
    }
}

/// Core progress/event sink mapped to Kotlin Flow, Dart Stream, and Web Worker postMessage.
pub trait EventSink<T> {
    fn emit(&self, event: T);
}

/// Structured error shared across core crates and adapters.
#[derive(Debug, Clone, PartialEq, Eq)]
pub enum CoreError {
    InvalidInput(String),
    NotFound(String),
    Unsupported(String),
    PermissionDenied(String),
}

impl fmt::Display for CoreError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            CoreError::InvalidInput(msg) => write!(f, "invalid input: {msg}"),
            CoreError::NotFound(msg) => write!(f, "not found: {msg}"),
            CoreError::Unsupported(msg) => write!(f, "unsupported: {msg}"),
            CoreError::PermissionDenied(msg) => write!(f, "permission denied: {msg}"),
        }
    }
}

impl std::error::Error for CoreError {}

/// Escape a string for safe inclusion inside a JSON string literal.
pub fn json_escape(input: &str) -> String {
    let mut out = String::with_capacity(input.len() + 2);
    for ch in input.chars() {
        match ch {
            '"' => out.push_str("\\\""),
            '\\' => out.push_str("\\\\"),
            '\n' => out.push_str("\\n"),
            '\r' => out.push_str("\\r"),
            '\t' => out.push_str("\\t"),
            c if (c as u32) < 0x20 => {
                out.push_str(&format!("\\u{:04x}", c as u32));
            }
            c => out.push(c),
        }
    }
    out
}

/// Format a floating-point value compactly without trailing zeros.
pub fn format_number(value: f64, decimals: usize) -> String {
    if !value.is_finite() {
        return value.to_string();
    }
    let formatted = format!("{value:.decimals$}");
    if decimals == 0 {
        return formatted;
    }
    let trimmed = formatted.trim_end_matches('0').trim_end_matches('.');
    if trimmed == "-0" || trimmed.is_empty() {
        "0".to_string()
    } else {
        trimmed.to_string()
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn locale_parsing_restricts_to_en_and_te() {
        assert_eq!(Locale::from_code("te"), Locale::Te);
        assert_eq!(Locale::from_code("te-IN"), Locale::Te);
        assert_eq!(Locale::from_code("en"), Locale::En);
        assert_eq!(Locale::from_code("fr"), Locale::En);
    }

    #[test]
    fn app_family_identifiers_match_contract() {
        assert_eq!(AppFamily::Tools.identifier(), "app.sark.tools");
        assert_eq!(AppFamily::Sys.identifier(), "sark.tools.sys");
    }

    #[test]
    fn format_number_trims_zeros_and_negative_zero() {
        assert_eq!(format_number(12.3400, 4), "12.34");
        assert_eq!(format_number(10.0, 2), "10");
        assert_eq!(format_number(-0.0001, 2), "0");
    }

    #[test]
    fn json_escape_handles_control_chars() {
        assert_eq!(json_escape("a\"b\\c\nd"), "a\\\"b\\\\c\\nd");
    }
}
