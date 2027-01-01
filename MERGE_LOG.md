# Merge Log (`MERGE_LOG.md`)

All **17 excluded source folders** previously inside `app/src/main/java/com/` remain archived intact under `legacy/` via `git mv`. Their features, algorithms, and tools have been reconciled into **Sark Tools (`app.sark.tools`)** and **Sark System Tools (`sark.tools.sys`)**.

| Group | Source Folders in `legacy/` | Files | Reconciled Target | Decision & Rationale |
|---|---|---|---|---|
| Algorithms & Formats | `legacy/algo` (1), `legacy/csv` (1), `legacy/svg` (4) | 6 | `rust/core/src/features/algo.rs` | Ported Aho-Corasick multi-pattern search, RFC 4180 CSV writer, and SVG root/dimension parser as pure wasm32-safe Rust with unit tests. |
| Epic Tools & DailyTools | `legacy/epic-tools` (233), `legacy/DailyTools-main` (22) | 255 | `rust/core/src/features/algo.rs` + `TOOL_REGISTRY` | Ported IPv4 subnet/CIDR, HMAC-SHA256, JWT decoder, password entropy audit, cron validator, and Markdown table generator; grouped remaining web/doc/notion helpers into `daily_tools_hub`. |
| Omni Toolbox clones | `legacy/omni-toolbox` (285), `legacy/omnitoolbox` (293), `legacy/toolbox-omni` (289) | 867 | `TOOL_REGISTRY` + `algo.rs` | Deduplicated three overlapping forks into one canonical entry per tool (added `discount_calculator`, `fuel_cost_calculator`, `bmr_calculator`, `white_noise_binaural`, `metronome`, `moon_phase_panchangam`). |
| App Manager & Inure | `legacy/AppManager` (720), `legacy/muntashirakon` (1041), `legacy/inure` (1122) | 2,883 | `sark.tools.sys` (`SYS_TOOL_REGISTRY`) | Consolidated into `sys_app_manager`, `sys_apk_manifest_dex`, `sys_logcat_viewer`, and `sys_debloat_profiles` (zero network, no root). |
| DevPulse | `legacy/devpulse` (78) | 78 | `sark.tools.sys` (`SYS_TOOL_REGISTRY`) | Consolidated hardware diagnostics into `sys_hardware_tests`, `sys_device_diagnostics`, and `sys_usage_screentime`. |
| Essentials, GSL & Toolkit | `legacy/essentials` (797), `legacy/gsl` (67), `legacy/toolkit` (181) | 1,045 | `quick_tiles_suite`, `translation_overlay`, `sys_system_tiles`, `sys_capsule_status`, `sys_adb_guide` | Utility tiles go to Sark Tools; privileged/system toggles & indicators go to Sark System Tools; Shizuku/Accessibility replaced by one-time ADB activation. |
| Local I/O & `/proc` | `legacy/io` (11), `legacy/proc` (8) | 19 | `rust/sys_native` + `sys_file_overlay` | Ported Linux `/proc/meminfo`, `/proc/uptime`, `/proc/sys/kernel/osrelease`, and `/proc/self/fd` count readers into `NativeSystemProvider` and exposed via `sark_sys_helper --run read_proc_diagnostics`. |
