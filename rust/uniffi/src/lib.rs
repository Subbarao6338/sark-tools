//! Thin Android UniFFI adapter for Sark Tools (`app.sark.tools`).
//! Zero business logic lives in this crate; all functions forward to `sark_tools_core`.

pub use sark_tools_core::features::{
    ai_studio::{
        expand_prompt_template, AiProviderDescriptor, GalleryItem, ProviderTier, StudioMode,
        AI_PROVIDERS, PERCHANCE_SLUGS,
    },
    algo::{
        aho_corasick_search, audit_password, calculate_bmr, calculate_discount,
        calculate_fuel_cost, calculate_ipv4_subnet, decode_jwt_parts, hmac_sha256_hex,
        parse_svg_info, render_markdown_table, validate_cron, write_csv, DecodedJwt,
        PatternMatch, SubnetInfo, SvgInfo,
    },
    calculators::{
        calculate_bmi, calculate_compound_interest, calculate_emi, solve_quadratic, EmiResult,
    },
    datetime::{add_days, days_between, CivilDate},
    dev_tools::{base64_decode, base64_encode, convert_base, sha256_hex, url_encode},
    favorites::ToolPinState,
    phase_b::{
        analyze_numeric_series, export_bookmarks_netscape_html, format_sql, lunar_phase,
        search_bookmarks, BookmarkClass, BookmarkEntry, DataSummary, ImageAdjustments,
        LunarPhaseInfo,
    },
    text_tools::{from_roman, sort_and_dedupe_lines, text_stats, to_roman, TextStats},
    unit_converters::{convert_temperature, convert_unit, UnitCategory},
};
pub use sark_tools_core::registry::{all_categories, find_tool, tools_for_platform, TOOL_REGISTRY};
pub use sark_tools_native::{file_sha256, summarize_directory, DirectorySummary};

pub fn adapter_tool_count_android() -> usize {
    tools_for_platform(sark_tools_common::Platform::Android).len()
}
