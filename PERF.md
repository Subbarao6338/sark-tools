# Performance Baseline (`PERF.md`)

| Metric | Baseline (Phase A) | Target / Budget | Notes |
|---|---|---|---|
| `rust/core` external crate dependencies | `0` (pure `std`) | minimal / zero-bloat | Instant offline build, minimal WASM footprint |
| `sark_sys_helper` release profile | `opt-level = "z"`, `lto = "fat"`, `panic = "abort"`, `strip = true` | < 1 MB stripped binary | Zero shell exec, zero network deps |
| Android ABIs (`app` and `sys`) | `arm64-v8a` only | `arm64-v8a` only | R8 + `isShrinkResources = true` enabled for release |
| Android locales (`app` and `sys`) | `en`, `te` only | `en`, `te` only | Drops unused locale packs |
| Unit test suite (`cargo test --workspace`) | 29 passed in ~0.00s runtime | < 1s | Pure unit tests with no sleeps or network |
