#!/usr/bin/env python3
"""Parity and policy gate for Sark Tools and Sark System Tools.

Checks:
1. Every tool ID in rust/core/src/registry/mod.rs and rust/sys_core/src/lib.rs
   is recorded in features.md.
2. Every core adapter (uniffi, api, wasm, uniffi_sys, api_sys, wasm_sys) re-exports
   its core registry.
3. Android :sys manifest declares zero INTERNET permission.
4. web-sys/vercel.json enforces CSP connect-src 'none'.
5. Android :app and :sys restrict ABI filters to arm64-v8a only and localeFilters to en/te.
"""

from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parent.parent


def extract_tool_ids(path: Path) -> list[str]:
    text = path.read_text(encoding="utf-8")
    return re.findall(r'id:\s*"([^"]+)"', text)


def main() -> int:
    errors: list[str] = []

    core_ids = extract_tool_ids(ROOT / "rust/core/src/registry/mod.rs")
    sys_ids = extract_tool_ids(ROOT / "rust/sys_core/src/lib.rs")
    features_md = (ROOT / "features.md").read_text(encoding="utf-8")

    core_registry_text = (ROOT / "rust/core/src/registry/mod.rs").read_text(encoding="utf-8")
    if 'category: "Converters"' in core_registry_text:
        errors.append('rust/core/src/registry/mod.rs must use "UnitConverters" instead of orphaned "Converters"')

    seen_ids: set[str] = set()
    for tid in core_ids + sys_ids:
        if tid in seen_ids:
            errors.append(f"Duplicate tool ID '{tid}' across core and sys_core registries")
        seen_ids.add(tid)
        if f"`{tid}`" not in features_md and tid not in features_md:
            errors.append(f"Tool ID '{tid}' missing from features.md")

    for adapter, expected in [
        ("rust/uniffi/src/lib.rs", "TOOL_REGISTRY"),
        ("rust/api/src/lib.rs", "TOOL_REGISTRY"),
        ("rust/wasm/src/lib.rs", "TOOL_REGISTRY"),
        ("rust/uniffi_sys/src/lib.rs", "SYS_TOOL_REGISTRY"),
        ("rust/api_sys/src/lib.rs", "SYS_TOOL_REGISTRY"),
        ("rust/wasm_sys/src/lib.rs", "SYS_TOOL_REGISTRY"),
    ]:
        content = (ROOT / adapter).read_text(encoding="utf-8")
        if expected not in content:
            errors.append(f"Adapter {adapter} does not re-export {expected}")

    sys_manifest = (ROOT / "sys/src/main/AndroidManifest.xml").read_text(encoding="utf-8")
    if "android.permission.INTERNET" in sys_manifest:
        errors.append("sys/src/main/AndroidManifest.xml must NOT declare INTERNET permission")

    web_sys_vercel = (ROOT / "web-sys/vercel.json").read_text(encoding="utf-8")
    if "connect-src 'none'" not in web_sys_vercel:
        errors.append("web-sys/vercel.json must enforce CSP connect-src 'none'")

    for gradle_rel in ("app/build.gradle.kts", "sys/build.gradle.kts"):
        gradle_path = ROOT / gradle_rel
        gradle = gradle_path.read_text(encoding="utf-8")
        if '"arm64-v8a"' not in gradle:
            errors.append(f"{gradle_rel} missing arm64-v8a abiFilter")
        for forbidden_abi in ('"armeabi-v7a"', '"x86"', '"x86_64"'):
            if forbidden_abi in gradle:
                errors.append(f"{gradle_rel} includes forbidden ABI {forbidden_abi}")
        if 'listOf("en", "te")' not in gradle:
            errors.append(f"{gradle_rel} must restrict localeFilters to en and te")
        if "isMinifyEnabled = true" in gradle and '"proguard-rules.pro"' in gradle:
            proguard_path = gradle_path.parent / "proguard-rules.pro"
            if not proguard_path.is_file():
                errors.append(f"{gradle_rel} references missing {proguard_path.relative_to(ROOT)}")

    if errors:
        print("PARITY CHECK FAILED:", file=sys.stderr)
        for err in errors:
            print(f"  - {err}", file=sys.stderr)
        return 1

    print(
        f"PARITY CHECK PASSED: {len(core_ids)} tools + {len(sys_ids)} sys tools verified "
        "across features.md, 6 thin adapters, zero-network sys policies, ABIs, and locales."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
