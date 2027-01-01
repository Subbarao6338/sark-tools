//! `sark_tools_sys_core`: wasm32-safe core for Sark System Tools (`sark.tools.sys`).
//!
//! Includes reconciled deep-system features from `legacy/`:
//! - `AppManager` / `muntashirakon` / `inure` (app inspector, batch ops, debloat, manifest/dex viewer, tracker rules, logcat, usage, profiles)
//! - `proc` / `io` (`/proc` memory, CPU, open fd counts, local filesystem overlay)
//! - `devpulse` (hardware diagnostics: CPU, memory, battery, display, sensors, multitouch, connectivity, permissions)
//! - `essentials` / `gsl` / `toolkit` (system Quick Tiles, screen lock helper, dynamic capsule/island status)
//!
//! Zero network code by design. One-time ADB activation replaces Accessibility/Shizuku/root.

use sark_tools_common::{
    AppFamily, CoreError, Locale, PermissionTier, Platform, PlatformMatrix, PlatformSupport,
    ToolDescriptor,
};

/// Allow-listed typed operations exposed by `sark_sys_helper`.
/// No arbitrary shell strings are ever accepted.
#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash)]
pub enum HelperOp {
    ReadSystemInfo,
    ReadMemoryInfo,
    ReadProcDiagnostics,
    ListPermissionStates,
    AuditHelperConfig,
}

impl HelperOp {
    pub const ALL: &'static [HelperOp] = &[
        HelperOp::ReadSystemInfo,
        HelperOp::ReadMemoryInfo,
        HelperOp::ReadProcDiagnostics,
        HelperOp::ListPermissionStates,
        HelperOp::AuditHelperConfig,
    ];

    pub const fn name(self) -> &'static str {
        match self {
            HelperOp::ReadSystemInfo => "read_system_info",
            HelperOp::ReadMemoryInfo => "read_memory_info",
            HelperOp::ReadProcDiagnostics => "read_proc_diagnostics",
            HelperOp::ListPermissionStates => "list_permission_states",
            HelperOp::AuditHelperConfig => "audit_helper_config",
        }
    }

    pub const fn tier(self) -> PermissionTier {
        match self {
            HelperOp::ReadSystemInfo
            | HelperOp::ReadMemoryInfo
            | HelperOp::ReadProcDiagnostics
            | HelperOp::AuditHelperConfig => PermissionTier::Tier0Normal,
            HelperOp::ListPermissionStates => PermissionTier::Tier1OnDemand,
        }
    }

    pub fn parse_allowlisted(op: &str) -> Result<Self, CoreError> {
        match op.trim() {
            "read_system_info" => Ok(HelperOp::ReadSystemInfo),
            "read_memory_info" => Ok(HelperOp::ReadMemoryInfo),
            "read_proc_diagnostics" => Ok(HelperOp::ReadProcDiagnostics),
            "list_permission_states" => Ok(HelperOp::ListPermissionStates),
            "audit_helper_config" => Ok(HelperOp::AuditHelperConfig),
            other => Err(CoreError::PermissionDenied(format!(
                "operation not in allow-list: {other}"
            ))),
        }
    }
}

/// Snapshot returned by a platform `SystemProvider` (zero network).
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct SystemSnapshot {
    pub os_name: String,
    pub arch: String,
    pub kernel_or_version: String,
    pub memory_total_kb: Option<u64>,
    pub memory_available_kb: Option<u64>,
    pub uptime_seconds: Option<u64>,
    pub open_fd_count: Option<u64>,
}

/// Platform-specific system provider trait implemented in `sark_tools_sys_native` / `wasm_sys`.
pub trait SystemProvider {
    fn snapshot(&self) -> Result<SystemSnapshot, CoreError>;
}

const SYS_PLATFORMS: PlatformMatrix = PlatformMatrix {
    android: PlatformSupport::Supported,
    windows: PlatformSupport::Supported,
    linux: PlatformSupport::Supported,
    web: PlatformSupport::Limited("read-only browser APIs; CSP connect-src 'none'"),
};

const ANDROID_PRIMARY_WEB_NA: PlatformMatrix = PlatformMatrix {
    android: PlatformSupport::Supported,
    windows: PlatformSupport::Limited("desktop package/process equivalent"),
    linux: PlatformSupport::Limited("desktop package/process equivalent"),
    web: PlatformSupport::NotApplicable("browser cannot inspect OS packages"),
};

/// Canonical registry of Sark System Tools (`sark.tools.sys`).
pub const SYS_TOOL_REGISTRY: &[ToolDescriptor] = &[
    ToolDescriptor {
        id: "sys_permission_center",
        category: "SystemTools",
        family: AppFamily::Sys,
        title_en: "Permission Center",
        title_te: "అనుమతుల కేంద్రం",
        instructions_en: "Review each permission tier, grant via one-time ADB (no Accessibility/Shizuku/root), or revoke anytime.",
        instructions_te: "ప్రతి అనుమతి స్థాయిని సమీక్షించండి; ఒకసారి ADB ద్వారా అనుమతి ఇవ్వండి లేదా రద్దు చేయండి.",
        platforms: SYS_PLATFORMS,
        supports_quick_tile: true,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sys_device_diagnostics",
        category: "Device",
        family: AppFamily::Sys,
        title_en: "System & Proc Diagnostics",
        title_te: "సిస్టమ్ & ప్రాసెస్ డయాగ్నస్టిక్స్",
        instructions_en: "Inspect local OS version, architecture, uptime, open descriptors, and memory statistics offline.",
        instructions_te: "నెట్‌వర్క్ లేకుండా స్థానిక OS, మెమరీ, అప్‌టైమ్ వివరాలను చూడండి.",
        platforms: SYS_PLATFORMS,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sys_adb_guide",
        category: "SystemTools",
        family: AppFamily::Sys,
        title_en: "ADB Activation Guide",
        title_te: "ADB యాక్టివేషన్ గైడ్",
        instructions_en: "Follow the step-by-step one-time ADB grant/revoke commands and HyperOS background settings.",
        instructions_te: "ఒకసారి ADB అనుమతి/రద్దు ఆదేశాలు మరియు HyperOS బ్యాక్‌గ్రౌండ్ సెట్టింగ్‌లను అనుసరించండి.",
        platforms: PlatformMatrix {
            android: PlatformSupport::Supported,
            windows: PlatformSupport::Limited("reference guide for connected Android device"),
            linux: PlatformSupport::Limited("reference guide for connected Android device"),
            web: PlatformSupport::Limited("read-only reference guide"),
        },
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sys_app_manager",
        category: "SystemTools",
        family: AppFamily::Sys,
        title_en: "App Manager & Inspector",
        title_te: "యాప్ మేనేజర్ & ఇన్‌స్పెక్టర్",
        instructions_en: "Inspect installed packages, permissions, trackers, components, and batch actions (from AppManager/Inure).",
        instructions_te: "ఇన్‌స్టాల్ చేసిన యాప్‌లు, అనుమతులు మరియు ట్రాకర్లను పరిశీలించండి.",
        platforms: ANDROID_PRIMARY_WEB_NA,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sys_apk_manifest_dex",
        category: "SystemTools",
        family: AppFamily::Sys,
        title_en: "APK / Manifest / DEX Analyzer",
        title_te: "APK / మేనిఫెస్ట్ / DEX విశ్లేషకుడు",
        instructions_en: "Read APK metadata, manifest permissions, and tracker signatures locally (from AppManager/Inure).",
        instructions_te: "APK మెటాడేటా, మేనిఫెస్ట్ అనుమతులు మరియు ట్రాకర్ సిగ్నేచర్లను చూడండి.",
        platforms: ANDROID_PRIMARY_WEB_NA,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sys_hardware_tests",
        category: "Device",
        family: AppFamily::Sys,
        title_en: "Hardware Diagnostics Suite",
        title_te: "హార్డ్‌వేర్ డయాగ్నస్టిక్స్",
        instructions_en: "Run offline CPU, battery, display, sensor, multitouch, and camera checks (from DevPulse).",
        instructions_te: "CPU, బ్యాటరీ, డిస్‌ప్లే, సెన్సార్ మరియు మల్టీటచ్ పరీక్షలను ఆఫ్‌లైన్‌లో నిర్వహించండి.",
        platforms: ANDROID_PRIMARY_WEB_NA,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sys_logcat_viewer",
        category: "SystemTools",
        family: AppFamily::Sys,
        title_en: "Logcat & Process Viewer",
        title_te: "లాగ్‌క్యాట్ & ప్రాసెస్ వ్యూయర్",
        instructions_en: "View local system logs and running process memory/fd summaries (requires one-time ADB grant on Android).",
        instructions_te: "స్థానిక సిస్టమ్ లాగ్‌లు మరియు రన్నింగ్ ప్రాసెస్ వివరాలను చూడండి.",
        platforms: ANDROID_PRIMARY_WEB_NA,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sys_debloat_profiles",
        category: "SystemTools",
        family: AppFamily::Sys,
        title_en: "Debloat & Rules Profiles",
        title_te: "డీబ్లోట్ & రూల్స్ ప్రొఫైళ్లు",
        instructions_en: "Apply reversible component/app profiles with local backups (from AppManager; no root).",
        instructions_te: "స్థానిక బ్యాకప్‌లతో తిరిగి మార్చగల యాప్ ప్రొఫైళ్లను వర్తింపజేయండి.",
        platforms: ANDROID_PRIMARY_WEB_NA,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sys_usage_screentime",
        category: "Device",
        family: AppFamily::Sys,
        title_en: "Usage & Screen Time Analytics",
        title_te: "వినియోగ & స్క్రీన్ టైమ్ విశ్లేషణ",
        instructions_en: "Inspect local app usage statistics and data usage (from DevPulse/AppManager; Usage Access required).",
        instructions_te: "స్థానిక యాప్ వినియోగం మరియు డేటా వినియోగ గణాంకాలను చూడండి.",
        platforms: ANDROID_PRIMARY_WEB_NA,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sys_system_tiles",
        category: "SystemTools",
        family: AppFamily::Sys,
        title_en: "System Quick Tiles & Lock Helper",
        title_te: "సిస్టమ్ క్విక్ టైల్స్ & లాక్ సహాయకుడు",
        instructions_en: "System toggles for DNS, USB Debugging, NFC, Media Output, Sound Mode, and Lock (from Toolkit/GSL/Essentials).",
        instructions_te: "DNS, USB డీబగ్గింగ్, NFC, సౌండ్ మోడ్ మరియు లాక్ క్విక్ టైల్స్.",
        platforms: ANDROID_PRIMARY_WEB_NA,
        supports_quick_tile: true,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sys_capsule_status",
        category: "SystemTools",
        family: AppFamily::Sys,
        title_en: "Status Capsule & Monitors",
        title_te: "స్టేటస్ క్యాప్సూల్ & మానిటర్లు",
        instructions_en: "Optional visible persistent notification/indicator for alarms, calls, and monitors (from Essentials/DevPulse).",
        instructions_te: "అలారాలు మరియు మానిటర్ల కోసం కనిపించే నోటిఫికేషన్ ఇండికేటర్.",
        platforms: ANDROID_PRIMARY_WEB_NA,
        supports_quick_tile: true,
        supports_home_shortcut: false,
    },
    ToolDescriptor {
        id: "sys_file_overlay",
        category: "FilesTools",
        family: AppFamily::Sys,
        title_en: "Local FS & Proc Inspector",
        title_te: "లోకల్ FS & ప్రాక్ ఇన్‌స్పెక్టర్",
        instructions_en: "Read-only inspection of local directory trees and `/proc` descriptors (from legacy/io & legacy/proc).",
        instructions_te: "స్థానిక ఫోల్డర్ నిర్మాణం మరియు `/proc` వివరాలను సురక్షితంగా పరిశీలించండి.",
        platforms: ANDROID_PRIMARY_WEB_NA,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
];

pub fn find_sys_tool(id: &str) -> Option<&'static ToolDescriptor> {
    SYS_TOOL_REGISTRY.iter().find(|t| t.id == id)
}

pub fn sys_tools_for_platform(platform: Platform) -> Vec<&'static ToolDescriptor> {
    SYS_TOOL_REGISTRY
        .iter()
        .filter(|t| t.platforms.for_platform(platform).is_available())
        .collect()
}

pub fn all_sys_categories() -> Vec<&'static str> {
    let mut seen = std::collections::HashSet::new();
    let mut cats = Vec::new();
    for tool in SYS_TOOL_REGISTRY {
        if seen.insert(tool.category) {
            cats.push(tool.category);
        }
    }
    cats
}

pub fn sys_tools_by_category(category: &str) -> Vec<&'static ToolDescriptor> {
    SYS_TOOL_REGISTRY
        .iter()
        .filter(|t| t.category.eq_ignore_ascii_case(category.trim()))
        .collect()
}

pub fn search_sys_tools(query: &str, locale: Locale) -> Vec<&'static ToolDescriptor> {
    let q = query.trim().to_lowercase();
    if q.is_empty() {
        return SYS_TOOL_REGISTRY.iter().collect();
    }
    SYS_TOOL_REGISTRY
        .iter()
        .filter(|t| {
            t.id.to_lowercase().contains(&q)
                || t.category.to_lowercase().contains(&q)
                || t.title(locale).to_lowercase().contains(&q)
                || t.instructions(locale).to_lowercase().contains(&q)
        })
        .collect()
}

/// One-time ADB activation instructions in English or Telugu (no root, no Accessibility, no Shizuku).
pub const fn adb_activation_guide(locale: Locale) -> &'static str {
    match locale {
        Locale::En => "1. Enable Developer Options and USB Debugging on your Android device.\n\
2. Connect via USB and run: adb shell pm grant sark.tools.sys android.permission.DUMP\n\
3. Optional revoke command: adb shell pm revoke sark.tools.sys android.permission.DUMP\n\
4. HyperOS: Enable Autostart, set Battery Saver to 'No restrictions', and allow background pop-up windows.",
        Locale::Te => "1. మీ ఆండ్రాయిడ్ పరికరంలో డెవలపర్ ఆప్షన్లు మరియు USB డీబగ్గింగ్ ఆన్ చేయండి.\n\
2. USB ద్వారా కనెక్ట్ చేసి రన్ చేయండి: adb shell pm grant sark.tools.sys android.permission.DUMP\n\
3. రద్దు చేయడానికి: adb shell pm revoke sark.tools.sys android.permission.DUMP\n\
4. HyperOS: ఆటోస్టార్ట్ ఆన్ చేసి, బ్యాటరీ సేవర్‌ను 'No restrictions' కు సెట్ చేయండి.",
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn allowlist_blocks_arbitrary_commands() {
        assert_eq!(
            HelperOp::parse_allowlisted("read_proc_diagnostics").unwrap(),
            HelperOp::ReadProcDiagnostics
        );
        assert!(HelperOp::parse_allowlisted("rm -rf /").is_err());
        assert!(HelperOp::parse_allowlisted("sh -c id").is_err());
    }

    #[test]
    fn sys_registry_uses_exact_identifier_and_unique_ids() {
        let mut ids = std::collections::HashSet::new();
        for tool in SYS_TOOL_REGISTRY {
            assert!(ids.insert(tool.id), "duplicate sys tool id: {}", tool.id);
            assert_eq!(tool.family, AppFamily::Sys);
            assert_eq!(tool.family.identifier(), "sark.tools.sys");
            assert!(!tool.title_en.is_empty());
            assert!(!tool.title_te.is_empty());
        }
        assert!(adb_activation_guide(Locale::En).contains("sark.tools.sys"));
        assert!(adb_activation_guide(Locale::Te).contains("sark.tools.sys"));
    }

    #[test]
    fn sys_registry_helpers_find_filter_and_search() {
        assert!(find_sys_tool("sys_permission_center").is_some());
        assert!(find_sys_tool("nonexistent").is_none());
        let cats = all_sys_categories();
        assert!(cats.contains(&"SystemTools"));
        assert!(!sys_tools_by_category("Device").is_empty());
        assert!(search_sys_tools("logcat", Locale::En)
            .iter()
            .any(|t| t.id == "sys_logcat_viewer"));
        assert_eq!(
            search_sys_tools("", Locale::En).len(),
            SYS_TOOL_REGISTRY.len()
        );
    }
}
