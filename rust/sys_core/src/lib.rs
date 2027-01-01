//! `sark_tools_sys_core`: wasm32-safe core for Sark System Tools (`sark.tools.sys`).
//!
//! Zero network code by design. Includes:
//! - Canonical System Tools registry
//! - Permission tiers (Tier 0 / Tier 1 / Tier 2)
//! - Allow-listed helper operations (no arbitrary shell execution)
//! - Bilingual (English & Telugu) one-time ADB activation and HyperOS setup guides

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
    ListPermissionStates,
    AuditHelperConfig,
}

impl HelperOp {
    pub const ALL: &'static [HelperOp] = &[
        HelperOp::ReadSystemInfo,
        HelperOp::ReadMemoryInfo,
        HelperOp::ListPermissionStates,
        HelperOp::AuditHelperConfig,
    ];

    pub const fn name(self) -> &'static str {
        match self {
            HelperOp::ReadSystemInfo => "read_system_info",
            HelperOp::ReadMemoryInfo => "read_memory_info",
            HelperOp::ListPermissionStates => "list_permission_states",
            HelperOp::AuditHelperConfig => "audit_helper_config",
        }
    }

    pub const fn tier(self) -> PermissionTier {
        match self {
            HelperOp::ReadSystemInfo | HelperOp::ReadMemoryInfo | HelperOp::AuditHelperConfig => {
                PermissionTier::Tier0Normal
            }
            HelperOp::ListPermissionStates => PermissionTier::Tier1OnDemand,
        }
    }

    pub fn parse_allowlisted(op: &str) -> Result<Self, CoreError> {
        match op.trim() {
            "read_system_info" => Ok(HelperOp::ReadSystemInfo),
            "read_memory_info" => Ok(HelperOp::ReadMemoryInfo),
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
        title_en: "System Diagnostics",
        title_te: "సిస్టమ్ డయాగ్నస్టిక్స్",
        instructions_en: "Inspect local OS version, architecture, and memory statistics offline with zero network access.",
        instructions_te: "నెట్‌వర్క్ లేకుండా స్థానిక OS వెర్షన్, ఆర్కిటెక్చర్ మరియు మెమరీ వివరాలను చూడండి.",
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
];

pub fn sys_tools_for_platform(platform: Platform) -> Vec<&'static ToolDescriptor> {
    SYS_TOOL_REGISTRY
        .iter()
        .filter(|t| t.platforms.for_platform(platform).is_available())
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
            HelperOp::parse_allowlisted("read_system_info").unwrap(),
            HelperOp::ReadSystemInfo
        );
        assert!(HelperOp::parse_allowlisted("rm -rf /").is_err());
        assert!(HelperOp::parse_allowlisted("sh -c id").is_err());
    }

    #[test]
    fn sys_registry_uses_exact_identifier_and_bilingual_guides() {
        for tool in SYS_TOOL_REGISTRY {
            assert_eq!(tool.family, AppFamily::Sys);
            assert_eq!(tool.family.identifier(), "sark.tools.sys");
            assert!(!tool.title_en.is_empty());
            assert!(!tool.title_te.is_empty());
        }
        assert!(adb_activation_guide(Locale::En).contains("sark.tools.sys"));
        assert!(adb_activation_guide(Locale::Te).contains("sark.tools.sys"));
    }
}
