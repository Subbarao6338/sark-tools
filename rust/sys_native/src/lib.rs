//! Native Windows/Linux `SystemProvider` implementation (zero network code).

use sark_tools_common::CoreError;
use sark_tools_sys_core::{SystemProvider, SystemSnapshot};

/// Default local system provider reading OS metadata without network access.
#[derive(Debug, Default, Clone, Copy)]
pub struct NativeSystemProvider;

impl SystemProvider for NativeSystemProvider {
    fn snapshot(&self) -> Result<SystemSnapshot, CoreError> {
        let os_name = std::env::consts::OS.to_string();
        let arch = std::env::consts::ARCH.to_string();
        let (kernel_or_version, memory_total_kb, memory_available_kb) = read_os_details();
        Ok(SystemSnapshot {
            os_name,
            arch,
            kernel_or_version,
            memory_total_kb,
            memory_available_kb,
        })
    }
}

#[cfg(target_os = "linux")]
fn read_os_details() -> (String, Option<u64>, Option<u64>) {
    let kernel = std::fs::read_to_string("/proc/sys/kernel/osrelease")
        .map(|s| s.trim().to_string())
        .unwrap_or_else(|_| "unknown".to_string());
    let meminfo = std::fs::read_to_string("/proc/meminfo").unwrap_or_default();
    let total = parse_meminfo_kb(&meminfo, "MemTotal:");
    let avail = parse_meminfo_kb(&meminfo, "MemAvailable:");
    (kernel, total, avail)
}

#[cfg(not(target_os = "linux"))]
fn read_os_details() -> (String, Option<u64>, Option<u64>) {
    (std::env::consts::FAMILY.to_string(), None, None)
}

#[cfg(target_os = "linux")]
fn parse_meminfo_kb(content: &str, key: &str) -> Option<u64> {
    for line in content.lines() {
        if let Some(rest) = line.strip_prefix(key) {
            return rest.split_whitespace().next()?.parse::<u64>().ok();
        }
    }
    None
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn native_provider_returns_valid_snapshot() {
        let snap = NativeSystemProvider.snapshot().unwrap();
        assert!(!snap.os_name.is_empty());
        assert!(!snap.arch.is_empty());
    }
}
