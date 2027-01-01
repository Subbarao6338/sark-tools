# Native Dependencies, ABIs & Permissions (`NATIVE_DEPS.md`)

## Platform Matrix

| Platform | App ID / Package | Architecture / ABI Targets | Min / Target | Locales |
|---|---|---|---|---|
| Android (Sark Tools) | `sark.tools` (migrating to `app.sark.tools`) | **`arm64-v8a` only** | minSdk 26 (target 29), targetSdk 36 | `en`, `te` |
| Android (Sark System Tools) | `sark.tools.sys` | **`arm64-v8a` only** | minSdk 29, targetSdk 36 | `en`, `te` |
| Windows (both apps) | `Sark Tools`, `Sark System Tools` + `sark_sys_helper.exe` | x86_64 (Intel/AMD), ARM64 (Snapdragon/MediaTek WoA) | Desktop Flutter 3+ | `en`, `te` |
| Linux (Sark Tools) | Flatpak | x86_64 (Intel/AMD), aarch64 (Snapdragon/MediaTek) | Desktop Flutter 3+ | `en`, `te` |
| Linux (Sark System Tools) | native (`.deb` / `.rpm` / AppImage) | x86_64, aarch64 | Desktop Flutter 3+ | `en`, `te` |
| Web (both apps) | Static SvelteKit on Vercel Hobby | WASM (`wasm32-unknown-unknown`) | Static only, no SSR | `en`, `te` |

## Toolchain Notes (Current Environment)

- `rustc` / `cargo`: 1.100.0 (`x86_64-unknown-linux-gnu` installed; `wasm32-unknown-unknown` and `cargo-ndk` not yet installed in this VM)
- `flutter`: 3.50.0 / `dart`: 3.14.0
- `node`: v22.23.5 / `npm`: 12.2.2
- `python3`: 3.12.16
- `java`: OpenJDK 21.0.13 / `ANDROID_HOME=/opt/android-sdk`
