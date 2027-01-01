//! Thin Android UniFFI adapter for Sark Tools (`app.sark.tools`).
//! Zero business logic lives in this crate; all functions forward to `sark_tools_core`.

pub use sark_tools_core::features::{
    calculators::{calculate_bmi, calculate_compound_interest, calculate_emi, solve_quadratic, EmiResult},
    datetime::{add_days, days_between, CivilDate},
    dev_tools::{base64_decode, base64_encode, convert_base, sha256_hex, url_encode},
    favorites::ToolPinState,
    text_tools::{from_roman, sort_and_dedupe_lines, text_stats, to_roman, TextStats},
    unit_converters::{convert_temperature, convert_unit, UnitCategory},
};
pub use sark_tools_core::registry::{all_categories, find_tool, tools_for_platform, TOOL_REGISTRY};
pub use sark_tools_native::{file_sha256, summarize_directory, DirectorySummary};

pub fn adapter_tool_count_android() -> usize {
    tools_for_platform(sark_tools_common::Platform::Android).len()
}
