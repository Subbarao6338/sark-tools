# AI Studio Providers (`docs/STUDIO_PROVIDERS.md`)

> Free defaults (no key required), zero ads/SDKs, one-time consent per provider, no scraping/proxying/script injection, and no silent provider hopping.

| Provider ID | Tier | Key Required | Default Enabled | Capabilities | Notes |
|---|---|---|---|---|---|
| `perchance_embed` | `community` | No | Yes | Image, Video, Text, TTS | Embedded catalog + "Copy prompt and open"; no scraping or script injection |
| `pollinations` | `community` | No | Yes | Image, Text | Anonymous legacy endpoints with health checks & backoff |
| `ai_horde` | `community` | No | Yes | Image, Text | Public `0000000000` or owner key; descriptive `Client-Agent`; `nsfw=false`, `censor_nsfw=true` |
| `hf_spaces_gradio` | `verified` | No | Yes | Image, Video, Text, TTS, Face Swap | Generic `/gradio_api/info` runner; ZeroGPU quota handling without auto-retry loops |
| `system_tts` | `verified` | No | Yes | TTS | Offline OS speech synthesis (English/Telugu when voice pack installed) |
| `local_engine` | `verified` | No | No | Image, Text | On-device models downloaded on demand only |
| `keyed_free_tiers` | `unverified` | Yes | No | Image, Video, Text, TTS | Off until user saves key in `SecretStore` (Android Keystore / desktop keychain) |
