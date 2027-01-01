//! Ported pure wasm32-safe algorithms and utilities reconciled from the 17 legacy folders:
//! - `legacy/algo` (Aho-Corasick multi-pattern search)
//! - `legacy/csv` (RFC 4180 CSV writer)
//! - `legacy/svg` (lightweight SVG header/dimension parser)
//! - `legacy/epic-tools` (IPv4 subnet/CIDR, HMAC-SHA256, JWT decode, password entropy, cron check, markdown table)
//! - `legacy/omni-toolbox` (BMR Mifflin-St Jeor, discount, fuel cost)

use std::collections::{BTreeMap, VecDeque};

use sark_tools_common::CoreError;

use super::dev_tools::{base64_decode, sha256_hex};

/// A match returned by [`aho_corasick_search`].
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct PatternMatch {
    pub pattern_index: usize,
    pub start: usize,
    pub end: usize,
}

#[derive(Default)]
struct TrieNode {
    next: BTreeMap<char, usize>,
    fail: usize,
    outputs: Vec<(usize, usize)>, // (pattern_index, char_len)
}

/// Multi-pattern substring search (ported from `legacy/algo/AhoCorasick.java`).
pub fn aho_corasick_search(text: &str, patterns: &[&str]) -> Vec<PatternMatch> {
    let mut nodes = vec![TrieNode::default()];
    for (idx, pat) in patterns.iter().enumerate() {
        if pat.is_empty() {
            continue;
        }
        let mut curr = 0;
        let mut char_len = 0;
        for ch in pat.chars() {
            char_len += 1;
            let next_id = if let Some(&id) = nodes[curr].next.get(&ch) {
                id
            } else {
                let id = nodes.len();
                nodes.push(TrieNode::default());
                nodes[curr].next.insert(ch, id);
                id
            };
            curr = next_id;
        }
        nodes[curr].outputs.push((idx, char_len));
    }

    let mut queue = VecDeque::new();
    let root_children: Vec<usize> = nodes[0].next.values().copied().collect();
    for child in root_children {
        nodes[child].fail = 0;
        queue.push_back(child);
    }

    while let Some(v) = queue.pop_front() {
        let edges: Vec<(char, usize)> = nodes[v].next.iter().map(|(&c, &u)| (c, u)).collect();
        for (ch, u) in edges {
            let mut f = nodes[v].fail;
            while f != 0 && !nodes[f].next.contains_key(&ch) {
                f = nodes[f].fail;
            }
            let fail_target = nodes[f].next.get(&ch).copied().unwrap_or(0);
            nodes[u].fail = fail_target;
            let inherited = nodes[fail_target].outputs.clone();
            nodes[u].outputs.extend(inherited);
            queue.push_back(u);
        }
    }

    let chars: Vec<char> = text.chars().collect();
    let mut matches = Vec::new();
    let mut state = 0;
    for (pos, &ch) in chars.iter().enumerate() {
        while state != 0 && !nodes[state].next.contains_key(&ch) {
            state = nodes[state].fail;
        }
        if let Some(&next) = nodes[state].next.get(&ch) {
            state = next;
        }
        for &(pattern_index, char_len) in &nodes[state].outputs {
            let end = pos + 1;
            let start = end - char_len;
            matches.push(PatternMatch {
                pattern_index,
                start,
                end,
            });
        }
    }
    matches
}

/// Escape and serialize rows as RFC 4180 CSV (ported from `legacy/csv/CsvWriter.java`).
pub fn write_csv<S: AsRef<str>>(rows: &[&[S]]) -> String {
    let mut out = String::new();
    for (r_idx, row) in rows.iter().enumerate() {
        if r_idx > 0 {
            out.push('\n');
        }
        for (c_idx, field) in row.iter().enumerate() {
            if c_idx > 0 {
                out.push(',');
            }
            let s = field.as_ref();
            if s.contains([',', '"', '\n', '\r']) {
                out.push('"');
                for ch in s.chars() {
                    if ch == '"' {
                        out.push('"');
                    }
                    out.push(ch);
                }
                out.push('"');
            } else {
                out.push_str(s);
            }
        }
    }
    out
}

/// Lightweight SVG metadata parsed from root `<svg>` element (from `legacy/svg`).
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct SvgInfo {
    pub has_svg_root: bool,
    pub width: Option<String>,
    pub height: Option<String>,
    pub view_box: Option<String>,
}

pub fn parse_svg_info(xml: &str) -> Result<SvgInfo, CoreError> {
    let start = xml
        .find("<svg")
        .ok_or_else(|| CoreError::InvalidInput("missing <svg root element".to_string()))?;
    let rest = &xml[start..];
    let tag_end = rest
        .find('>')
        .ok_or_else(|| CoreError::InvalidInput("unclosed <svg tag".to_string()))?;
    let tag = &rest[..tag_end];
    Ok(SvgInfo {
        has_svg_root: true,
        width: extract_xml_attr(tag, "width"),
        height: extract_xml_attr(tag, "height"),
        view_box: extract_xml_attr(tag, "viewBox"),
    })
}

fn extract_xml_attr(tag: &str, name: &str) -> Option<String> {
    let needle = format!("{name}=\"");
    let pos = tag.find(&needle)?;
    let val_start = pos + needle.len();
    let end = tag[val_start..].find('"')?;
    Some(tag[val_start..val_start + end].to_string())
}

/// IPv4 subnet summary (from `legacy/epic-tools/subtools/SubnetCalc.jsx`).
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct SubnetInfo {
    pub network: String,
    pub broadcast: String,
    pub netmask: String,
    pub first_host: String,
    pub last_host: String,
    pub usable_hosts: u32,
}

pub fn calculate_ipv4_subnet(cidr: &str) -> Result<SubnetInfo, CoreError> {
    let (ip_str, prefix_str) = cidr
        .trim()
        .split_once('/')
        .ok_or_else(|| CoreError::InvalidInput("expected IPv4 CIDR like 192.168.1.0/24".to_string()))?;
    let prefix: u32 = prefix_str
        .parse()
        .map_err(|_| CoreError::InvalidInput("invalid CIDR prefix".to_string()))?;
    if prefix > 32 {
        return Err(CoreError::InvalidInput("CIDR prefix must be 0..=32".to_string()));
    }
    let ip = parse_ipv4(ip_str)?;
    let mask = if prefix == 0 {
        0u32
    } else {
        (!0u32) << (32 - prefix)
    };
    let network = ip & mask;
    let broadcast = network | !mask;
    let (first_host, last_host, usable_hosts) = if prefix >= 31 {
        let count = if prefix == 32 { 1 } else { 2 };
        (network, broadcast, count)
    } else {
        (network + 1, broadcast - 1, broadcast - network - 1)
    };
    Ok(SubnetInfo {
        network: format_ipv4(network),
        broadcast: format_ipv4(broadcast),
        netmask: format_ipv4(mask),
        first_host: format_ipv4(first_host),
        last_host: format_ipv4(last_host),
        usable_hosts,
    })
}

fn parse_ipv4(s: &str) -> Result<u32, CoreError> {
    let parts: Vec<&str> = s.split('.').collect();
    if parts.len() != 4 {
        return Err(CoreError::InvalidInput(format!("invalid IPv4 address: {s}")));
    }
    let mut out = 0u32;
    for part in parts {
        let octet: u8 = part
            .parse()
            .map_err(|_| CoreError::InvalidInput(format!("invalid IPv4 octet: {part}")))?;
        out = (out << 8) | u32::from(octet);
    }
    Ok(out)
}

fn format_ipv4(addr: u32) -> String {
    format!(
        "{}.{}.{}.{}",
        (addr >> 24) & 0xff,
        (addr >> 16) & 0xff,
        (addr >> 8) & 0xff,
        addr & 0xff
    )
}

/// Pure RFC 2104 HMAC-SHA256 returning lowercase hex (from `legacy/epic-tools/subtools/HashHmac.jsx`).
pub fn hmac_sha256_hex(key: &[u8], message: &[u8]) -> String {
    const BLOCK_SIZE: usize = 64;
    let mut key_block = [0u8; BLOCK_SIZE];
    if key.len() > BLOCK_SIZE {
        let hashed = hex_to_bytes(&sha256_hex(key));
        key_block[..hashed.len()].copy_from_slice(&hashed);
    } else {
        key_block[..key.len()].copy_from_slice(key);
    }
    let mut inner = Vec::with_capacity(BLOCK_SIZE + message.len());
    let mut outer = Vec::with_capacity(BLOCK_SIZE + 32);
    for b in key_block {
        inner.push(b ^ 0x36);
        outer.push(b ^ 0x5c);
    }
    inner.extend_from_slice(message);
    let inner_digest = hex_to_bytes(&sha256_hex(&inner));
    outer.extend_from_slice(&inner_digest);
    sha256_hex(&outer)
}

fn hex_to_bytes(hex: &str) -> Vec<u8> {
    let bytes = hex.as_bytes();
    let mut out = Vec::with_capacity(bytes.len() / 2);
    for pair in bytes.as_chunks::<2>().0 {
        let hi = (pair[0] as char).to_digit(16).unwrap_or(0) as u8;
        let lo = (pair[1] as char).to_digit(16).unwrap_or(0) as u8;
        out.push((hi << 4) | lo);
    }
    out
}

/// Decoded JWT header & payload JSON strings (no signature verification, from `JwtDebugger.jsx`).
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct DecodedJwt {
    pub header_json: String,
    pub payload_json: String,
}

pub fn decode_jwt_parts(token: &str) -> Result<DecodedJwt, CoreError> {
    let parts: Vec<&str> = token.trim().split('.').collect();
    if parts.len() != 3 {
        return Err(CoreError::InvalidInput("JWT must have 3 dot-separated segments".to_string()));
    }
    let header = decode_base64url(parts[0])?;
    let payload = decode_base64url(parts[1])?;
    let header_json = String::from_utf8(header)
        .map_err(|_| CoreError::InvalidInput("JWT header is not valid UTF-8".to_string()))?;
    let payload_json = String::from_utf8(payload)
        .map_err(|_| CoreError::InvalidInput("JWT payload is not valid UTF-8".to_string()))?;
    Ok(DecodedJwt {
        header_json,
        payload_json,
    })
}

fn decode_base64url(input: &str) -> Result<Vec<u8>, CoreError> {
    let mut std_b64 = input.replace('-', "+").replace('_', "/");
    while !std_b64.len().is_multiple_of(4) {
        std_b64.push('=');
    }
    base64_decode(&std_b64)
}

/// Estimate password entropy in bits and return rating (`weak`/`fair`/`strong`/`very_strong`).
pub fn audit_password(password: &str) -> (f64, &'static str) {
    if password.is_empty() {
        return (0.0, "weak");
    }
    let has_lower = password.chars().any(|c| c.is_ascii_lowercase());
    let has_upper = password.chars().any(|c| c.is_ascii_uppercase());
    let has_digit = password.chars().any(|c| c.is_ascii_digit());
    let has_symbol = password.chars().any(|c| !c.is_ascii_alphanumeric());

    let mut pool = 0u32;
    if has_lower {
        pool += 26;
    }
    if has_upper {
        pool += 26;
    }
    if has_digit {
        pool += 10;
    }
    if has_symbol {
        pool += 33;
    }
    let entropy = (password.chars().count() as f64) * f64::from(pool.max(1)).log2();
    let rating = if entropy < 36.0 {
        "weak"
    } else if entropy < 60.0 {
        "fair"
    } else if entropy < 80.0 {
        "strong"
    } else {
        "very_strong"
    };
    (entropy, rating)
}

/// Validate a 5-field cron expression (`min hour dom month dow`) structurally.
pub fn validate_cron(expr: &str) -> Result<(), CoreError> {
    let fields: Vec<&str> = expr.split_whitespace().collect();
    if fields.len() != 5 {
        return Err(CoreError::InvalidInput("cron expression must have exactly 5 fields".to_string()));
    }
    let bounds = [(0u32, 59u32), (0, 23), (1, 31), (1, 12), (0, 7)];
    for (field, (min, max)) in fields.iter().zip(bounds) {
        if *field == "*" {
            continue;
        }
        for part in field.split(',') {
            let base = part.split('/').next().unwrap_or(part);
            if base == "*" {
                continue;
            }
            if let Some((a, b)) = base.split_once('-') {
                let start: u32 = a
                    .parse()
                    .map_err(|_| CoreError::InvalidInput(format!("invalid cron value: {a}")))?;
                let end: u32 = b
                    .parse()
                    .map_err(|_| CoreError::InvalidInput(format!("invalid cron value: {b}")))?;
                if start < min || end > max || start > end {
                    return Err(CoreError::InvalidInput(format!("cron range out of bounds: {part}")));
                }
            } else {
                let val: u32 = base
                    .parse()
                    .map_err(|_| CoreError::InvalidInput(format!("invalid cron value: {base}")))?;
                if val < min || val > max {
                    return Err(CoreError::InvalidInput(format!("cron value out of bounds: {val}")));
                }
            }
        }
    }
    Ok(())
}

/// Generate a Markdown table from headers and rows (from `legacy/epic-tools/subtools/MarkdownTable.jsx`).
pub fn render_markdown_table<S: AsRef<str>>(headers: &[S], rows: &[&[S]]) -> String {
    let mut lines = Vec::with_capacity(rows.len() + 2);
    let header_line = headers
        .iter()
        .map(|h| h.as_ref())
        .collect::<Vec<_>>()
        .join(" | ");
    let sep_line = headers.iter().map(|_| "---").collect::<Vec<_>>().join(" | ");
    lines.push(format!("| {header_line} |"));
    lines.push(format!("| {sep_line} |"));
    for row in rows {
        let cells = row.iter().map(|c| c.as_ref()).collect::<Vec<_>>().join(" | ");
        lines.push(format!("| {cells} |"));
    }
    lines.join("\n")
}

/// Mifflin-St Jeor BMR calculator (from `legacy/omni-toolbox/ui/screens/calculation/BmrCalculatorScreen.kt`).
pub fn calculate_bmr(weight_kg: f64, height_cm: f64, age_years: u32, is_male: bool) -> Result<f64, CoreError> {
    if weight_kg <= 0.0 || height_cm <= 0.0 || age_years == 0 {
        return Err(CoreError::InvalidInput("weight, height, and age must be positive".to_string()));
    }
    let offset = if is_male { 5.0 } else { -161.0 };
    Ok(10.0 * weight_kg + 6.25 * height_cm - 5.0 * f64::from(age_years) + offset)
}

/// Discount calculator returning `(discount_amount, final_price)`.
pub fn calculate_discount(price: f64, discount_percent: f64) -> Result<(f64, f64), CoreError> {
    if !price.is_finite() || price < 0.0 || !discount_percent.is_finite() || !(0.0..=100.0).contains(&discount_percent) {
        return Err(CoreError::InvalidInput("price must be >= 0 and discount in 0..=100".to_string()));
    }
    let savings = price * (discount_percent / 100.0);
    Ok((savings, price - savings))
}

/// Fuel cost calculator given distance (km), efficiency (km/L), and price per liter.
pub fn calculate_fuel_cost(distance_km: f64, km_per_liter: f64, price_per_liter: f64) -> Result<(f64, f64), CoreError> {
    if distance_km < 0.0 || km_per_liter <= 0.0 || price_per_liter < 0.0 {
        return Err(CoreError::InvalidInput("invalid fuel calculation inputs".to_string()));
    }
    let liters = distance_km / km_per_liter;
    Ok((liters, liters * price_per_liter))
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn aho_corasick_finds_overlapping_patterns() {
        let hits = aho_corasick_search("ababa", &["aba", "ba"]);
        assert!(hits.iter().any(|m| m.pattern_index == 0 && m.start == 0 && m.end == 3));
        assert!(hits.iter().any(|m| m.pattern_index == 1 && m.start == 1 && m.end == 3));
        assert!(hits.iter().any(|m| m.pattern_index == 0 && m.start == 2 && m.end == 5));
    }

    #[test]
    fn csv_writer_escapes_commas_and_quotes() {
        let rows: &[&[&str]] = &[&["name", "note"], &["Sark", "a, \"b\""]];
        assert_eq!(write_csv(rows), "name,note\nSark,\"a, \"\"b\"\"\"");
    }

    #[test]
    fn svg_parser_extracts_dimensions() {
        let info = parse_svg_info(r#"<svg width="24" height="24" viewBox="0 0 24 24"></svg>"#).unwrap();
        assert!(info.has_svg_root);
        assert_eq!(info.width.as_deref(), Some("24"));
        assert_eq!(info.view_box.as_deref(), Some("0 0 24 24"));
    }

    #[test]
    fn subnet_calculator_handles_slash_24() {
        let s = calculate_ipv4_subnet("192.168.1.42/24").unwrap();
        assert_eq!(s.network, "192.168.1.0");
        assert_eq!(s.broadcast, "192.168.1.255");
        assert_eq!(s.netmask, "255.255.255.0");
        assert_eq!(s.first_host, "192.168.1.1");
        assert_eq!(s.last_host, "192.168.1.254");
        assert_eq!(s.usable_hosts, 254);
    }

    #[test]
    fn hmac_sha256_matches_rfc4231_vector() {
        let mac = hmac_sha256_hex(b"key", b"The quick brown fox jumps over the lazy dog");
        assert_eq!(mac, "f7bc83f430538424b13298e6aa6fb143ef4d59a14946175997479dbc2d1a3cd8");
    }

    #[test]
    fn jwt_decoder_parses_header_and_payload() {
        let token = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjMifQ.sig";
        let jwt = decode_jwt_parts(token).unwrap();
        assert_eq!(jwt.header_json, r#"{"alg":"HS256"}"#);
        assert_eq!(jwt.payload_json, r#"{"sub":"123"}"#);
    }

    #[test]
    fn password_audit_and_cron_validator() {
        let (bits, rating) = audit_password("Sark!Tools#2027");
        assert!(bits > 80.0);
        assert_eq!(rating, "very_strong");
        assert!(validate_cron("0 9 * * 1-5").is_ok());
        assert!(validate_cron("99 * * * *").is_err());
    }

    #[test]
    fn markdown_table_bmr_discount_and_fuel() {
        let md = render_markdown_table(&["A", "B"], &[&["1", "2"]]);
        assert!(md.contains("| A | B |\n| --- | --- |\n| 1 | 2 |"));
        assert!((calculate_bmr(70.0, 175.0, 30, true).unwrap() - 1648.75).abs() < 1e-6);
        assert_eq!(calculate_discount(200.0, 25.0).unwrap(), (50.0, 150.0));
        assert_eq!(calculate_fuel_cost(100.0, 20.0, 100.0).unwrap(), (5.0, 500.0));
    }
}
