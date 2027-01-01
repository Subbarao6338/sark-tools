//! Canonical Phase A tool registry (single source of truth for features and platform matrix).

use sark_tools_common::{AppFamily, Platform, PlatformMatrix, PlatformSupport, ToolDescriptor};

const ALL: PlatformMatrix = PlatformMatrix::ALL_SUPPORTED;

const ANDROID_HARDWARE_WEB_NA: PlatformMatrix = PlatformMatrix {
    android: PlatformSupport::Supported,
    windows: PlatformSupport::Limited("hardware sensor optional"),
    linux: PlatformSupport::Limited("hardware sensor optional"),
    web: PlatformSupport::NotApplicable("browser lacks raw hardware access"),
};

const NATIVE_ONLY: PlatformMatrix = PlatformMatrix {
    android: PlatformSupport::Supported,
    windows: PlatformSupport::Supported,
    linux: PlatformSupport::Supported,
    web: PlatformSupport::NotApplicable("requires native OS APIs"),
};

/// Canonical Phase A registry entries for Sark Tools.
pub const TOOL_REGISTRY: &[ToolDescriptor] = &[
    ToolDescriptor {
        id: "unit_converter",
        category: "UnitConverters",
        family: AppFamily::Tools,
        title_en: "Unit Converter",
        title_te: "యూనిట్ కన్వర్టర్",
        instructions_en: "Select a category, enter a numeric value, and pick source and target units.",
        instructions_te: "వర్గాన్ని ఎంచుకుని, విలువను నమోదు చేసి, మూల మరియు లక్ష్య యూనిట్లను ఎంచుకోండి.",
        platforms: ALL,
        supports_quick_tile: true,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "temperature_converter",
        category: "UnitConverters",
        family: AppFamily::Tools,
        title_en: "Temperature Converter",
        title_te: "ఉష్ణోగ్రత కన్వర్టర్",
        instructions_en: "Convert accurately between Celsius, Fahrenheit, and Kelvin.",
        instructions_te: "సెల్సియస్, ఫారెన్‌హీట్ మరియు కెల్విన్ మధ్య ఖచ్చితంగా మార్చండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "storage_converter",
        category: "UnitConverters",
        family: AppFamily::Tools,
        title_en: "Data Storage Converter",
        title_te: "డేటా స్టోరేజ్ కన్వర్టర్",
        instructions_en: "Convert between SI decimal units (KB/MB/GB/TB) and IEC binary units (KiB/MiB/GiB/TiB).",
        instructions_te: "SI దశాంశ (KB/MB/GB/TB) మరియు IEC బైనరీ (KiB/MiB/GiB/TiB) యూనిట్ల మధ్య మార్చండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "emi_calculator",
        category: "Calculators",
        family: AppFamily::Tools,
        title_en: "EMI / Loan Calculator",
        title_te: "EMI / రుణ క్యాలిక్యులేటర్",
        instructions_en: "Enter loan principal, annual interest rate, and tenure in months.",
        instructions_te: "రుణ మొత్తం, వార్షిక వడ్డీ రేటు మరియు నెలల వ్యవధిని నమోదు చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "compound_interest",
        category: "Calculators",
        family: AppFamily::Tools,
        title_en: "Compound Interest",
        title_te: "చక్రవడ్డీ క్యాలిక్యులేటర్",
        instructions_en: "Enter principal, annual rate, years, and compounding frequency per year.",
        instructions_te: "మూలధనం, వార్షిక రేటు, సంవత్సరాలు మరియు వడ్డీ కలిపే సంఖ్యను నమోదు చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "bmi_calculator",
        category: "HealthFitness",
        family: AppFamily::Tools,
        title_en: "BMI Calculator",
        title_te: "BMI క్యాలిక్యులేటర్",
        instructions_en: "Enter weight in kilograms and height in centimeters to calculate BMI.",
        instructions_te: "BMI లెక్కించడానికి బరువు (కిలోలు) మరియు ఎత్తు (సెం.మీ.) నమోదు చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "equation_solver",
        category: "Calculators",
        family: AppFamily::Tools,
        title_en: "Quadratic Equation Solver",
        title_te: "వర్గ సమీకరణ పరిష్కర్త",
        instructions_en: "Enter coefficients a, b, and c for ax² + bx + c = 0 to compute real roots.",
        instructions_te: "ax² + bx + c = 0 యొక్క వాస్తవ మూలాలను కనుగొనడానికి a, b, c గుణకాలను నమోదు చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "text_stats",
        category: "EverydayTools",
        family: AppFamily::Tools,
        title_en: "Text Statistics & Counter",
        title_te: "టెక్స్ట్ గణాంకాలు",
        instructions_en: "Paste text to inspect character, word, and line counts offline.",
        instructions_te: "అక్షరాలు, పదాలు మరియు లైన్ల సంఖ్యను చూడటానికి టెక్స్ట్ పేస్ట్ చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sort_dedupe_lines",
        category: "EverydayTools",
        family: AppFamily::Tools,
        title_en: "Sort & Dedupe Lines",
        title_te: "లైన్లను క్రమబద్ధీకరించండి & డూప్లికేట్లు తొలగించండి",
        instructions_en: "Paste multi-line text, then sort alphabetically and optionally remove duplicates.",
        instructions_te: "బహుళ-లైన్ టెక్స్ట్ పేస్ట్ చేసి, క్రమబద్ధీకరించి, డూప్లికేట్లను తొలగించండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "roman_numerals",
        category: "Converters",
        family: AppFamily::Tools,
        title_en: "Roman Numerals",
        title_te: "రోమన్ సంఖ్యలు",
        instructions_en: "Convert integers (1–3999) to canonical Roman numerals and back.",
        instructions_te: "1–3999 సంఖ్యలను రోమన్ సంఖ్యలుగా మరియు తిరిగి మార్చండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "base64",
        category: "DevTools",
        family: AppFamily::Tools,
        title_en: "Base64 Encode / Decode",
        title_te: "Base64 ఎన్‌కోడ్ / డీకోడ్",
        instructions_en: "Encode UTF-8 text to Base64 or decode valid Base64 strings offline.",
        instructions_te: "టెక్స్ట్‌ను Base64 కు ఎన్‌కోడ్ చేయండి లేదా డీకోడ్ చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "url_encoder",
        category: "DevTools",
        family: AppFamily::Tools,
        title_en: "URL Encoder",
        title_te: "URL ఎన్‌కోడర్",
        instructions_en: "Percent-encode reserved URL characters safely according to RFC 3986.",
        instructions_te: "RFC 3986 ప్రకారం URL అక్షరాలను సురక్షితంగా ఎన్‌కోడ్ చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "number_base",
        category: "ProgrammingTools",
        family: AppFamily::Tools,
        title_en: "Number Base Converter",
        title_te: "సంఖ్య బేస్ కన్వర్టర్",
        instructions_en: "Convert integers between any radix from base 2 through base 36.",
        instructions_te: "బేస్ 2 నుండి బేస్ 36 వరకు సంఖ్యలను మార్చండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sha256_hash",
        category: "SecurityPrivacy",
        family: AppFamily::Tools,
        title_en: "SHA-256 Hash / Checksum",
        title_te: "SHA-256 హాష్ / చెక్‌సమ్",
        instructions_en: "Compute offline FIPS 180-4 SHA-256 digests for text or files.",
        instructions_te: "టెక్స్ట్ లేదా ఫైళ్ల కోసం ఆఫ్‌లైన్ SHA-256 హాష్‌ను లెక్కించండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "date_calculator",
        category: "DateTime",
        family: AppFamily::Tools,
        title_en: "Date Calculator",
        title_te: "తేదీ క్యాలిక్యులేటర్",
        instructions_en: "Calculate exact day differences or add/subtract days across leap years.",
        instructions_te: "తేదీల మధ్య ఖచ్చితమైన రోజులను లెక్కించండి లేదా రోజులను కలపండి/తీసివేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "flashlight",
        category: "EverydayTools",
        family: AppFamily::Tools,
        title_en: "Flashlight",
        title_te: "ఫ్లాష్‌లైట్",
        instructions_en: "Toggle camera torch on Android; screen illumination fallback on desktop.",
        instructions_te: "ఆండ్రాయిడ్‌లో టార్చ్‌ను ఆన్/ఆఫ్ చేయండి.",
        platforms: ANDROID_HARDWARE_WEB_NA,
        supports_quick_tile: true,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "compass",
        category: "Sensors",
        family: AppFamily::Tools,
        title_en: "Compass",
        title_te: "దిక్సూచి",
        instructions_en: "Hold device flat and calibrate in a figure-8 motion if reading drifts.",
        instructions_te: "పరికరాన్ని సమతలంగా పట్టుకుని ఖచ్చితమైన దిశను చూడండి.",
        platforms: ANDROID_HARDWARE_WEB_NA,
        supports_quick_tile: true,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "storage_analyzer",
        category: "FilesTools",
        family: AppFamily::Tools,
        title_en: "Storage Analyzer",
        title_te: "స్టోరేజ్ విశ్లేషకుడు",
        instructions_en: "Select a folder via the system picker to inspect file sizes and types.",
        instructions_te: "ఫైల్ పరిమాణాలను చూడటానికి సిస్టమ్ పికర్ ద్వారా ఫోల్డర్ ఎంచుకోండి.",
        platforms: NATIVE_ONLY,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
];

pub fn find_tool(id: &str) -> Option<&'static ToolDescriptor> {
    TOOL_REGISTRY.iter().find(|t| t.id == id)
}

pub fn tools_for_platform(platform: Platform) -> Vec<&'static ToolDescriptor> {
    TOOL_REGISTRY
        .iter()
        .filter(|t| t.platforms.for_platform(platform).is_available())
        .collect()
}

pub fn all_categories() -> Vec<&'static str> {
    let mut cats = Vec::new();
    for tool in TOOL_REGISTRY {
        if !cats.contains(&tool.category) {
            cats.push(tool.category);
        }
    }
    cats
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn registry_has_unique_ids_and_bilingual_labels() {
        let mut ids = std::collections::HashSet::new();
        for tool in TOOL_REGISTRY {
            assert!(ids.insert(tool.id), "duplicate tool id: {}", tool.id);
            assert!(!tool.title_en.is_empty());
            assert!(!tool.title_te.is_empty());
            assert!(!tool.instructions_en.is_empty());
            assert!(!tool.instructions_te.is_empty());
            assert_eq!(tool.family, AppFamily::Tools);
        }
    }

    #[test]
    fn web_excludes_native_only_and_hardware_tools() {
        let web_tools = tools_for_platform(Platform::Web);
        assert!(web_tools.iter().any(|t| t.id == "unit_converter"));
        assert!(!web_tools.iter().any(|t| t.id == "storage_analyzer"));
        assert!(!web_tools.iter().any(|t| t.id == "flashlight"));
    }
}
