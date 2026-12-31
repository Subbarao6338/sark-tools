```markdown
---
name: sark-tools
description: "Migrate, merge, optimize, and expand the sark-tools (toolbox) repository—which may contain multiple app source folders or repository links—into two unified app families in a single repository: Sark Tools (Rust core + Kotlin/Compose Android APK + Flutter Windows EXE + Flutter Linux Flatpak + Svelte/SvelteKit static Vercel Web) and Sark System Tools (identifier sark.tools.sys). Includes Phase A existing utility migration, Phase B Epic Toolbox and bookmarks manager/analysis, Phase C AI Studio (image, video, text, chat sites, face swap, Perchance, free providers), modular com.toolbox.* architecture, long-press actions, Favorites/Tools/Settings tabs, one-time ADB activation, English/Telugu localization, arm64-only Android, multi-arch desktop support, latest dependency bumps, and strict features.md parity."
---

# Sark Tools: Migrate First, Merge, Optimize, and Maintain Parity

This skill governs one repository (`sark-tools`). The repo may hold the source of several similar apps in separate folders or references/links to repositories. Your mandate is to migrate first, reconcile and merge duplicates without silent deletion, keep all platforms in lockstep, optimize aggressively without sacrificing functionality, bump dependencies to latest compatible versions without breaking builds, deliver real compiling implementations (zero placeholders, mocks, or simulations), and ship cleanly.

It is a personal-use app suite that is never distributed, so skip store listings, branding work, public disclaimers, and release-compliance overhead. Keep `LICENSE` files, headers, and a short `NOTICE` for ported open-source code. Rules that protect other people or that external services enforce stay in force (see **Hard Limits**).

---

## 1. Outcome, Navigation, and App Families

### 1.1 Primary Navigation & Gestures
- **Top-level tabs (all platforms):** `Favorites`, `Tools`, `Settings`.
- **Long-press / context menu on any tool:**
  - **Add to Favorites** (persisted in core state/storage; synced across views).
  - **Add to Quick Tiles** (Android Quick Settings Tile binding; platform-appropriate pin/dock equivalent where OS tiles do not exist, documented in `features.md`).
  - **Add to Home Screen Shortcut** (Android pinned shortcut; desktop launcher/shortcut or web PWA shortcut equivalent where applicable, documented in `features.md`).
- **In-app detailed instructions:** Every tool, permission tier, ADB activation flow, and provider must include clear, step-by-step instructions directly inside the app (in English and Telugu).

### 1.2 Two App Families in One Repository (No Second Repo)
1. **Sark Tools:** The toolbox for Android, Windows, Linux, and web.
   - **Phase A:** Migrates and merges the repo's existing utility tool apps and shared infrastructure.
   - **Phase B:** Ports the owner's Epic Toolbox and bookmarks manager, and expands tools from bookmarked sites.
   - **Phase C:** Builds AI Studio with AI Hub chat sites, face swap, Perchance, and free providers.
2. **Sark System Tools** (identifier exactly `sark.tools.sys`): A **separate app** on every platform (Android, Windows, Linux, web) holding every tool needing deep system access on that platform. Keeps powerful permissions out of Sark Tools so its permission footprint stays small and parity stays clean.

### 1.3 Platform Matrix & Hardware Targets

| Platform | Status & Packaging | UI & Bridge Stack | Notes / Constraints |
|---|---|---|---|
| **Android** | Two APKs (`app.sark.tools` and `sark.tools.sys`); **minSdk 29 (Android 10)**, **targetSdk latest**; **ABI: `arm64-v8a` only**; responsive layouts for **phones, large screens, tablets, and foldables** | Kotlin + Jetpack Compose over core via **UniFFI** | Reconcile prior multi-ABI (`armeabi-v7a`, `x86_64`) notes to `arm64-v8a` only in `NATIVE_DEPS.md` and CI. |
| **Windows** | Two `.exe` / installer targets (`Sark Tools` and `Sark System Tools` + signed helper); **CPU targets: Intel (x86_64), AMD (x86_64), Snapdragon (ARM64), MediaTek (ARM64 / WoA as applicable)** | Flutter (Dart 3+, desktop only) over core via **flutter_rust_bridge v2** | UI runs as invoking user; elevated operations use allow-listed helper IPC. |
| **Linux** | **Sark Tools:** Flatpak (and bundle); **Sark System Tools:** native packages (`.deb`, `.rpm`, AppImage; packaging finalized in Phase 0); **CPU targets: Intel, AMD, Snapdragon (aarch64), MediaTek (aarch64)** | Flutter (Dart 3+, desktop only) over core via **flutter_rust_bridge v2** | Embedded webview capabilities on Linux may be limited; record exact limits in `features.md`. |
| **Web** | Two static SvelteKit apps hosted on **Vercel Hobby** (static only, no SSR, no Vercel Functions); `web-sys` enforces CSP `connect-src 'none'` on `web-sys` | Svelte (SvelteKit static) over Rust WASM (`wasm-bindgen`) in a Web Worker | Embedded sessions and on-device models are unavailable or limited on web; record per feature. |

Where a platform is `limited` or `n/a`, the reason is recorded in `features.md` per feature; it is never a silent gap.

### 1.4 Localization Policy
- **Supported languages:** **English and Telugu only** (UI strings, in-app instructions, permission guides, error/empty states, and key documentation references where applicable). Do not ship unrequested locale packs.

---

## 2. Core Principles & Reconciliation Rules

1. **Migration first.** Port what exists before adding anything new. No new feature work starts until every row in `features.md` is ported or recorded as `blocked` or `n/a` with a reason.
2. **`features.md` is the contract.** Lists every feature, functionality, setting, toggle + default, gesture, long-press/context menu, keyboard shortcut, notification + action, widget, quick tile, home screen shortcut, share target, deep link/intent, file type, import/export format, background task, permission flow, empty/loading/error state, theme, English/Telugu string, accessibility label, haptic/animation cue, remembered scroll/tab/query state, and tiny convenience. One row per behavior; never delete rows; update in the same commit as code.
3. **Merge, do not delete.** Originals stay untouched in `legacy/`. Reconcile duplicates into the **superset** of behavior (safest default, expose alternates as settings), use the better algorithm and lower resource cost, encode edge cases in tests, and log every group in `MERGE_LOG.md`.
4. **One change, every platform.** A change to behavior lands in core, every adapter (UniFFI, FRB, wasm-bindgen), every UI wrapper/screen, `features.md`, and `API_PARITY.md` together.
5. **Faster and lighter without compromise.** Optimization may never remove or weaken a feature.
6. **Bump versions safely.** Upgrade Rust crates, Gradle/AGP/Compose, Flutter/Dart, and Svelte/Vite dependencies to latest compatible versions without breaking anything; document pins/deviations in `STATUS.md` and `NATIVE_DEPS.md`.
7. **Actual implementations only.** Zero placeholders, stubs, mocks in production code, or simulations. Fixtures live in `tests/` only.
8. **Single commit execution.** Stage and commit everything for the change-set in a **single commit** (matching the requested single-commit workflow).
9. **Rust owns all logic.** Kotlin, Dart, and Svelte own only UI, routing, styling, animation, input capture, ephemeral UI state, and OS glue.

---

## 3. `features.md` Contract Format

Read every source folder/repo completely and write the baseline first:

```markdown
| ID | Feature | Source(s) | Android | Windows | Linux | Web | Tests | Notes |
|---|---|---|---|---|---|---|---|---|

```

Platform cells hold `planned`, `ported`, `merged`, `verified`, `limited(<reason>)`, `n/a(<reason>)`, or `blocked(<reason>)`, annotated with `(tools)` or `(sys)` where classified. Group rows under headings per feature area.

---

## 4. Merging Source Folders

1. `git mv` every original source folder into `legacy/<source-name>/` in the baseline commit. Never edit or delete anything there.
2. Group equivalent features across sources (same capability, different implementation). Add one entry per group to `MERGE_LOG.md`: sources, differences, decision, and rationale.
3. Decision rule: keep the superset of behavior (safest default + setting for alternate), better algorithm, lower resource cost, tests for edge cases.
4. Implement shared logic once in core `common/` or UI `common/`; never copy-paste between features.
5. A duplicate is retired only after the merged implementation passes tests encoding the retired one's behavior.

---

## 5. Parity & Performance Gates

### 5.1 Parity

* The registry in core is the source of truth for features and the platform matrix.
* `scripts/check_parity.py` compares exported core functions against each adapter, UI wrapper, and `features.md`, failing CI on any unrecorded gap.
* Every tool is delivered by exactly one app per platform (`Sark Tools` or `Sark System Tools`), and the same tool means the same thing across all four System Tools apps.

### 5.2 Performance

Record baselines first in `PERF.md` (native library and APK/bundle size per ABI, WASM size, cold-start work, memory ceilings for lists/media, `criterion` benchmarks in Rust). Then apply:

* Batch calls across FFI (return whole view-models, never per-item calls in scroll paths); never block main thread; lazy-initialize non-startup work.
* Stream and chunk I/O; bounded caches with eviction; avoid copies/allocations; event-driven updates over polling; schedule background work only when needed.
* Android: R8, resource shrinking, baseline profile, `arm64-v8a` split, no unused libraries.
* Flutter: `const` widgets, minimal rebuilds, tree-shaken icons.
* Web: code splitting, lazy WASM, Worker for heavy work.

---

## 6. Architecture & Modular Category Packages

### 6.1 Directory Layout

```text
legacy/<source-name>/         every original source folder, moved with git mv; never edited or deleted
rust/Cargo.toml               workspace
rust/core/                    crate sark_tools_core: common/ + features/<feature>/ + registry/, unit tests
rust/native/                  native-only work (disk, processes, downloads) behind core traits
rust/uniffi/                  Android adapter (UniFFI proc-macros, cdylib), thin, zero logic
rust/api/                     flutter_rust_bridge v2 adapter, thin, zero logic
rust/wasm/                    wasm-bindgen adapter (serde-wasm-bindgen + tsify-next), thin, zero logic
rust/common/                  wasm-safe helpers shared by both app families (units, formatting, registry types)
rust/sys_core/                crate sark_tools_sys_core (wasm32-safe): registry, models, parsers, policy, SystemProvider trait
rust/sys_native/              crate sark_tools_sys_native (native only): Windows and Linux providers behind cfg
rust/sys_helper/              crate sark_sys_helper: allow-listed typed privileged helper binary (no shell, audit log, backups)
rust/uniffi_sys/              System Tools adapter for Android (UniFFI proc-macros, cdylib sark_tools_sys_uniffi)
rust/api_sys/                 System Tools adapter for desktop (flutter_rust_bridge v2), thin, zero logic
rust/wasm_sys/                System Tools adapter and web providers (wasm-bindgen + web-sys), thin, zero logic
android/                      Gradle app (modules: app/ = app.sark.tools; sys/ = sark.tools.sys; common/ = shared)
desktop/                      Flutter app sark_tools (Windows + Linux ONLY), lib/features/<feature>/{ui,state}
desktop-sys/                  Flutter app 'Sark System Tools' (Windows + Linux ONLY), lib/features/<tool>/{ui,state}
web/                          SvelteKit adapter-static; WASM in Web Worker; vercel.json; scripts/vercel-build.sh
web-sys/                      Svelte PWA 'Sark System Tools' (static, own Vercel project, CSP connect-src 'none')
packaging/flatpak/            manifest, metainfo, .desktop, icon
packaging/sys/                Windows installer, Linux packages, polkit policy, URL-scheme registration, helper signing
docs/SYSTEM_TOOLS.md          classification of every tool into Sark Tools or Sark System Tools per platform
docs/PERMISSIONS.md           every permission/privilege: tool, platform, tier, why, how to grant, how to revoke
docs/EPIC_INVENTORY.md        Phase B source inventory
docs/BOOKMARK_ANALYSIS.md     Phase B bookmark classification (T / E / B)
docs/STUDIO_PROVIDERS.md      Phase C provider verification findings
docs/LIMITS.md                per-provider limits and caps
docs/MODELS.md                model licenses and sizes
features.md                   the contract: every feature, even tiny ones
MERGE_LOG.md                  one entry per merged feature group
API_PARITY.md                 core fn -> each adapter -> each UI wrapper
PERF.md                       baseline vs current measurements
STATUS.md                     resume table; NATIVE_DEPS.md: native libs, permissions, ABIs
scripts/check_parity.py       fails CI on parity gaps without a recorded reason
justfile
.github/workflows/

```

### 6.2 Core Engineering Rules

* **wasm32-safe cores:** `sark_tools_core` and `sark_tools_sys_core` must compile for native and `wasm32-unknown-unknown` (no `std::thread`, no blocking I/O, no `std::fs` outside storage traits with `rusqlite` native / `IndexedDB` web; wasm-compatible `reqwest`; `getrandom` with `js` feature; `tokio` only in adapter/native layers).
* **Thin adapters:** Core defines `EventSink<T>` for progress/events; adapters map to Kotlin `Flow`, Dart `Stream`, and Worker `postMessage`.
* **Android:** Reuse/adapt Compose UI; convert XML/Fragments to Compose; OS glue stays in Kotlin. `cargo-ndk` builds `arm64-v8a` into `jniLibs` (gitignored); generate bindings with `uniffi-bindgen generate --library`.
* **Desktop:** Flutter with Riverpod, Windows + Linux only; avoid `dart:io` in shared Dart; Windows `.exe` built on CI Windows runner.
* **Web:** Static output only; heavy work in Worker; WASM profile `opt-level = "z"`, `lto = "fat"`, `panic = "abort"`, `wasm-opt -Oz`; lazy-load WASM and large features.

### 6.3 Modular Category Packages (`com.toolbox.*` & Mirror Modules)

Organize tool code into self-contained category packages with a dedicated `<CategoryName>Registry.kt` (or equivalent):

* `com.toolbox.apptools` (`widgets_manager`, `quick_tiles_manager`, `shortcuts_manager`)
* `com.toolbox.audiotools` (`sound_meter`, `pitch_tuner`, `metronome`, `white_noise`, `spectrum_analyzer`)
* `com.toolbox.conversion` / `com.toolbox.unitconverters`
* `com.toolbox.calculators` (math, financial, health, geometry)
* `com.toolbox.datetime` (`date_calculator`, `stopwatch_timer`, `world_clock`, `focus_timer`)
* `com.toolbox.device` (`device_info`, `battery_info`, `screen_grid`)
* `com.toolbox.devtools` (`json_formatter`, `uuid_generator`, `regex_tester`, `html_entity_tool`)
* `com.toolbox.doctools` (`pdf_toolkit`, `document_scanner`, `pdf_to_images`, `compress_pdf`)
* `com.toolbox.education` (periodic table, science tools)
* `com.toolbox.everyday` (`flashlight`, `counter`, `password_generator`)
* `com.toolbox.filestools` (`storage_analyzer`, `duplicate_photos`)
* `com.toolbox.games` (`spin_wheel`, `random_name_picker`, `pokedex`)
* `com.toolbox.imagetools` (`image_editor`, `color_picker`, `screenshot_stitcher`)
* `com.toolbox.mediaconverters` (`image_resizer`, `image_format_converter`)
* `com.toolbox.networktools` (`wifi_signal`, `network_info`, `network_speed_test`, `web_tools`, `wifi_qr_share`)
* `com.toolbox.programmingtools` (`hash_encode`, `number_base`)
* `com.toolbox.sensors` / `com.toolbox.measurement` (`level`, `compass`, `protractor`, `vibrometer`)
* `com.toolbox.social` (`hashtag_generator`, `social_bio`, `social_preview`, `quote_maker`, `status_saver`)
* `com.toolbox.videotools` (`screen_recorder`, `video_editor`)
* `com.toolbox.ai` (AI Hub & Generative AI Tools)

Universal rules:

1. Dedicated top-level package + `<CategoryName>Registry.kt` per category.
2. Decoupled from other domains; consume shared utilities only from `core.*`.
3. Register in `ToolCategory` (label, tile color, icon tint, theme bindings), `allTools`, `Destinations.kt`, and `ToolboxApp.kt`.
4. Future categories: add `ToolCategory` enum + theme bindings, create package & registry, assign tools, and document in `.jules/skill.md` / skill notes.

---

## 7. Tools Specifics (Phases A, B, and C)

### 7.1 Phase A: Existing Tool Apps & Shared Infrastructure

* Inventory every app/tool into `features.md`; port pure tools to core with tests; map hardware/OS tools per platform without faking unsupported tools; populate tool lists from the core registry.
* **Web Host:** Persistent embedded web sessions (Android WebView outside Activity lifecycle via `MutableContextWrapper` pool; desktop `flutter_inappwebview`), LRU of N alive with state/URL restore, native chrome, data-driven navigation policy, Google sign-in handoff-only (Custom Tab/official app), optional per-site request-level content blocker (off by default).
* **Jobs, gallery, export:** Background job queue (Android foreground service/WorkManager, desktop task), cancel/retry, notifications, unified media gallery, single/multi/per-run/ZIP export.
* **Optional Remote Backend:** User-set base URL (default none) calling owner's FastAPI endpoints; tools needing it hidden until configured; never bundle Python.
* **Optional Keys:** Default needs no key; `Advanced > Keys` stores optional free-tier keys in `SecretStore` (Android Keystore, desktop keychain).

### 7.2 Phase B: Epic Toolbox, Bookmarks Manager & Analysis

* Source (`https://github.com/Subbarao6338/epic-bookmarx`, deployed at `epic-bookmarx.vercel.app` and `nhub-pi.vercel.app`): clone into `/tmp` read-only, never commit.
* Inventory into `docs/EPIC_INVENTORY.md` and `features.md`: document tools (including offline English-Telugu fallback), web/social (direct/public media natively; yt-dlp-class only via optional Remote Backend; SponsorBlock public API), productivity, data/math (statistics, anomaly detection, data quality, non-linear unit conversions), dev utilities (SQL/KQL formatters, JSON-to-TS, JSON/CSV), AI helpers, Image Privacy/Edit Lab (brightness, contrast, saturation, hue, blur, reset), Markdown editor, panchangam/astronomy, bookmarks manager.
* Port/merge pure logic into Rust core with Vitest/pytest golden cases; optional `rust-anything` (`analyze`, `bridge`, `record`, `diff`, `gate` only).
* Bookmarks manager: categories, pins, search, multi-URL entries, optional PIN/biometric lock, JSON/HTML import/export, one-time `data/` import, Web Host or system browser launch.
* Bookmark analysis (`docs/BOOKMARK_ANALYSIS.md`): classify every URL as **T** (tool), **E** (embed), or **B** (bookmark-only).

### 7.3 Phase C: AI Studio & AI Hub

* Unified UI/UX, free default (no key required), no ads/SDKs, visible limits, one-time consent per provider, all outputs in one gallery.
* Registry-driven `Provider` trait (`verified | community | unverified`) with health, limits, and logs in `docs/STUDIO_PROVIDERS.md`, `docs/LIMITS.md`, `docs/MODELS.md`.
* Providers:
* **Perchance (embedded):** Catalog of generator/chat/audio/video slugs; audited `perchance.org` save helper only; "Copy prompt and open"; no scraping/proxying/script injection.
* **Pollinations:** Anonymous legacy endpoints with health checks and backoff.
* **AI Horde:** Public `0000000000` or owner key, descriptive `Client-Agent`, `nsfw=false`, `censor_nsfw=true`, queue/ETA.
* **Hugging Face Spaces (Gradio):** Generic `/gradio_api/info` runner, SSE/queue progress, ZeroGPU quota handling without auto-retry loops.
* **System TTS, On-device models (`LocalEngine`, downloaded on demand), Keyed free tiers (off until key set), Account-based extras (off by default).**


* Tools: Text/Image/Edit+Inpaint/Outfit Try-On/Face Swap/Upscale/Remove BG/Image-to-Prompt/Face Restore, Text/Image-to-Video, AI Writer/Story & Character Chat/Prompt Enhancer, TTS, Prompt Lab (`{a|b|c}`, ranges, seeds, weights, nesting), Pipelines, Space Runner.
* Modes: `Select`, `Random`, `Auto`, `Featured`, `Multi` (no silent provider hopping).
* Gallery & Export: metadata/search/filter/favorites/tags/collections/compare/send-to, AI-generated metadata note by default (toggleable), single/multi/per-run/ZIP export, format conversion, MediaStore/Pictures save, backup/restore (never secrets).
* AI Hub (chat): Persistent embedded sessions, rail/swipe switcher, 2–3 pane split on tablets/desktop, "Send to chat", "Prompt relay", handoff-only Google login, no credential storage/autofill.
* Face Swap: Via Spaces/embedded sites with one-time consent, metadata note by default, and strict safety filters.

---

## 8. System Tools (`sark.tools.sys`) & ADB Activation

* **Classification (`docs/SYSTEM_TOOLS.md`):** Deep OS/hardware/privileged tools belong in `sark.tools.sys` (Android special-access/privileged/persistent services; Windows elevation/services/registry/WMI/ETW/SMART; Linux root/polkit/D-Bus/journald/sysfs/udev; Web permissioned/hardware APIs like WebUSB/WebBluetooth/WebSerial/WebHID/WebNFC/File System Access).
* **Android privileged access:** Use **one-time ADB activation instead of Accessibility Services or Shizuku**. Root is not used (`n/a(root)`). Include in-app English and Telugu ADB activation and revoke guides, plus HyperOS autostart/battery/background pop-up instructions.
* **Desktop privileged access:** Tier 0 normal user; Tier 1 on-demand elevated helper (UAC/polkit); Tier 2 optional persistent helper. `rust/sys_helper` exposes only allow-listed typed operations (no shell, authenticated local IPC, audit log, backups for reversible edits).
* **Permission Center:** Present on every platform (tier, status, grant/revoke guides, revoke/reset actions).
* **Privacy & security:** Zero network code (no Android `INTERNET` permission, no desktop network client, web CSP `connect-src 'none'`). Visible background indicators (persistent notification on Android, tray icon on desktop). No device-admin wipe/lock, no covert collection, no accessibility automation of other apps.
* **Interop:** Android explicit intent with signature-level permission; Windows/Linux `sark-tools-sys://tool/<id>`; Web link to `web-sys` Vercel project.
* **Packaging & release:** Matching versions across APKs, Windows installers (including signed `sark_sys_helper.exe`), Linux Sark Tools Flatpak + Sark System Tools native packages, and two Vercel Hobby static projects.

---

## 9. Hard Limits

* No ad SDKs, analytics, telemetry, or crash reporters.
* Real, compiling code only; no mocks, placeholders, or simulations in app code.
* No quota/rate-limit evasion (no proxies, VPN/IP rotation, throwaway accounts, UA spoofing, Cloudflare bypass, DRM circumvention, or paywall bypass).
* No scraping or calling undocumented backends of third-party sites.

---

## 10. Workflow, Session Handling & Verification

Single-commit execution per requested change-set (updating `STATUS.md`, `features.md`, `MERGE_LOG.md`, `API_PARITY.md`, `PERF.md`, and `NATIVE_DEPS.md` together):

0. **Intake:** Read repo/links and `STATUS.md`; inventory each source folder.
1. **Baseline:** `git mv` sources to `legacy/`, write `features.md` and `PERF.md` baseline.
2. **Plan:** Feature groups, merge decisions, API surface, dependency map, risks, and open Phase 0 decisions.
3. **Scaffold:** Workspace, adapters, platform apps, `justfile`, CI, `scripts/check_parity.py`.
4. **Migrate core:** Leaf-first feature groups with ported + merged edge-case tests.
5. **Migrate UIs:** Android (`app` + `sys`), Desktop (`desktop` + `desktop-sys`), Web (`web` + `web-sys`), respecting Phases A → B → C.
6. **Packaging & CI:** Matching-version builds for `arm64-v8a` APKs, multi-arch Windows EXEs/installers, Linux Flatpak + native system packages, and static Vercel projects.
7. **Optimize:** Profile, optimize without dropping features, update `PERF.md`.
8. **Verify** (run what the environment allows; never claim unrun checks passed):
* `cargo test --workspace`
* `cargo clippy --workspace -- -D warnings`
* `cargo check -p sark_tools_core --target wasm32-unknown-unknown --features storage-web`
* `(cd android && ./gradlew assembleDebug lintDebug testDebugUnitTest)`
* `(cd desktop && flutter_rust_bridge_codegen generate && flutter analyze && flutter test && flutter build linux)`
* `wasm-pack build rust/wasm --target web --release && (cd web && npm ci && npm run check && npm run build)`
* `cargo test -p sark_tools_sys_core -p sark_tools_sys_native`
* `cargo check -p sark_tools_sys_core --target wasm32-unknown-unknown`
* `cargo build -p sark_sys_helper`
* `(cd android && ./gradlew :sys:assembleDebug :sys:lintDebug :sys:testDebugUnitTest)`
* `(cd desktop-sys && flutter_rust_bridge_codegen generate && flutter analyze && flutter test && flutter build linux)`
* `wasm-pack build rust/wasm_sys --target web --release && (cd web-sys && npm ci && npm run check && npm run build)`
* `python scripts/check_parity.py`



PR / commit summary must cover: summary, plan deviations, per-feature/platform status, merge decisions, performance numbers, licensing notes, build/run commands, verification results, and unrun checks with reasons.

```[cite: 1, 2, 3, 4, 5]

```