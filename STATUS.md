# Migration Status (`STATUS.md`)

| Phase | Area | Status | Details |
|---|---|---|---|
| Phase 0 | Intake & Inventory | done | 331 tools across 29 categories in `com.toolbox`; 17 excluded folders cataloged |
| Phase 1 | Legacy Baseline | done | 17 excluded folders moved intact to `legacy/` via `git mv` |
| Phase A | Core, Sys Core, Adapters & Scaffolds | done | 12 Rust crates, Android `:sys`, Desktop Flutter shells, Web static Vercel configs, 17 legacy folders reconciled |
| Phase B | Epic Toolbox & Bookmarks Manager | done | `Subbarao6338/epic-bookmarx` inspected read-only in `/tmp`; **392 bookmarks** (`27 E`, `24 T`, `341 B`) + **89 subtools** inventoried in `docs/BOOKMARK_ANALYSIS.md` & `docs/EPIC_INVENTORY.md`; pure logic in `rust/core/src/features/phase_b.rs` |
| Phase C | AI Studio & AI Hub | done | Provider registry (`AI_PROVIDERS`, `PERCHANCE_SLUGS`), `StudioMode`, deterministic `PromptLab`, `GalleryItem` metadata in `rust/core/src/features/ai_studio.rs`; docs in `docs/STUDIO_PROVIDERS.md`, `docs/LIMITS.md`, `docs/MODELS.md` |
| Gate | Parity, Tests & Clippy | passing | `scripts/check_parity.py`, `cargo test --workspace`, `cargo clippy --workspace --all-targets -- -D warnings` |
