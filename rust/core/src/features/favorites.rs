//! Core state management for Favorites, Quick Tiles, and Home Screen Shortcuts
//! (backs the long-press / context menu actions across all platforms).

use std::collections::BTreeSet;

/// Persistent user pin state managed in core.
#[derive(Debug, Clone, Default, PartialEq, Eq)]
pub struct ToolPinState {
    pub favorites: BTreeSet<String>,
    pub quick_tiles: BTreeSet<String>,
    pub home_shortcuts: BTreeSet<String>,
}

impl ToolPinState {
    pub fn toggle_favorite(&mut self, tool_id: &str) -> bool {
        toggle(&mut self.favorites, tool_id)
    }

    pub fn toggle_quick_tile(&mut self, tool_id: &str) -> bool {
        toggle(&mut self.quick_tiles, tool_id)
    }

    pub fn toggle_home_shortcut(&mut self, tool_id: &str) -> bool {
        toggle(&mut self.home_shortcuts, tool_id)
    }

    pub fn is_favorite(&self, tool_id: &str) -> bool {
        self.favorites.contains(tool_id)
    }

    pub fn is_quick_tile(&self, tool_id: &str) -> bool {
        self.quick_tiles.contains(tool_id)
    }

    pub fn is_home_shortcut(&self, tool_id: &str) -> bool {
        self.home_shortcuts.contains(tool_id)
    }
}

fn toggle(set: &mut BTreeSet<String>, id: &str) -> bool {
    if set.contains(id) {
        set.remove(id);
        false
    } else {
        set.insert(id.to_string());
        true
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn toggle_pins_add_and_remove() {
        let mut state = ToolPinState::default();
        assert!(state.toggle_favorite("unit_converter"));
        assert!(state.is_favorite("unit_converter"));
        assert!(!state.toggle_favorite("unit_converter"));
        assert!(!state.is_favorite("unit_converter"));

        assert!(state.toggle_quick_tile("flashlight"));
        assert!(state.toggle_home_shortcut("compass"));
        assert!(state.is_quick_tile("flashlight"));
        assert!(state.is_home_shortcut("compass"));
    }
}
