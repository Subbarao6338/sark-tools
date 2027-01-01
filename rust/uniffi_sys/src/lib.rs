//! Thin Android UniFFI adapter for Sark System Tools (`sark.tools.sys`).
//! Zero business logic and zero network code.

pub use sark_tools_common::{Locale, PermissionTier, Platform};
pub use sark_tools_sys_core::{
    adb_activation_guide, sys_tools_for_platform, HelperOp, SystemProvider, SystemSnapshot,
    SYS_TOOL_REGISTRY,
};

pub fn sys_adapter_tool_count_android() -> usize {
    sys_tools_for_platform(Platform::Android).len()
}
