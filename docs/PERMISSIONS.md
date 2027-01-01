# Permissions & Privilege Model (`docs/PERMISSIONS.md`)

## Sark System Tools (`sark.tools.sys`)

- **Network:** Zero network code on every platform. No `INTERNET` permission in `sys/src/main/AndroidManifest.xml`, no network client in `rust/sys_core`/`rust/sys_native`/`rust/sys_helper`, and CSP `connect-src 'none'` in `web-sys/vercel.json`.
- **Android privileged access:** Uses **one-time ADB activation** instead of Accessibility Services, Shizuku, or root (`n/a(root)`).
  - Grant: `adb shell pm grant sark.tools.sys android.permission.DUMP`
  - Revoke: `adb shell pm revoke sark.tools.sys android.permission.DUMP`
  - HyperOS: Enable Autostart, set Battery Saver to *No restrictions*, and allow background pop-up windows.
- **Desktop privileged helper (`sark_sys_helper`):**
  - Tier 0: Normal invoking user (`read_system_info`, `read_memory_info`, `audit_helper_config`)
  - Tier 1: On-demand elevated helper (`list_permission_states`)
  - Tier 2: Optional persistent helper with visible tray indicator
  - Never executes shell commands; only accepts typed allow-listed `HelperOp` variants.
