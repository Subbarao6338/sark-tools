# Merge Log (`MERGE_LOG.md`)

All 17 excluded source folders previously stored inside `app/src/main/java/com/` were preserved intact under `legacy/` via `git mv`.

| Group | Source Folders in `legacy/` | Files | Differences & Overlap | Decision | Rationale |
|---|---|---|---|---|---|
| Omni Toolbox clones | `legacy/omnitoolbox`, `legacy/toolbox-omni`, `legacy/omni-toolbox` | 293 + 289 + 285 | Three near-identical copies of Omni Toolbox (`data/`, `model/`, `navigation/`, `service/`, `ui/`, `utils/`, `viewmodel/`, `widget/`). | Archived intact in `legacy/`; active canonical codebase remains `com.toolbox`. | Avoids duplicate compilation and keeps originals for behavior comparison. |
| App Manager & Muntashirakon | `legacy/AppManager`, `legacy/muntashirakon`, `legacy/algo`, `legacy/csv`, `legacy/io`, `legacy/proc`, `legacy/svg` | 720 + 1041 + 25 | Deep OS / APK / package management utilities split across namespaces. | Archived intact in `legacy/`; deep system capabilities belong in `sark.tools.sys` (`rust/sys_core`, `rust/sys_native`, `rust/sys_helper`). | Keeps `app.sark.tools` permissions minimal. |
| Inure | `legacy/inure` | 1122 | App/system inspector overlapping `AppManager`. | Archived intact in `legacy/`; selectively evaluate unique views for `sark.tools.sys`. | Zero silent deletion; single canonical implementation per tool. |
| Essentials | `legacy/essentials` | 797 | Contains Shizuku-based helpers and utilities. | Archived intact in `legacy/`; Shizuku/Accessibility replaced by one-time ADB activation in `sark.tools.sys`. | Complies with Section 8 policy (no Accessibility or Shizuku). |
| Other Utility Sources | `legacy/epic-tools` (233), `legacy/toolkit` (181), `legacy/devpulse` (78), `legacy/gsl` (67), `legacy/DailyTools-main` (22) | 581 | Domain calculators, dev utilities, daily tools, widgets. | Archived intact in `legacy/`; pure logic migrates into `rust/core/src/features/`. | One Rust core implementation shared across all 4 platforms. |
