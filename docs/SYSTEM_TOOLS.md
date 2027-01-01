# System Tools Classification (`docs/SYSTEM_TOOLS.md`)

Deep OS, hardware, and privileged operations are isolated in **Sark System Tools** (`sark.tools.sys`) so **Sark Tools** (`app.sark.tools`) maintains a small permission footprint.

| Domain | Sark Tools (`app.sark.tools`) | Sark System Tools (`sark.tools.sys`) |
|---|---|---|
| Pure utilities, converters, calculators, text/dev tools, date/time | Yes (all platforms) | No |
| Permission Center, ADB activation & HyperOS guides | No | Yes (Android / Desktop / read-only Web) |
| Local OS diagnostics, memory/kernel info | Basic device info only | Full diagnostics (zero network) |
| Privileged desktop helper (`sark_sys_helper`) | No | Yes (allow-listed typed ops, no shell) |
| Web network policy | Static assets / optional user-triggered APIs | Strictly `connect-src 'none'` |
