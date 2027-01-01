# Provider Limits & Caps (`docs/LIMITS.md`)

| Provider | Rate / Quota Behavior | Handling Policy |
|---|---|---|
| Perchance (`perchance_embed`) | Site-managed rate limits inside embedded Web Host | User interacts directly; no scraping or proxying |
| Pollinations (`pollinations`) | Anonymous shared queue | Health checks + exponential backoff; no silent hopping |
| AI Horde (`ai_horde`) | Kudos / queue ETA for public key `0000000000` | Display live queue ETA; enforce `nsfw=false`, `censor_nsfw=true` |
| HF Spaces (`hf_spaces_gradio`) | ZeroGPU daily/minute quotas | Surface quota error directly; never auto-retry in a loop |
| `system_tts` | Offline, unlimited | Depends on installed OS voice packs |
| `local_engine` | Device RAM / storage bound | Explicit download confirmation before fetching weights |
