//! Phase C core module: AI Studio & AI Hub registry, Prompt Lab expander, and Gallery metadata.
//!
//! Safety & privacy guarantees:
//! - Free default providers require no API key.
//! - Zero ad SDKs, telemetry, scraping, proxying, or script injection.
//! - AI Horde defaults strictly to `nsfw=false`, `censor_nsfw=true`.
//! - No silent provider hopping across `StudioMode`.
//! - AI-generated metadata note enabled by default (toggleable per item/export).

use sark_tools_common::CoreError;

/// Trust/verification tier for an AI Studio provider.
#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash)]
pub enum ProviderTier {
    Verified,
    Community,
    Unverified,
}

/// Execution mode for AI Studio (no silent provider hopping).
#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash)]
pub enum StudioMode {
    Select,
    Random,
    Auto,
    Featured,
    Multi,
}

/// Registry metadata for an AI Studio / AI Hub provider.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct AiProviderDescriptor {
    pub id: &'static str,
    pub name: &'static str,
    pub tier: ProviderTier,
    pub requires_key: bool,
    pub enabled_by_default: bool,
    pub supports_image: bool,
    pub supports_video: bool,
    pub supports_text: bool,
    pub supports_tts: bool,
    pub supports_face_swap: bool,
    pub notes: &'static str,
}

/// Canonical Phase C AI provider registry.
pub const AI_PROVIDERS: &[AiProviderDescriptor] = &[
    AiProviderDescriptor {
        id: "perchance_embed",
        name: "Perchance (Embedded Catalog)",
        tier: ProviderTier::Community,
        requires_key: false,
        enabled_by_default: true,
        supports_image: true,
        supports_video: true,
        supports_text: true,
        supports_tts: true,
        supports_face_swap: false,
        notes: "Embedded catalog + 'Copy prompt and open'; no scraping/proxying/script injection.",
    },
    AiProviderDescriptor {
        id: "pollinations",
        name: "Pollinations (Anonymous Legacy)",
        tier: ProviderTier::Community,
        requires_key: false,
        enabled_by_default: true,
        supports_image: true,
        supports_video: false,
        supports_text: true,
        supports_tts: false,
        supports_face_swap: false,
        notes: "Anonymous legacy endpoints with health checks and exponential backoff.",
    },
    AiProviderDescriptor {
        id: "ai_horde",
        name: "AI Horde (Public / Owner Key)",
        tier: ProviderTier::Community,
        requires_key: false,
        enabled_by_default: true,
        supports_image: true,
        supports_video: false,
        supports_text: true,
        supports_tts: false,
        supports_face_swap: false,
        notes: "Public key 0000000000 or owner key; descriptive Client-Agent; nsfw=false, censor_nsfw=true.",
    },
    AiProviderDescriptor {
        id: "hf_spaces_gradio",
        name: "Hugging Face Spaces (Gradio)",
        tier: ProviderTier::Verified,
        requires_key: false,
        enabled_by_default: true,
        supports_image: true,
        supports_video: true,
        supports_text: true,
        supports_tts: true,
        supports_face_swap: true,
        notes: "Generic /gradio_api/info runner; ZeroGPU quota handling without auto-retry loops.",
    },
    AiProviderDescriptor {
        id: "system_tts",
        name: "System Text-to-Speech",
        tier: ProviderTier::Verified,
        requires_key: false,
        enabled_by_default: true,
        supports_image: false,
        supports_video: false,
        supports_text: false,
        supports_tts: true,
        supports_face_swap: false,
        notes: "Offline OS speech synthesis engine (English/Telugu when voice pack installed).",
    },
    AiProviderDescriptor {
        id: "local_engine",
        name: "On-Device LocalEngine",
        tier: ProviderTier::Verified,
        requires_key: false,
        enabled_by_default: false,
        supports_image: true,
        supports_video: false,
        supports_text: true,
        supports_tts: false,
        supports_face_swap: false,
        notes: "Models downloaded on demand only; documented in docs/MODELS.md.",
    },
    AiProviderDescriptor {
        id: "keyed_free_tiers",
        name: "Optional Keyed Free Tiers",
        tier: ProviderTier::Unverified,
        requires_key: true,
        enabled_by_default: false,
        supports_image: true,
        supports_video: true,
        supports_text: true,
        supports_tts: true,
        supports_face_swap: false,
        notes: "Off until user stores key in SecretStore (Android Keystore / desktop keychain).",
    },
];

/// Audited catalog of Perchance generator slugs (no scraping or script injection).
pub const PERCHANCE_SLUGS: &[(&str, &str)] = &[
    ("ai-text-to-image-generator", "Image"),
    ("ai-character-chat", "Chat"),
    ("ai-story-generator", "Writer"),
    ("ai-rpg", "Roleplay"),
    ("ai-photo-generator", "Photo"),
];

/// Unified gallery item metadata (no secrets ever stored).
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct GalleryItem {
    pub id: String,
    pub provider_id: String,
    pub prompt: String,
    pub tags: Vec<String>,
    pub favorite: bool,
    pub collection: Option<String>,
    pub ai_generated_note: bool,
}

impl GalleryItem {
    pub fn new(id: impl Into<String>, provider_id: impl Into<String>, prompt: impl Into<String>) -> Self {
        Self {
            id: id.into(),
            provider_id: provider_id.into(),
            prompt: prompt.into(),
            tags: Vec::new(),
            favorite: false,
            collection: None,
            ai_generated_note: true, // enabled by default per policy
        }
    }
}

/// Deterministic Prompt Lab expander supporting nested `{a|b|c}` brace choices
/// and integer ranges `{1-5}` using a SplitMix64 seeded PRNG.
pub fn expand_prompt_template(template: &str, seed: u64) -> Result<String, CoreError> {
    let mut state = seed.wrapping_add(0x9e37_79b9_7f4a_7c15);
    let mut next_u64 = || -> u64 {
        state = state.wrapping_add(0x9e37_79b9_7f4a_7c15);
        let mut z = state;
        z = (z ^ (z >> 30)).wrapping_mul(0xbf58_476d_1ce4_e5b9);
        z = (z ^ (z >> 27)).wrapping_mul(0x94d0_49bb_1331_11eb);
        z ^ (z >> 31)
    };

    let mut current = template.to_string();
    for _ in 0..64 {
        let Some(open_idx) = find_innermost_open_brace(&current) else {
            return Ok(current);
        };
        let Some(rel_close) = current[open_idx..].find('}') else {
            return Err(CoreError::InvalidInput("unclosed '{' in prompt template".to_string()));
        };
        let close_idx = open_idx + rel_close;
        let inner = &current[open_idx + 1..close_idx];
        let replacement = if let Some((a, b)) = parse_int_range(inner) {
            let span = (b - a + 1) as u64;
            let pick = a + (next_u64() % span) as i64;
            pick.to_string()
        } else {
            let choices: Vec<&str> = inner.split('|').collect();
            let idx = (next_u64() as usize) % choices.len().max(1);
            choices[idx].to_string()
        };
        current.replace_range(open_idx..=close_idx, &replacement);
    }
    Err(CoreError::InvalidInput("prompt template nesting depth exceeded".to_string()))
}

fn find_innermost_open_brace(s: &str) -> Option<usize> {
    let mut last_open = None;
    for (idx, ch) in s.char_indices() {
        if ch == '{' {
            last_open = Some(idx);
        } else if ch == '}' && last_open.is_some() {
            return last_open;
        }
    }
    last_open
}

fn parse_int_range(s: &str) -> Option<(i64, i64)> {
    if s.contains('|') {
        return None;
    }
    let (a_str, b_str) = s.split_once('-')?;
    let a = a_str.trim().parse::<i64>().ok()?;
    let b = b_str.trim().parse::<i64>().ok()?;
    if a <= b {
        Some((a, b))
    } else {
        None
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn prompt_lab_is_deterministic_and_handles_nesting_and_ranges() {
        let tpl = "a {red|blue {light|dark}} cat, {1-3} stars";
        let first = expand_prompt_template(tpl, 42).unwrap();
        let second = expand_prompt_template(tpl, 42).unwrap();
        assert_eq!(first, second);
        assert!(first.starts_with("a "));
        assert!(first.contains(" cat, "));
        assert!(first.ends_with(" stars"));
        assert!(!first.contains('{') && !first.contains('}'));
    }

    #[test]
    fn prompt_lab_rejects_unclosed_brace() {
        assert!(expand_prompt_template("hello {world", 1).is_err());
    }

    #[test]
    fn provider_registry_enforces_safe_defaults() {
        let horde = AI_PROVIDERS.iter().find(|p| p.id == "ai_horde").unwrap();
        assert!(!horde.requires_key);
        assert!(horde.notes.contains("nsfw=false"));
        let keyed = AI_PROVIDERS.iter().find(|p| p.id == "keyed_free_tiers").unwrap();
        assert!(!keyed.enabled_by_default);
        let item = GalleryItem::new("g1", "pollinations", "sunset");
        assert!(item.ai_generated_note);
    }
}
