# Features Contract (`features.md`)

> Single source of truth for **Sark Tools** (`app.sark.tools`) and **Sark System Tools** (`sark.tools.sys`).
> Reconciles `com.toolbox` and all **17 excluded `legacy/` source folders**: `algo`, `AppManager`, `csv`, `DailyTools-main`, `devpulse`, `epic-tools`, `essentials`, `gsl`, `inure`, `io`, `muntashirakon`, `omni-toolbox`, `omnitoolbox`, `proc`, `svg`, `toolbox-omni`, `toolkit`.
> Supported locales: **English (`en`)** and **Telugu (`te`)** only.

## Sark Tools (`app.sark.tools`)

| ID | Feature | Source(s) | Android | Windows | Linux | Web | Tests | Notes |
|---|---|---|---|---|---|---|---|---|
| `unit_converter` | Unit Converter (12+ physical categories) | `com.toolbox`, `omni-toolbox`, `epic-tools` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `converts_length_and_speed` | Pure wasm32-safe core |
| `temperature_converter` | Temperature Converter (C/F/K) | `com.toolbox`, `omni-toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `converts_temperature_accurately` | Pure wasm32-safe core |
| `storage_converter` | Data Storage Converter (SI & IEC) | `com.toolbox`, `omni-toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `converts_si_and_iec_storage` | Pure wasm32-safe core |
| `currency_converter` | Currency Converter | `epic-tools`, `omni-toolbox` | merged (tools) | merged (tools) | merged (tools) | limited(offline subset) | registry | Saved offline rates; live refresh opt-in |
| `emi_calculator` | EMI / Loan Calculator | `com.toolbox`, `omni-toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `emi_positive_interest_matches_expected` | Handles 0% interest safely |
| `compound_interest` | Compound Interest Calculator | `com.toolbox`, `omni-toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `compound_interest_works` | Pure wasm32-safe core |
| `discount_calculator` | Discount Calculator | `omni-toolbox`, `omnitoolbox`, `toolbox-omni` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | `markdown_table_bmr_discount_and_fuel` | Pure wasm32-safe core |
| `fuel_cost_calculator` | Fuel Cost Calculator | `omni-toolbox`, `omnitoolbox`, `toolbox-omni` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | `markdown_table_bmr_discount_and_fuel` | Pure wasm32-safe core |
| `bmi_calculator` | BMI Calculator | `com.toolbox`, `omni-toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `bmi_categories_are_accurate` | Pure wasm32-safe core |
| `bmr_calculator` | BMR & Calorie Calculator | `omni-toolbox`, `omnitoolbox`, `toolbox-omni` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | `markdown_table_bmr_discount_and_fuel` | Mifflin-St Jeor equation |
| `equation_solver` | Quadratic Equation Solver | `com.toolbox`, `omni-toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `quadratic_solver_handles_two_one_zero_and_linear` | Real roots & linear fallback |
| `text_stats` | Text Statistics & Counter | `com.toolbox`, `epic-tools` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `stats_count_correctly` | Chars, words, lines |
| `sort_dedupe_lines` | Sort & Dedupe Lines | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `sort_dedupe_works` | Case-sensitive toggle |
| `multi_pattern_search` | Multi-Pattern Search (Aho-Corasick) | `legacy/algo`, `legacy/muntashirakon` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | `aho_corasick_finds_overlapping_patterns` | Pure Rust automaton |
| `csv_writer` | CSV Exporter & JSON/CSV | `legacy/csv`, `legacy/epic-tools`, `legacy/muntashirakon` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | `csv_writer_escapes_commas_and_quotes` | RFC 4180 compliant |
| `markdown_table` | Markdown Table Generator | `legacy/epic-tools` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | `markdown_table_bmr_discount_and_fuel` | GFM table output |
| `svg_inspector` | SVG Inspector & Parser | `legacy/svg`, `legacy/muntashirakon` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | `svg_parser_extracts_dimensions` | Extracts width/height/viewBox |
| `roman_numerals` | Roman Numerals Converter | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `roman_round_trip` | Canonical 1..3999 |
| `base64` | Base64 Encode / Decode | `com.toolbox`, `legacy/epic-tools` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `base64_round_trip` | Pure wasm32-safe core |
| `url_encoder` | URL Encoder (RFC 3986) | `com.toolbox`, `legacy/epic-tools` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `url_encode_escapes_reserved_chars` | Pure wasm32-safe core |
| `jwt_debugger` | JWT Decoder | `legacy/epic-tools` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | `jwt_decoder_parses_header_and_payload` | Local Base64URL decode, zero network |
| `cron_parser` | Cron Expression Validator | `legacy/epic-tools` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | `password_audit_and_cron_validator` | Validates 5-field cron schedules |
| `subnet_calculator` | IPv4 Subnet / CIDR Calculator | `legacy/epic-tools` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | `subnet_calculator_handles_slash_24` | Network, broadcast, netmask, host range |
| `number_base` | Number Base Converter (radix 2..36) | `com.toolbox` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `base_conversion_works` | 128-bit integer range |
| `sha256_hash` | SHA-256 Hash / Checksum | `com.toolbox`, `legacy/epic-tools` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `sha256_matches_nist_vectors` | FIPS 180-4 pure Rust |
| `hmac_sha256` | HMAC-SHA256 Signer | `legacy/epic-tools` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | `hmac_sha256_matches_rfc4231_vector` | RFC 2104 / RFC 4231 verified |
| `password_audit` | Password Entropy Audit | `legacy/epic-tools` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | `password_audit_and_cron_validator` | Local bit-entropy estimator |
| `date_calculator` | Date Calculator | `com.toolbox`, `legacy/epic-tools` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `days_between_calculates_exact_difference` | Howard Hinnant civil-date algorithm |
| `pomodoro_timer` | Pomodoro & Focus Timer | `com.toolbox`, `legacy/epic-tools` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | registry | Quick Tile + Home Shortcut |
| `flashlight` | Flashlight / Torch | `com.toolbox`, `legacy/devpulse` | ported (tools) | limited(screen fallback) | limited(screen fallback) | n/a(no raw torch API) | Android UI | Quick Tile + Home Shortcut |
| `compass` | Compass | `com.toolbox`, `legacy/devpulse`, `legacy/toolkit` | ported (tools) | limited(hardware sensor optional) | limited(hardware sensor optional) | n/a(no raw magnetometer API) | Android UI | Quick Tile + Home Shortcut |
| `white_noise_binaural` | White Noise & Binaural Beats | `com.toolbox`, `legacy/omni-toolbox` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | registry | Quick Tile + Home Shortcut |
| `metronome` | Metronome & Pitch Tuner | `com.toolbox`, `legacy/omni-toolbox` | merged (tools) | merged (tools) | merged (tools) | limited(offline subset) | registry | Mic tuner optional |
| `moon_phase_panchangam` | Moon Phase & Panchangam | `legacy/omni-toolbox`, `legacy/epic-tools` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | registry | Phase B expands full panchangam |
| `quick_tiles_suite` | Quick Settings Tiles Suite (27 tiles) | `legacy/toolkit`, `legacy/gsl`, `legacy/essentials` | merged (tools) | limited(desktop pin) | limited(desktop pin) | n/a(OS tile only) | registry | Caffeine, Coin Flip, Dice Roll, Counter, Breathing, Level, Lux |
| `translation_overlay` | In-App Translation Helper (`en`/`te`) | `legacy/essentials` | merged (tools) | merged (tools) | merged (tools) | merged (tools) | `locale_parsing_restricts_to_en_and_te` | English & Telugu only |
| `storage_analyzer` | Storage Analyzer | `com.toolbox`, `legacy/io` | ported (tools) | ported (tools) | ported (tools) | n/a(requires native OS APIs) | `summarize_directory_reads_current_dir` | SAF on Android (no `MANAGE_EXTERNAL_STORAGE`) |
| `daily_tools_hub` | Daily Tools & Epic Web Hub | `legacy/DailyTools-main`, `legacy/epic-tools` | merged (tools) | merged (tools) | merged (tools) | limited(offline subset) | registry | Consolidated web/doc/notion/bookmarklets |

## Phase B — Epic Toolbox & Bookmarks Manager

| ID | Feature | Source(s) | Android | Windows | Linux | Web | Tests | Notes |
|---|---|---|---|---|---|---|---|---|
| `bookmarks_manager` | Bookmarks Manager (392 imported, T/E/B, Netscape HTML export) | `epic-bookmarx` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `bookmarks_search_and_export_netscape` | See `docs/BOOKMARK_ANALYSIS.md` |
| `data_anomaly_stats` | Statistics & Z-Score Anomaly Detector | `epic-bookmarx` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `data_analysis_detects_outliers` | Mean, median, stddev, min/max, outliers |
| `image_edit_lab` | Image Privacy / Edit Lab | `epic-bookmarx` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `image_adjustments_clamp_and_reset` | Brightness, contrast, saturation, hue, blur, reset |
| `sql_formatter` | SQL / KQL Formatter | `epic-bookmarx` | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `sql_formatter_uppercases_and_breaks_clauses` | Offline keyword & clause formatter |

## Phase C — AI Studio & AI Hub

| ID | Feature | Source(s) | Android | Windows | Linux | Web | Tests | Notes |
|---|---|---|---|---|---|---|---|---|
| `ai_studio` | AI Studio (Perchance, Pollinations, AI Horde, HF Spaces, TTS, LocalEngine) | Phase C | ported (tools) | ported (tools) | ported (tools) | limited(embedded/API only) | `provider_registry_enforces_safe_defaults` | Free defaults, `nsfw=false`, one-time consent |
| `ai_hub_chat` | AI Hub (Persistent Chat Sessions & Split Panes) | Phase C | ported (tools) | ported (tools) | ported (tools) | limited(handoff only) | registry | Google sign-in handoff-only |
| `ai_prompt_lab` | Prompt Lab (`{a|b|c}`, `{1-5}`, nesting, seeds) | Phase C | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `prompt_lab_is_deterministic_and_handles_nesting_and_ranges` | Deterministic SplitMix64 PRNG |
| `ai_gallery_export` | AI Unified Gallery & Export | Phase C | ported (tools) | ported (tools) | ported (tools) | ported (tools) | `provider_registry_enforces_safe_defaults` | `ai_generated_note` default true (toggleable) |
| `ai_face_swap` | Face Swap (Spaces / Consent) | Phase C | ported (tools) | ported (tools) | ported (tools) | limited(external Space) | registry | One-time consent & strict safety filters |

## Sark System Tools (`sark.tools.sys`, zero network)

| ID | Feature | Source(s) | Android | Windows | Linux | Web | Tests | Notes |
|---|---|---|---|---|---|---|---|---|
| `sys_permission_center` | Permission Center | `sark_tools_sys_core`, `legacy/devpulse` | ported (sys) | ported (sys) | ported (sys) | limited(read-only; CSP connect-src 'none') | `sys_registry_uses_exact_identifier_and_unique_ids` | Tier 0/1/2 + revoke guides |
| `sys_device_diagnostics` | System & Proc Diagnostics | `sark_tools_sys_native`, `legacy/proc`, `legacy/devpulse` | ported (sys) | ported (sys) | ported (sys) | limited(read-only; CSP connect-src 'none') | `native_provider_returns_valid_snapshot` | OS, memory, uptime, open fds |
| `sys_adb_guide` | One-Time ADB Activation & HyperOS Guide | `sark_tools_sys_core`, `legacy/essentials` | ported (sys) | limited(reference guide) | limited(reference guide) | limited(read-only guide) | `sys_registry_uses_exact_identifier_and_unique_ids` | Replaces Accessibility/Shizuku/root |
| `sys_app_manager` | App Manager & Inspector | `legacy/AppManager`, `legacy/muntashirakon`, `legacy/inure`, `legacy/devpulse` | merged (sys) | limited(package equivalent) | limited(package equivalent) | n/a(no OS package API) | registry | Zero network |
| `sys_apk_manifest_dex` | APK / Manifest / DEX Analyzer | `legacy/AppManager`, `legacy/muntashirakon`, `legacy/inure` | merged (sys) | limited(package equivalent) | limited(package equivalent) | n/a(no OS package API) | registry | Local inspection only |
| `sys_hardware_tests` | Hardware Diagnostics Suite | `legacy/devpulse` | merged (sys) | limited(hardware optional) | limited(hardware optional) | n/a(no raw hardware API) | registry | CPU, battery, display, sensors, multitouch |
| `sys_logcat_viewer` | Logcat & Process Viewer | `legacy/AppManager`, `legacy/inure`, `legacy/proc` | merged (sys) | limited(journald/event log) | limited(journald/proc) | n/a(no OS log API) | registry | One-time ADB `DUMP`/log grant on Android |
| `sys_debloat_profiles` | Debloat & Rules Profiles | `legacy/AppManager`, `legacy/muntashirakon` | merged (sys) | limited(startup/service profiles) | limited(unit profiles) | n/a(no OS privilege API) | registry | Reversible backups; no root |
| `sys_usage_screentime` | Usage & Screen Time Analytics | `legacy/devpulse`, `legacy/AppManager` | merged (sys) | limited(desktop equivalent) | limited(desktop equivalent) | n/a(no OS usage API) | registry | Usage Access required |
| `sys_system_tiles` | System Quick Tiles & Lock Helper | `legacy/toolkit`, `legacy/gsl`, `legacy/essentials` | merged (sys) | limited(desktop shortcut) | limited(desktop shortcut) | n/a(OS tile only) | registry | DNS, USB debug, NFC, sound, lock |
| `sys_capsule_status` | Status Capsule & Monitors | `legacy/essentials`, `legacy/devpulse` | merged (sys) | limited(tray indicator) | limited(tray indicator) | n/a(OS notification only) | registry | Visible persistent indicator |
| `sys_file_overlay` | Local FS & Proc Inspector | `legacy/io`, `legacy/proc`, `legacy/muntashirakon` | merged (sys) | limited(local FS) | limited(local FS + `/proc`) | n/a(no raw FS API) | `native_provider_returns_valid_snapshot` | Read-only inspection |
