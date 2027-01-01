//! Native-only implementations for disk scanning and file checksums behind core helpers.

use std::fs;
use std::path::Path;

use sark_tools_common::CoreError;
use sark_tools_core::features::dev_tools::sha256_hex;

/// Compute the SHA-256 hex digest of a local file.
pub fn file_sha256(path: &Path) -> Result<String, CoreError> {
    let bytes = fs::read(path)
        .map_err(|err| CoreError::InvalidInput(format!("failed to read {}: {err}", path.display())))?;
    Ok(sha256_hex(&bytes))
}

/// Summary of immediate children in a directory (size in bytes and counts).
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct DirectorySummary {
    pub file_count: u64,
    pub dir_count: u64,
    pub total_bytes: u64,
}

/// Summarize immediate entries inside a directory without following symlinks.
pub fn summarize_directory(path: &Path) -> Result<DirectorySummary, CoreError> {
    let entries = fs::read_dir(path)
        .map_err(|err| CoreError::InvalidInput(format!("failed to list {}: {err}", path.display())))?;
    let mut summary = DirectorySummary {
        file_count: 0,
        dir_count: 0,
        total_bytes: 0,
    };
    for entry in entries.flatten() {
        if let Ok(meta) = entry.metadata() {
            if meta.is_file() {
                summary.file_count += 1;
                summary.total_bytes += meta.len();
            } else if meta.is_dir() {
                summary.dir_count += 1;
            }
        }
    }
    Ok(summary)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn summarize_directory_reads_current_dir() {
        let s = summarize_directory(Path::new(".")).unwrap();
        assert!(s.file_count > 0 || s.dir_count > 0);
    }
}
