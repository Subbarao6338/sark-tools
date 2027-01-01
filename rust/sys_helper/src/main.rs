//! `sark_sys_helper`: Allow-listed typed privileged helper binary for Sark System Tools.
//!
//! Security properties:
//! - Accepts only typed, allow-listed operation names (`HelperOp`).
//! - Never spawns a shell or executes arbitrary command strings.
//! - Contains zero network code.

use sark_tools_common::json_escape;
use sark_tools_sys_core::{HelperOp, SystemProvider};
use sark_tools_sys_native::NativeSystemProvider;

fn main() {
    let args: Vec<String> = std::env::args().collect();
    let op_arg = args.get(1).map(String::as_str).unwrap_or("--list-ops");

    match op_arg {
        "--list-ops" => {
            let names: Vec<String> = HelperOp::ALL
                .iter()
                .map(|op| format!("\"{}\"", op.name()))
                .collect();
            println!("{{\"allowlist\":[{}]}}", names.join(","));
        }
        "--run" => {
            let Some(requested) = args.get(2) else {
                eprintln!("{{\"error\":\"missing operation name\"}}");
                std::process::exit(2);
            };
            match HelperOp::parse_allowlisted(requested) {
                Ok(HelperOp::ReadSystemInfo)
                | Ok(HelperOp::ReadMemoryInfo)
                | Ok(HelperOp::ReadProcDiagnostics) => {
                    match NativeSystemProvider.snapshot() {
                        Ok(snap) => {
                            let fmt_opt = |v: Option<u64>| {
                                v.map_or_else(|| "null".to_string(), |n| n.to_string())
                            };
                            println!(
                                "{{\"op\":\"{}\",\"os\":\"{}\",\"arch\":\"{}\",\"kernel\":\"{}\",\"mem_total_kb\":{},\"mem_available_kb\":{},\"uptime_seconds\":{},\"open_fd_count\":{}}}",
                                requested,
                                json_escape(&snap.os_name),
                                json_escape(&snap.arch),
                                json_escape(&snap.kernel_or_version),
                                fmt_opt(snap.memory_total_kb),
                                fmt_opt(snap.memory_available_kb),
                                fmt_opt(snap.uptime_seconds),
                                fmt_opt(snap.open_fd_count)
                            );
                        }
                        Err(err) => {
                            eprintln!("{{\"error\":\"{}\"}}", json_escape(&err.to_string()));
                            std::process::exit(1);
                        }
                    }
                }
                Ok(HelperOp::AuditHelperConfig) => {
                    println!(
                        "{{\"op\":\"audit_helper_config\",\"shell_exec\":false,\"network\":false,\"allowlist_count\":{}}}",
                        HelperOp::ALL.len()
                    );
                }
                Ok(HelperOp::ListPermissionStates) => {
                    println!("{{\"op\":\"list_permission_states\",\"tier\":1,\"status\":\"ready\"}}");
                }
                Err(err) => {
                    eprintln!("{{\"error\":\"{}\"}}", json_escape(&err.to_string()));
                    std::process::exit(3);
                }
            }
        }
        other => {
            eprintln!("{{\"error\":\"unknown flag: {}\"}}", json_escape(other));
            std::process::exit(2);
        }
    }
}
