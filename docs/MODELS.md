# On-Device Model Notes (`docs/MODELS.md`)

> No model weights are bundled inside APK, desktop installer, or web assets. All optional `LocalEngine` models are downloaded strictly on demand by the user.

| Category | Status | Storage Policy | License Check |
|---|---|---|---|
| System TTS voices | OS-provided | Not bundled | OS vendor license |
| On-device text/image (`local_engine`) | Opt-in download only | Saved in app-private storage, removable anytime | Verified before enabling download |
