//! `sark_tools_core`: wasm32-safe business logic and canonical tool registry
//! for Sark Tools (`app.sark.tools`).

pub mod common;
pub mod features;
pub mod registry;

pub use sark_tools_common::{
    AppFamily, CoreError, EventSink, Locale, Platform, PlatformMatrix, PlatformSupport,
    ToolDescriptor,
};
