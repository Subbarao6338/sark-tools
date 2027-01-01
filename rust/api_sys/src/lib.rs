//! Thin desktop `flutter_rust_bridge` v2 adapter for Sark System Tools (`sark.tools.sys`).
//! Zero business logic and zero network code.

pub use sark_tools_common::{Locale, PermissionTier, Platform};
pub use sark_tools_sys_core::{
    adb_activation_guide, sys_tools_for_platform, HelperOp, SystemProvider, SystemSnapshot,
    SYS_TOOL_REGISTRY,
};
pub use sark_tools_sys_native::NativeSystemProvider;

pub fn sys_adapter_tool_count_desktop() -> usize {
    sys_tools_for_platform(Platform::Linux).len()
}
