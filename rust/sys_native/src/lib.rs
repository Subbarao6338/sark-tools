//! Native Windows/Linux `SystemProvider` implementation (zero network code).
//! Includes Linux `/proc` readers ported from `legacy/proc/`.

use sark_tools_common::CoreError;
use sark_tools_sys_core::{SystemProvider, SystemSnapshot};

/// Default local system provider reading OS metadata without network access.
#[derive(Debug, Default, Clone, Copy)]
pub struct NativeSystemProvider;

impl SystemProvider for NativeSystemProvider {
    fn snapshot(&self) -> Result<SystemSnapshot, CoreError> {
        let os_name = std::env::consts::OS.to_string();
        let arch = std::env::consts::ARCH.to_string();
        let (kernel_or_version, memory_total_kb, memory_available_kb, uptime_seconds, open_fd_count) =
            read_os_details();
        Ok(SystemSnapshot {
            os_name,
            arch,
            kernel_or_version,
            memory_total_kb,
            memory_available_kb,
            uptime_seconds,
            open_fd_count,
        })
    }
}

#[cfg(target_os = "linux")]
fn read_os_details() -> (String, Option<u64>, Option<u64>, Option<u64>, Option<u64>) {
    let kernel = std::fs::read_to_string("/proc/sys/kernel/osrelease")
        .map(|s| s.trim().to_string())
        .unwrap_or_else(|_| "unknown".to_string());
    let meminfo = std::fs::read_to_string("/proc/meminfo").unwrap_or_default();
    let total = parse_meminfo_kb(&meminfo, "MemTotal:");
    let avail = parse_meminfo_kb(&meminfo, "MemAvailable:");
    let uptime = std::fs::read_to_string("/proc/uptime")
        .ok()
        .and_then(|s| s.split_whitespace().next()?.parse::<f64>().ok())
        .map(|v| v as u64);
    let open_fds = std::fs::read_dir("/proc/self/fd")
        .ok()
        .map(|entries| entries.count() as u64);
    (kernel, total, avail, uptime, open_fds)
}

#[cfg(not(target_os = "linux"))]
fn read_os_details() -> (String, Option<u64>, Option<u64>, Option<u64>, Option<u64>) {
    (std::env::consts::FAMILY.to_string(), None, None, None, None)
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
        #[cfg(target_os = "linux")]
        {
            assert!(snap.memory_total_kb.unwrap_or(0) > 0);
            assert!(snap.open_fd_count.unwrap_or(0) > 0);
        }
    }
}
