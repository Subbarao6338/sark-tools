//! Thin web `wasm-bindgen` adapter for Sark System Tools (`sark.tools.sys`).
//! Zero business logic and zero network code (paired with CSP `connect-src 'none'`).

pub use sark_tools_common::{Locale, PermissionTier, Platform};
pub use sark_tools_sys_core::{
    adb_activation_guide, sys_tools_for_platform, HelperOp, SYS_TOOL_REGISTRY,
};

pub fn sys_adapter_tool_count_web() -> usize {
    sys_tools_for_platform(Platform::Web).len()
}
