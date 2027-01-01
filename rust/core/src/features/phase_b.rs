//! Phase B core module: Epic Toolbox pure logic & Bookmarks Manager.
//!
//! Includes:
//! - Bookmarks Manager (categories, pins, search, multi-URL entries, T/E/B classification, Netscape HTML export)
//! - Data statistics & z-score anomaly detection
//! - Image Edit Lab adjustments (brightness, contrast, saturation, hue, blur, reset)
//! - SQL / KQL clause formatter
//! - Offline lunar phase / panchangam illumination helper

use sark_tools_common::CoreError;

use super::datetime::CivilDate;

/// Classification for bookmark analysis (`docs/BOOKMARK_ANALYSIS.md`).
#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash)]
pub enum BookmarkClass {
    Tool,
    Embed,
    BookmarkOnly,
}

impl BookmarkClass {
    pub const fn code(self) -> &'static str {
        match self {
            BookmarkClass::Tool => "T",
            BookmarkClass::Embed => "E",
            BookmarkClass::BookmarkOnly => "B",
        }
    }
}

/// A bookmark entry supporting multi-URL items, categories, pins, and T/E/B classification.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct BookmarkEntry {
    pub id: String,
    pub title: String,
    pub category: String,
    pub urls: Vec<String>,
    pub pinned: bool,
    pub class: BookmarkClass,
}

impl BookmarkEntry {
    pub fn matches_query(&self, query: &str) -> bool {
        let q = query.trim().to_ascii_lowercase();
        if q.is_empty() {
            return true;
        }
        self.title.to_ascii_lowercase().contains(&q)
            || self.category.to_ascii_lowercase().contains(&q)
            || self.urls.iter().any(|u| u.to_ascii_lowercase().contains(&q))
    }
}

/// Filter and sort bookmarks (pinned first, then title ascending).
pub fn search_bookmarks<'a>(entries: &'a [BookmarkEntry], query: &str) -> Vec<&'a BookmarkEntry> {
    let mut hits: Vec<&'a BookmarkEntry> = entries
        .iter()
        .filter(|entry| entry.matches_query(query))
        .collect();
    hits.sort_by(|a, b| {
        b.pinned
            .cmp(&a.pinned)
            .then_with(|| a.title.to_ascii_lowercase().cmp(&b.title.to_ascii_lowercase()))
    });
    hits
}

/// Export bookmarks as standard Netscape Bookmark HTML format.
pub fn export_bookmarks_netscape_html(entries: &[BookmarkEntry]) -> String {
    let mut out = String::from(
        "<!DOCTYPE NETSCAPE-Bookmark-file-1>\n\
         <META HTTP-EQUIV=\"Content-Type\" CONTENT=\"text/html; charset=UTF-8\">\n\
         <TITLE>Sark Tools Bookmarks</TITLE>\n<H1>Bookmarks</H1>\n<DL><p>\n",
    );
    for entry in entries {
        for url in &entry.urls {
            let safe_url = html_escape(url);
            let safe_title = html_escape(&entry.title);
            out.push_str(&format!("  <DT><A HREF=\"{safe_url}\">{safe_title}</A>\n"));
        }
    }
    out.push_str("</DL><p>\n");
    out
}

fn html_escape(s: &str) -> String {
    s.replace('&', "&amp;")
        .replace('<', "&lt;")
        .replace('>', "&gt;")
        .replace('"', "&quot;")
}

/// Summary statistics for a numeric series (data analysis & quality checks).
#[derive(Debug, Clone, PartialEq)]
pub struct DataSummary {
    pub count: usize,
    pub mean: f64,
    pub median: f64,
    pub min: f64,
    pub max: f64,
    pub stddev: f64,
    pub outlier_indices: Vec<usize>,
}

/// Compute summary statistics and z-score outlier indices (|z| > threshold).
pub fn analyze_numeric_series(values: &[f64], z_threshold: f64) -> Result<DataSummary, CoreError> {
    if values.is_empty() {
        return Err(CoreError::InvalidInput("numeric series cannot be empty".to_string()));
    }
    if values.iter().any(|v| !v.is_finite()) {
        return Err(CoreError::InvalidInput("numeric series must contain finite values".to_string()));
    }
    let count = values.len();
    let sum: f64 = values.iter().sum();
    let mean = sum / (count as f64);

    let mut sorted = values.to_vec();
    sorted.sort_by(|a, b| a.total_cmp(b));
    let median = if count.is_multiple_of(2) {
        (sorted[count / 2 - 1] + sorted[count / 2]) / 2.0
    } else {
        sorted[count / 2]
    };
    let min = sorted[0];
    let max = sorted[count - 1];
    let variance = values
        .iter()
        .map(|v| {
            let d = v - mean;
            d * d
        })
        .sum::<f64>()
        / (count as f64);
    let stddev = variance.sqrt();

    let threshold = if z_threshold.is_finite() && z_threshold > 0.0 {
        z_threshold
    } else {
        2.5
    };
    let outlier_indices = if stddev > f64::EPSILON {
        values
            .iter()
            .enumerate()
            .filter_map(|(idx, v)| {
                let z = (v - mean).abs() / stddev;
                if z > threshold {
                    Some(idx)
                } else {
                    None
                }
            })
            .collect()
    } else {
        Vec::new()
    };

    Ok(DataSummary {
        count,
        mean,
        median,
        min,
        max,
        stddev,
        outlier_indices,
    })
}

/// Image Privacy / Edit Lab parameters (brightness, contrast, saturation, hue, blur).
#[derive(Debug, Clone, Copy, PartialEq)]
pub struct ImageAdjustments {
    pub brightness: f32, // -1.0 ..= 1.0
    pub contrast: f32,   //  0.0 ..= 3.0
    pub saturation: f32, //  0.0 ..= 3.0
    pub hue_deg: f32,    // -180.0 ..= 180.0
    pub blur_px: f32,    //  0.0 ..= 50.0
}

impl Default for ImageAdjustments {
    fn default() -> Self {
        Self::reset()
    }
}

impl ImageAdjustments {
    pub const fn reset() -> Self {
        Self {
            brightness: 0.0,
            contrast: 1.0,
            saturation: 1.0,
            hue_deg: 0.0,
            blur_px: 0.0,
        }
    }

    pub fn clamped(self) -> Self {
        Self {
            brightness: self.brightness.clamp(-1.0, 1.0),
            contrast: self.contrast.clamp(0.0, 3.0),
            saturation: self.saturation.clamp(0.0, 3.0),
            hue_deg: self.hue_deg.clamp(-180.0, 180.0),
            blur_px: self.blur_px.clamp(0.0, 50.0),
        }
    }
}

/// Lightweight SQL formatter uppercasing keywords and breaking major clauses onto new lines.
pub fn format_sql(query: &str) -> String {
    const KEYWORDS: &[&str] = &[
        "SELECT", "FROM", "WHERE", "GROUP BY", "ORDER BY", "HAVING", "LIMIT", "JOIN",
        "LEFT JOIN", "RIGHT JOIN", "INNER JOIN", "ON", "AND", "OR", "INSERT INTO", "VALUES",
        "UPDATE", "SET", "DELETE FROM",
    ];
    let mut normalized = query.split_whitespace().collect::<Vec<_>>().join(" ");
    for kw in KEYWORDS {
        let lower = kw.to_ascii_lowercase();
        let pattern = format!(" {lower} ");
        let replacement = format!("\n{kw} ");
        let mut out = String::new();
        let lower_norm = normalized.to_ascii_lowercase();
        let mut pos = 0;
        while let Some(found) = lower_norm[pos..].find(&pattern) {
            let abs = pos + found;
            out.push_str(&normalized[pos..abs]);
            out.push_str(&replacement);
            pos = abs + pattern.len();
        }
        out.push_str(&normalized[pos..]);
        normalized = out;
    }
    if normalized.len() >= 6 && normalized[..6].eq_ignore_ascii_case("select") {
        normalized.replace_range(0..6, "SELECT");
    }
    normalized.trim().to_string()
}

/// Approximate offline lunar phase and illumination % (for Panchangam / Astronomy).
#[derive(Debug, Clone, PartialEq)]
pub struct LunarPhaseInfo {
    pub age_days: f64,
    pub illumination_percent: f64,
    pub phase_en: &'static str,
    pub phase_te: &'static str,
}

pub fn lunar_phase(date: CivilDate) -> LunarPhaseInfo {
    const SYNODIC_MONTH: f64 = 29.530_588_67;
    // Reference new moon: 2000-01-06 (~epoch day 10962.76)
    let days_since = (date.to_epoch_days() as f64) - 10_962.76;
    let age = days_since.rem_euclid(SYNODIC_MONTH);
    let illumination = 50.0 * (1.0 - (std::f64::consts::TAU * age / SYNODIC_MONTH).cos());
    let (phase_en, phase_te) = match age {
        a if a < 1.845 => ("New Moon", "అమావాస్య"),
        a if a < 5.536 => ("Waxing Crescent", "శుక్ల పక్షం"),
        a if a < 9.228 => ("First Quarter", "శుక్ల అష్టమి"),
        a if a < 12.919 => ("Waxing Gibbous", "శుక్ల పక్షం"),
        a if a < 16.610 => ("Full Moon", "పౌర్ణమి"),
        a if a < 20.302 => ("Waning Gibbous", "కృష్ణ పక్షం"),
        a if a < 23.993 => ("Last Quarter", "కృష్ణ అష్టమి"),
        a if a < 27.684 => ("Waning Crescent", "కృష్ణ పక్షం"),
        _ => ("New Moon", "అమావాస్య"),
    };
    LunarPhaseInfo {
        age_days: age,
        illumination_percent: illumination,
        phase_en,
        phase_te,
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn bookmarks_search_and_export_netscape() {
        let entries = vec![
            BookmarkEntry {
                id: "1".into(),
                title: "Perchance".into(),
                category: "AI".into(),
                urls: vec!["https://perchance.org/".into()],
                pinned: false,
                class: BookmarkClass::Embed,
            },
            BookmarkEntry {
                id: "2".into(),
                title: "Rust Docs".into(),
                category: "Coding".into(),
                urls: vec!["https://doc.rust-lang.org".into()],
                pinned: true,
                class: BookmarkClass::BookmarkOnly,
            },
        ];
        let found = search_bookmarks(&entries, "");
        assert_eq!(found[0].id, "2");
        let html = export_bookmarks_netscape_html(&entries);
        assert!(html.contains("NETSCAPE-Bookmark-file-1"));
        assert!(html.contains("https://perchance.org/"));
    }

    #[test]
    fn data_analysis_detects_outliers() {
        let summary = analyze_numeric_series(&[10.0, 10.0, 10.0, 10.0, 10.0, 10.0, 100.0], 2.0).unwrap();
        assert_eq!(summary.count, 7);
        assert_eq!(summary.outlier_indices, vec![6]);
    }

    #[test]
    fn image_adjustments_clamp_and_reset() {
        let clamped = ImageAdjustments {
            brightness: 5.0,
            contrast: -1.0,
            saturation: 10.0,
            hue_deg: 240.0,
            blur_px: 100.0,
        }
        .clamped();
        assert_eq!(clamped.brightness, 1.0);
        assert_eq!(clamped.contrast, 0.0);
        assert_eq!(clamped.blur_px, 50.0);
        assert_eq!(ImageAdjustments::reset().contrast, 1.0);
    }

    #[test]
    fn sql_formatter_uppercases_and_breaks_clauses() {
        let out = format_sql("select id, name from users where active = 1 order by name");
        assert!(out.starts_with("SELECT"));
        assert!(out.contains("\nFROM users"));
        assert!(out.contains("\nWHERE active = 1"));
    }

    #[test]
    fn lunar_phase_detects_new_moon_reference() {
        let nm = lunar_phase(CivilDate::new(2000, 1, 6).unwrap());
        assert_eq!(nm.phase_en, "New Moon");
        assert!(nm.illumination_percent < 5.0);
    }
}
