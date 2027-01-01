# Migration Status (`STATUS.md`)

| Phase | Area | Status | Details |
|---|---|---|---|
| Phase 0 | Intake & Inventory | done | 331 tools across 29 categories inventoried in `com.toolbox`; 17 excluded source folders cataloged |
| Phase 1 | Legacy Baseline | done | 17 excluded folders moved intact to `legacy/` via `git mv`; `features.md`, `MERGE_LOG.md`, `PERF.md` created |
| Phase A | Rust Workspace & Core | done | 12 workspace crates compiling cleanly with zero warnings and 29 passing unit tests |
| Phase A | Thin Adapters (6) | done | `uniffi`, `api`, `wasm`, `uniffi_sys`, `api_sys`, `wasm_sys` re-export core registries |
| Phase A | Android `:app` | preserved | Existing `com.toolbox` app preserved in place; `arm64-v8a` only; `en`/`te` only |
| Phase A | Android `:sys` | done | `sark.tools.sys` module added (`minSdk = 29`, `arm64-v8a`, zero `INTERNET`, `en`/`te` ADB guide) |
| Phase A | Desktop (`desktop/`, `desktop-sys/`) | scaffolded | Flutter 3.50 shells with `Favorites`/`Tools`/`Settings` tabs and `en`/`te` toggle |
| Phase A | Web (`web/`, `web-sys/`) | scaffolded | Static Vercel Hobby configs; `web-sys/vercel.json` enforces CSP `connect-src 'none'` |
| Phase A | Parity Gate | done | `scripts/check_parity.py` validates registry, adapters, ABIs, locales, and zero-network invariants |
| Phase B | Epic Toolbox & Bookmarks | planned | Inventory `Subbarao6338/epic-bookmarx` into `docs/EPIC_INVENTORY.md` & `docs/BOOKMARK_ANALYSIS.md` |
| Phase C | AI Studio & AI Hub | planned | Registry-driven providers (`docs/STUDIO_PROVIDERS.md`, `docs/LIMITS.md`, `docs/MODELS.md`) |
