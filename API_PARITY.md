# API Parity Matrix (`API_PARITY.md`)

| Core Function (`sark_tools_core` / `sark_tools_sys_core`) | Android (`uniffi` / `uniffi_sys`) | Desktop (`api` / `api_sys`) | Web (`wasm` / `wasm_sys`) |
|---|---|---|---|
| `TOOL_REGISTRY`, `find_tool`, `tools_for_platform`, `all_categories` | re-exported | re-exported | re-exported |
| `convert_unit`, `convert_temperature`, `UnitCategory` | re-exported | re-exported | re-exported |
| `calculate_emi`, `calculate_compound_interest`, `calculate_bmi`, `solve_quadratic` | re-exported | re-exported | re-exported |
| `calculate_bmr`, `calculate_discount`, `calculate_fuel_cost` | re-exported | re-exported | re-exported |
| `text_stats`, `sort_and_dedupe_lines`, `to_roman`, `from_roman` | re-exported | re-exported | re-exported |
| `aho_corasick_search`, `write_csv`, `parse_svg_info`, `render_markdown_table` | re-exported | re-exported | re-exported |
| `base64_encode`, `base64_decode`, `url_encode`, `convert_base`, `sha256_hex` | re-exported | re-exported | re-exported |
| `hmac_sha256_hex`, `decode_jwt_parts`, `audit_password`, `validate_cron`, `calculate_ipv4_subnet` | re-exported | re-exported | re-exported |
| `CivilDate`, `days_between`, `add_days`, `ToolPinState` | re-exported | re-exported | re-exported |
| `file_sha256`, `summarize_directory` (`sark_tools_native`) | re-exported | re-exported | n/a (native only) |
| `SYS_TOOL_REGISTRY`, `sys_tools_for_platform`, `HelperOp`, `adb_activation_guide` | re-exported | re-exported | re-exported |
| `NativeSystemProvider` (`/proc` memory, uptime, open fds) | Android OS APIs | re-exported | n/a (CSP `connect-src 'none'`) |
