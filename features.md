# Features Contract (`features.md`)

> Single source of truth for **Sark Tools** (`app.sark.tools`) and **Sark System Tools** (`sark.tools.sys`).
> Supported locales: **English (`en`)** and **Telugu (`te`)** only.
> Top-level navigation: **Favorites**, **Tools**, **Settings** on every platform.

## Phase A — Core Migrated Features (Sark Tools)

| ID | Feature | Source(s) | Android | Windows | Linux | Web | Tests | Notes |
|---|---|---|---|---|---|---|---|---|
| `unit_converter` | Unit Converter (length, weight, storage, volume, speed, area, time, pressure, energy, power, angle, frequency) | `com.toolbox`, `legacy/*` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `sark_tools_core::features::unit_converters` | Pure wasm32-safe core |
| `temperature_converter` | Temperature Converter (C / F / K) | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `converts_temperature_accurately` | Pure wasm32-safe core |
| `storage_converter` | Data Storage Converter (SI decimal & IEC binary) | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `converts_si_and_iec_storage` | Pure wasm32-safe core |
| `emi_calculator` | EMI / Loan Calculator | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `emi_positive_interest_matches_expected` | Handles 0% interest safely |
| `compound_interest` | Compound Interest Calculator | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `compound_interest_works` | Pure wasm32-safe core |
| `bmi_calculator` | BMI Calculator | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `bmi_categories_are_accurate` | Pure wasm32-safe core |
| `equation_solver` | Quadratic Equation Solver | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `quadratic_solver_handles_two_one_zero_and_linear` | Real roots & linear fallback |
| `text_stats` | Text Statistics & Counter | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `stats_count_correctly` | Chars, words, lines |
| `sort_dedupe_lines` | Sort & Dedupe Lines | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `sort_dedupe_works` | Case-sensitive toggle |
| `roman_numerals` | Roman Numerals Converter | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `roman_round_trip` | Canonical validation 1..3999 |
| `base64` | Base64 Encode / Decode | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `base64_round_trip` | Pure wasm32-safe core |
| `url_encoder` | URL Encoder (RFC 3986) | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `url_encode_escapes_reserved_chars` | Pure wasm32-safe core |
| `number_base` | Number Base Converter (radix 2..36) | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `base_conversion_works` | 128-bit integer range |
| `sha256_hash` | SHA-256 Hash / Checksum | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `sha256_matches_nist_vectors` | FIPS 180-4 pure Rust; file helper in `sark_tools_native` |
| `date_calculator` | Date Calculator | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `days_between_calculates_exact_difference` | Howard Hinnant civil-date algorithm |
| `flashlight` | Flashlight / Torch | `com.toolbox` | ported (tools) | limited(screen fallback) | limited(screen fallback) | n/a(no raw torch API) | Android UI | Quick Tile + Home Shortcut supported |
| `compass` | Compass | `com.toolbox` | ported (tools) | limited(hardware sensor optional) | limited(hardware sensor optional) | n/a(no raw magnetometer API) | Android UI | Quick Tile + Home Shortcut supported |
| `storage_analyzer` | Storage Analyzer | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | n/a(requires native OS APIs) | `summarize_directory_reads_current_dir` | Uses SAF on Android (no `MANAGE_EXTERNAL_STORAGE`) |

## Phase A — Sark System Tools (`sark.tools.sys`, zero network)

| ID | Feature | Source(s) | Android | Windows | Linux | Web | Tests | Notes |
|---|---|---|---|---|---|---|---|---|
| `sys_permission_center` | Permission Center | `sark_tools_sys_core` | ported (sys) | ported (sys) | ported (sys) | limited(read-only browser APIs; CSP connect-src 'none') | `sys_registry_uses_exact_identifier_and_bilingual_guides` | Tier 0/1/2 visibility + revoke guides |
| `sys_device_diagnostics` | System Diagnostics | `sark_tools_sys_native` | ported (sys) | ported (sys) | ported (sys) | limited(read-only browser APIs; CSP connect-src 'none') | `native_provider_returns_valid_snapshot` | Zero network access |
| `sys_adb_guide` | One-Time ADB Activation & HyperOS Guide | `sark_tools_sys_core` | ported (sys) | limited(reference guide) | limited(reference guide) | limited(read-only reference guide) | `sys_registry_uses_exact_identifier_and_bilingual_guides` | English & Telugu; no Accessibility, no Shizuku, no root |

## Navigation, Gestures & Localization

| ID | Feature | Source(s) | Android | Windows | Linux | Web | Tests | Notes |
|---|---|---|---|---|---|---|---|---|
| `nav_tabs` | Primary tabs: `Favorites`, `Tools`, `Settings` | all platforms | ported | ported | ported | planned | manual / unit | Shared IA across both app families |
| `long_press_actions` | Long-press menu: Favorite / Quick Tile / Home Shortcut | `sark_tools_core::features::favorites` | ported | planned(tray/pin) | planned(launcher pin) | planned(PWA shortcut) | `toggle_pins_add_and_remove` | Core state in `ToolPinState` |
| `localization_en_te` | English & Telugu localization only | `sark_tools_common::Locale` | ported | ported | ported | planned | `locale_parsing_restricts_to_en_and_te` | No extra locale packs |

## Upcoming Phases

- **Remaining Android `com.toolbox` tools:** 331 total definitions inventoried across 29 categories in `app/src/main/java/com/toolbox/dashboard/ToolDefinition.kt` (Android app continues compiling cleanly).
- **Phase B:** Epic Toolbox & bookmarks manager (`Subbarao6338/epic-bookmarx`), `docs/EPIC_INVENTORY.md`, `docs/BOOKMARK_ANALYSIS.md`.
- **Phase C:** AI Studio, AI Hub, Perchance, Pollinations, AI Horde, HF Spaces (Gradio), gallery/export, `docs/STUDIO_PROVIDERS.md`, `docs/LIMITS.md`, `docs/MODELS.md`.
