//! Canonical tool registry (single source of truth for Sark Tools across all 4 platforms).
//! Includes reconciled utilities from `com.toolbox` and all 17 archived `legacy/` folders.

use sark_tools_common::{
    AppFamily, Locale, Platform, PlatformMatrix, PlatformSupport, ToolDescriptor,
};

const ALL: PlatformMatrix = PlatformMatrix::ALL_SUPPORTED;

const ANDROID_HARDWARE_WEB_NA: PlatformMatrix = PlatformMatrix {
    android: PlatformSupport::Supported,
    windows: PlatformSupport::Limited("hardware sensor optional"),
    linux: PlatformSupport::Limited("hardware sensor optional"),
    web: PlatformSupport::NotApplicable("browser lacks raw hardware access"),
};

const ANDROID_TILE_LIMITED: PlatformMatrix = PlatformMatrix {
    android: PlatformSupport::Supported,
    windows: PlatformSupport::Limited("desktop launcher/pin equivalent"),
    linux: PlatformSupport::Limited("desktop launcher/pin equivalent"),
    web: PlatformSupport::NotApplicable("OS Quick Settings Tile only"),
};

const NATIVE_ONLY: PlatformMatrix = PlatformMatrix {
    android: PlatformSupport::Supported,
    windows: PlatformSupport::Supported,
    linux: PlatformSupport::Supported,
    web: PlatformSupport::NotApplicable("requires native OS APIs"),
};

const WEB_LIMITED_OFFLINE: PlatformMatrix = PlatformMatrix {
    android: PlatformSupport::Supported,
    windows: PlatformSupport::Supported,
    linux: PlatformSupport::Supported,
    web: PlatformSupport::Limited("browser sandbox / offline subset"),
};

/// Canonical registry entries for Sark Tools (`app.sark.tools`).
pub const TOOL_REGISTRY: &[ToolDescriptor] = &[
    // --- Unit Converters & Measurement ---
    ToolDescriptor {
        id: "unit_converter",
        category: "UnitConverters",
        family: AppFamily::Tools,
        title_en: "Unit Converter",
        title_te: "యూనిట్ కన్వర్టర్",
        instructions_en: "Select a category, enter a numeric value, and pick source and target units.",
        instructions_te: "వర్గాన్ని ఎంచుకుని, విలువను నమోదు చేసి, మూల మరియు లక్ష్య యూనిట్లను ఎంచుకోండి.",
        platforms: ALL,
        supports_quick_tile: true,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "temperature_converter",
        category: "UnitConverters",
        family: AppFamily::Tools,
        title_en: "Temperature Converter",
        title_te: "ఉష్ణోగ్రత కన్వర్టర్",
        instructions_en: "Convert accurately between Celsius, Fahrenheit, and Kelvin.",
        instructions_te: "సెల్సియస్, ఫారెన్‌హీట్ మరియు కెల్విన్ మధ్య ఖచ్చితంగా మార్చండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "storage_converter",
        category: "UnitConverters",
        family: AppFamily::Tools,
        title_en: "Data Storage Converter",
        title_te: "డేటా స్టోరేజ్ కన్వర్టర్",
        instructions_en: "Convert between SI decimal units (KB/MB/GB/TB) and IEC binary units (KiB/MiB/GiB/TiB).",
        instructions_te: "SI దశాంశ (KB/MB/GB/TB) మరియు IEC బైనరీ (KiB/MiB/GiB/TiB) యూనిట్ల మధ్య మార్చండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "currency_converter",
        category: "UnitConverters",
        family: AppFamily::Tools,
        title_en: "Currency Converter",
        title_te: "కరెన్సీ కన్వర్టర్",
        instructions_en: "Convert currencies using saved rates offline or refresh when online.",
        instructions_te: "సేవ్ చేసిన రేట్లతో ఆఫ్‌లైన్‌లో కరెన్సీలను మార్చండి.",
        platforms: WEB_LIMITED_OFFLINE,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    // --- Calculators & Finance / Health (com.toolbox, omni-toolbox, epic-tools) ---
    ToolDescriptor {
        id: "emi_calculator",
        category: "Calculators",
        family: AppFamily::Tools,
        title_en: "EMI / Loan Calculator",
        title_te: "EMI / రుణ క్యాలిక్యులేటర్",
        instructions_en: "Enter loan principal, annual interest rate, and tenure in months.",
        instructions_te: "రుణ మొత్తం, వార్షిక వడ్డీ రేటు మరియు నెలల వ్యవధిని నమోదు చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "compound_interest",
        category: "Calculators",
        family: AppFamily::Tools,
        title_en: "Compound Interest",
        title_te: "చక్రవడ్డీ క్యాలిక్యులేటర్",
        instructions_en: "Enter principal, annual rate, years, and compounding frequency per year.",
        instructions_te: "మూలధనం, వార్షిక రేటు, సంవత్సరాలు మరియు వడ్డీ కలిపే సంఖ్యను నమోదు చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "discount_calculator",
        category: "Calculators",
        family: AppFamily::Tools,
        title_en: "Discount Calculator",
        title_te: "తగ్గింపు క్యాలిక్యులేటర్",
        instructions_en: "Enter original price and discount percentage to compute savings and final price.",
        instructions_te: "ఆదా మరియు తుది ధరను కనుగొనడానికి ధర మరియు తగ్గింపు శాతాన్ని నమోదు చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "fuel_cost_calculator",
        category: "Calculators",
        family: AppFamily::Tools,
        title_en: "Fuel Cost Calculator",
        title_te: "ఇంధన ఖర్చు క్యాలిక్యులేటర్",
        instructions_en: "Enter distance (km), vehicle mileage (km/L), and fuel price per liter.",
        instructions_te: "దూరం (కి.మీ.), మైలేజీ మరియు లీటర్ ధరను నమోదు చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "bmi_calculator",
        category: "HealthFitness",
        family: AppFamily::Tools,
        title_en: "BMI Calculator",
        title_te: "BMI క్యాలిక్యులేటర్",
        instructions_en: "Enter weight in kilograms and height in centimeters to calculate BMI.",
        instructions_te: "BMI లెక్కించడానికి బరువు (కిలోలు) మరియు ఎత్తు (సెం.మీ.) నమోదు చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "bmr_calculator",
        category: "HealthFitness",
        family: AppFamily::Tools,
        title_en: "BMR & Calorie Calculator",
        title_te: "BMR & కేలరీ క్యాలిక్యులేటర్",
        instructions_en: "Compute Basal Metabolic Rate using the Mifflin-St Jeor equation.",
        instructions_te: "మిఫ్లిన్-సెయింట్ జియోర్ సూత్రంతో BMR ను లెక్కించండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "equation_solver",
        category: "Calculators",
        family: AppFamily::Tools,
        title_en: "Quadratic Equation Solver",
        title_te: "వర్గ సమీకరణ పరిష్కర్త",
        instructions_en: "Enter coefficients a, b, and c for ax² + bx + c = 0 to compute real roots.",
        instructions_te: "ax² + bx + c = 0 యొక్క వాస్తవ మూలాలను కనుగొనడానికి a, b, c గుణకాలను నమోదు చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    // --- Text, Data, CSV, SVG & Algorithms (algo, csv, svg, epic-tools) ---
    ToolDescriptor {
        id: "text_stats",
        category: "EverydayTools",
        family: AppFamily::Tools,
        title_en: "Text Statistics & Counter",
        title_te: "టెక్స్ట్ గణాంకాలు",
        instructions_en: "Paste text to inspect character, word, and line counts offline.",
        instructions_te: "అక్షరాలు, పదాలు మరియు లైన్ల సంఖ్యను చూడటానికి టెక్స్ట్ పేస్ట్ చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sort_dedupe_lines",
        category: "EverydayTools",
        family: AppFamily::Tools,
        title_en: "Sort & Dedupe Lines",
        title_te: "లైన్లను క్రమబద్ధీకరించండి & డూప్లికేట్లు తొలగించండి",
        instructions_en: "Paste multi-line text, then sort alphabetically and optionally remove duplicates.",
        instructions_te: "బహుళ-లైన్ టెక్స్ట్ పేస్ట్ చేసి, క్రమబద్ధీకరించి, డూప్లికేట్లను తొలగించండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "multi_pattern_search",
        category: "DevTools",
        family: AppFamily::Tools,
        title_en: "Multi-Pattern Search (Aho-Corasick)",
        title_te: "మల్టీ-ప్యాటర్న్ సెర్చ్",
        instructions_en: "Search text for multiple keywords simultaneously using the Aho-Corasick automaton.",
        instructions_te: "అహో-కోరాసిక్ అల్గారిథమ్‌తో ఒకేసారి అనేక పదాలను వెతకండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "csv_writer",
        category: "DataLab",
        family: AppFamily::Tools,
        title_en: "CSV Exporter & JSON/CSV",
        title_te: "CSV ఎక్స్‌పోర్టర్ & JSON/CSV",
        instructions_en: "Convert tabular rows or JSON arrays into RFC 4180 escaped CSV offline.",
        instructions_te: "టేబుల్ డేటాను సురక్షితమైన RFC 4180 CSV గా మార్చండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "markdown_table",
        category: "DocTools",
        family: AppFamily::Tools,
        title_en: "Markdown Table Generator",
        title_te: "మార్క్‌డౌన్ టేబుల్ జనరేటర్",
        instructions_en: "Build clean GitHub-Flavored Markdown tables from headers and rows.",
        instructions_te: "హెడర్లు మరియు అడ్డు వరుసల నుండి మార్క్‌డౌన్ టేబుల్ తయారు చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "svg_inspector",
        category: "ImageTools",
        family: AppFamily::Tools,
        title_en: "SVG Inspector & Parser",
        title_te: "SVG ఇన్‌స్పెక్టర్",
        instructions_en: "Parse SVG XML to validate root tags and extract width, height, and viewBox.",
        instructions_te: "SVG ఫైల్‌లోని width, height మరియు viewBox వివరాలను తనిఖీ చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "roman_numerals",
        category: "UnitConverters",
        family: AppFamily::Tools,
        title_en: "Roman Numerals",
        title_te: "రోమన్ సంఖ్యలు",
        instructions_en: "Convert integers (1–3999) to canonical Roman numerals and back.",
        instructions_te: "1–3999 సంఖ్యలను రోమన్ సంఖ్యలుగా మరియు తిరిగి మార్చండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    // --- Dev, Network, Security & Programming Tools (epic-tools, com.toolbox) ---
    ToolDescriptor {
        id: "base64",
        category: "DevTools",
        family: AppFamily::Tools,
        title_en: "Base64 Encode / Decode",
        title_te: "Base64 ఎన్‌కోడ్ / డీకోడ్",
        instructions_en: "Encode UTF-8 text to Base64 or decode valid Base64 strings offline.",
        instructions_te: "టెక్స్ట్‌ను Base64 కు ఎన్‌కోడ్ చేయండి లేదా డీకోడ్ చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "url_encoder",
        category: "DevTools",
        family: AppFamily::Tools,
        title_en: "URL Encoder",
        title_te: "URL ఎన్‌కోడర్",
        instructions_en: "Percent-encode reserved URL characters safely according to RFC 3986.",
        instructions_te: "RFC 3986 ప్రకారం URL అక్షరాలను సురక్షితంగా ఎన్‌కోడ్ చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "jwt_debugger",
        category: "DevTools",
        family: AppFamily::Tools,
        title_en: "JWT Decoder",
        title_te: "JWT డీకోడర్",
        instructions_en: "Decode Base64URL JWT header and payload segments locally with zero network transmission.",
        instructions_te: "నెట్‌వర్క్ లేకుండా JWT హెడర్ మరియు పేలోడ్‌ను డీకోడ్ చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "cron_parser",
        category: "DevTools",
        family: AppFamily::Tools,
        title_en: "Cron Expression Validator",
        title_te: "క్రాన్ ఎక్స్‌ప్రెషన్ వాలిడేటర్",
        instructions_en: "Validate 5-field cron schedules (minute, hour, day, month, weekday).",
        instructions_te: "5-ఫీల్డ్ క్రాన్ షెడ్యూల్‌ను తనిఖీ చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "subnet_calculator",
        category: "NetworkTools",
        family: AppFamily::Tools,
        title_en: "IPv4 Subnet / CIDR Calculator",
        title_te: "IPv4 సబ్‌నెట్ క్యాలిక్యులేటర్",
        instructions_en: "Compute network, broadcast, netmask, host range, and usable count from CIDR.",
        instructions_te: "CIDR నుండి నెట్‌వర్క్, బ్రాడ్‌కాస్ట్ మరియు హోస్ట్ పరిధిని కనుగొనండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "number_base",
        category: "ProgrammingTools",
        family: AppFamily::Tools,
        title_en: "Number Base Converter",
        title_te: "సంఖ్య బేస్ కన్వర్టర్",
        instructions_en: "Convert integers between any radix from base 2 through base 36.",
        instructions_te: "బేస్ 2 నుండి బేస్ 36 వరకు సంఖ్యలను మార్చండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sha256_hash",
        category: "SecurityPrivacy",
        family: AppFamily::Tools,
        title_en: "SHA-256 Hash / Checksum",
        title_te: "SHA-256 హాష్ / చెక్‌సమ్",
        instructions_en: "Compute offline FIPS 180-4 SHA-256 digests for text or files.",
        instructions_te: "టెక్స్ట్ లేదా ఫైళ్ల కోసం ఆఫ్‌లైన్ SHA-256 హాష్‌ను లెక్కించండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "hmac_sha256",
        category: "SecurityPrivacy",
        family: AppFamily::Tools,
        title_en: "HMAC-SHA256 Signer",
        title_te: "HMAC-SHA256 సైనర్",
        instructions_en: "Compute RFC 2104 HMAC-SHA256 message authentication codes offline.",
        instructions_te: "ఆఫ్‌లైన్‌లో HMAC-SHA256 కోడ్‌లను లెక్కించండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "password_audit",
        category: "SecurityPrivacy",
        family: AppFamily::Tools,
        title_en: "Password Entropy Audit",
        title_te: "పాస్‌వర్డ్ బలం తనిఖీ",
        instructions_en: "Estimate password entropy in bits locally without storing or sending the input.",
        instructions_te: "ఇన్‌పుట్ సేవ్ చేయకుండా పాస్‌వర్డ్ ఎంట్రోపీని లెక్కించండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    // --- Date & Time ---
    ToolDescriptor {
        id: "date_calculator",
        category: "DateTime",
        family: AppFamily::Tools,
        title_en: "Date Calculator",
        title_te: "తేదీ క్యాలిక్యులేటర్",
        instructions_en: "Calculate exact day differences or add/subtract days across leap years.",
        instructions_te: "తేదీల మధ్య ఖచ్చితమైన రోజులను లెక్కించండి లేదా రోజులను కలపండి/తీసివేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "pomodoro_timer",
        category: "DateTime",
        family: AppFamily::Tools,
        title_en: "Pomodoro & Focus Timer",
        title_te: "పోమోడోరో ఫోకస్ టైమర్",
        instructions_en: "Structured focus and break intervals with optional notifications.",
        instructions_te: "నోటిఫికేషన్లతో ఫోకస్ మరియు విరామ టైమర్.",
        platforms: ALL,
        supports_quick_tile: true,
        supports_home_shortcut: true,
    },
    // --- Audio, Astronomy, Everyday & Quick Tiles (omni-toolbox, toolkit, gsl, essentials) ---
    ToolDescriptor {
        id: "flashlight",
        category: "EverydayTools",
        family: AppFamily::Tools,
        title_en: "Flashlight",
        title_te: "ఫ్లాష్‌లైట్",
        instructions_en: "Toggle camera torch on Android; screen illumination fallback on desktop.",
        instructions_te: "ఆండ్రాయిడ్‌లో టార్చ్‌ను ఆన్/ఆఫ్ చేయండి.",
        platforms: ANDROID_HARDWARE_WEB_NA,
        supports_quick_tile: true,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "compass",
        category: "Sensors",
        family: AppFamily::Tools,
        title_en: "Compass",
        title_te: "దిక్సూచి",
        instructions_en: "Hold device flat and calibrate in a figure-8 motion if reading drifts.",
        instructions_te: "పరికరాన్ని సమతలంగా పట్టుకుని ఖచ్చితమైన దిశను చూడండి.",
        platforms: ANDROID_HARDWARE_WEB_NA,
        supports_quick_tile: true,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "white_noise_binaural",
        category: "AudioTools",
        family: AppFamily::Tools,
        title_en: "White Noise & Binaural Beats",
        title_te: "వైట్ నాయిస్ & బైనారల్ బీట్స్",
        instructions_en: "Play synthesized ambient noise and focus audio loops offline.",
        instructions_te: "ఆఫ్‌లైన్‌లో ప్రశాంతమైన ఆడియో లూప్‌లను ప్లే చేయండి.",
        platforms: ALL,
        supports_quick_tile: true,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "metronome",
        category: "AudioTools",
        family: AppFamily::Tools,
        title_en: "Metronome & Pitch Tuner",
        title_te: "మెట్రోనోమ్ & ట్యూనర్",
        instructions_en: "Keep steady BPM tempo or tune instruments using microphone input.",
        instructions_te: "స్థిరమైన టెంపోను ఉంచండి లేదా వాయిద్యాలను ట్యూన్ చేయండి.",
        platforms: WEB_LIMITED_OFFLINE,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "moon_phase_panchangam",
        category: "Education",
        family: AppFamily::Tools,
        title_en: "Moon Phase & Panchangam",
        title_te: "చంద్ర దశ & పంచాంగం",
        instructions_en: "View lunar illumination phases and basic panchangam calculations offline.",
        instructions_te: "చంద్ర దశలు మరియు ప్రాథమిక పంచాంగం గణనలను చూడండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "quick_tiles_suite",
        category: "AppTools",
        family: AppFamily::Tools,
        title_en: "Quick Settings Tiles Suite",
        title_te: "క్విక్ సెట్టింగ్స్ టైల్స్",
        instructions_en: "Pin Caffeine, Coin Flip, Dice Roll, Counter, Breathing, Compass, Level, and Lux Meter tiles.",
        instructions_te: "కఫైన్, కాయిన్ ఫ్లిప్, డైస్ రోల్, కౌంటర్ మరియు సెన్సార్ టైల్స్‌ను పిన్ చేయండి.",
        platforms: ANDROID_TILE_LIMITED,
        supports_quick_tile: true,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "translation_overlay",
        category: "Utilities",
        family: AppFamily::Tools,
        title_en: "In-App Translation Helper",
        title_te: "యాప్ అనువాద సహాయకుడు",
        instructions_en: "Offline English and Telugu UI translation support across tools.",
        instructions_te: "అన్ని టూల్స్‌లో ఇంగ్లీష్ మరియు తెలుగు అనువాద మద్దతు.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: false,
    },
    ToolDescriptor {
        id: "storage_analyzer",
        category: "FilesTools",
        family: AppFamily::Tools,
        title_en: "Storage Analyzer",
        title_te: "స్టోరేజ్ విశ్లేషకుడు",
        instructions_en: "Select a folder via the system picker to inspect file sizes and types.",
        instructions_te: "ఫైల్ పరిమాణాలను చూడటానికి సిస్టమ్ పికర్ ద్వారా ఫోల్డర్ ఎంచుకోండి.",
        platforms: NATIVE_ONLY,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "daily_tools_hub",
        category: "WebTools",
        family: AppFamily::Tools,
        title_en: "Daily Tools & Epic Web Hub",
        title_te: "డైలీ టూల్స్ & వెబ్ హబ్",
        instructions_en: "Access consolidated web/doc/notion/bookmarklet helpers from DailyTools and epic-tools.",
        instructions_te: "DailyTools మరియు epic-tools నుండి ఏకీకృత వెబ్/డాక్ టూల్స్‌ను ఉపయోగించండి.",
        platforms: WEB_LIMITED_OFFLINE,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    // --- Phase B: Epic Toolbox & Bookmarks Manager ---
    ToolDescriptor {
        id: "bookmarks_manager",
        category: "WebTools",
        family: AppFamily::Tools,
        title_en: "Bookmarks Manager",
        title_te: "బుక్‌మార్క్‌ల మేనేజర్",
        instructions_en: "Organize 392+ imported bookmarks by category, pins, search, multi-URL entries, and T/E/B tags. Export JSON or Netscape HTML.",
        instructions_te: "వర్గాలు, పిన్‌లు మరియు శోధనతో బుక్‌మార్క్‌లను నిర్వహించండి. JSON లేదా HTML గా ఎగుమతి చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "data_anomaly_stats",
        category: "DataLab",
        family: AppFamily::Tools,
        title_en: "Statistics & Anomaly Detector",
        title_te: "గణాంకాలు & వైపరీత్య గుర్తింపు",
        instructions_en: "Compute mean, median, stddev, min/max, and z-score outlier indices offline.",
        instructions_te: "సగటు, మధ్యగతం, ప్రామాణిక విచలనం మరియు అవుట్‌లైయర్‌లను ఆఫ్‌లైన్‌లో లెక్కించండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "image_edit_lab",
        category: "ImageTools",
        family: AppFamily::Tools,
        title_en: "Image Privacy / Edit Lab",
        title_te: "చిత్ర ఎడిట్ ల్యాబ్",
        instructions_en: "Adjust brightness, contrast, saturation, hue, and blur locally with one-tap reset.",
        instructions_te: "ప్రకాశం, కాంట్రాస్ట్, సాచురేషన్, హ్యూ మరియు బ్లర్‌ను స్థానికంగా సర్దుబాటు చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "sql_formatter",
        category: "DevTools",
        family: AppFamily::Tools,
        title_en: "SQL / KQL Formatter",
        title_te: "SQL / KQL ఫార్మాటర్",
        instructions_en: "Uppercase SQL/KQL keywords and break major clauses onto clean lines offline.",
        instructions_te: "SQL/KQL కీవర్డ్‌లను క్యాపిటలైజ్ చేసి శుభ్రంగా ఫార్మాట్ చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    // --- Phase C: AI Studio & AI Hub ---
    ToolDescriptor {
        id: "ai_studio",
        category: "AiTools",
        family: AppFamily::Tools,
        title_en: "AI Studio (Free Providers)",
        title_te: "AI స్టూడియో",
        instructions_en: "Generate images, text, video, and TTS via Perchance, Pollinations, AI Horde (nsfw=false), HF Spaces, or LocalEngine with one-time consent.",
        instructions_te: "ఉచిత ప్రొవైడర్లతో చిత్రాలు, టెక్స్ట్ మరియు ఆడియోను రూపొందించండి.",
        platforms: WEB_LIMITED_OFFLINE,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "ai_hub_chat",
        category: "AiTools",
        family: AppFamily::Tools,
        title_en: "AI Hub (Chat Sessions)",
        title_te: "AI హబ్ చాట్",
        instructions_en: "Persistent embedded chat sessions with split panes on tablets/desktop, prompt relay, and handoff-only Google sign-in.",
        instructions_te: "నిరంతర చాట్ సెషన్‌లు మరియు ప్రాంప్ట్ రిలేతో AI హబ్.",
        platforms: WEB_LIMITED_OFFLINE,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "ai_prompt_lab",
        category: "AiTools",
        family: AppFamily::Tools,
        title_en: "Prompt Lab",
        title_te: "ప్రాంప్ట్ ల్యాబ్",
        instructions_en: "Expand nested {a|b|c} choices and {1-5} numeric ranges deterministically with seeds.",
        instructions_te: "సీడ్‌లతో {a|b|c} ఎంపికలు మరియు {1-5} పరిధులను విస్తరించండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "ai_gallery_export",
        category: "AiTools",
        family: AppFamily::Tools,
        title_en: "AI Unified Gallery & Export",
        title_te: "AI గ్యాలరీ & ఎగుమతి",
        instructions_en: "Search, filter, tag, compare, and export generated outputs with AI metadata note enabled by default (toggleable).",
        instructions_te: "AI రూపొందించిన ఫలితాలను ట్యాగ్ చేసి, పోల్చి, ఎగుమతి చేయండి.",
        platforms: ALL,
        supports_quick_tile: false,
        supports_home_shortcut: true,
    },
    ToolDescriptor {
        id: "ai_face_swap",
        category: "AiTools",
        family: AppFamily::Tools,
        title_en: "Face Swap (Spaces / Consent)",
        title_te: "ఫేస్ స్వాప్",
        instructions_en: "Uses verified Spaces/embedded sites with one-time consent, default AI metadata note, and strict safety filters.",
        instructions_te: "ఒకసారి సమ్మతి మరియు భద్రతా ఫిల్టర్లతో ఫేస్ స్వాప్.",
        platforms: WEB_LIMITED_OFFLINE,
        supports_quick_tile: false,
        supports_home_shortcut: false,
    },
];

pub fn find_tool(id: &str) -> Option<&'static ToolDescriptor> {
    TOOL_REGISTRY.iter().find(|t| t.id == id)
}

pub fn tools_for_platform(platform: Platform) -> Vec<&'static ToolDescriptor> {
    TOOL_REGISTRY
        .iter()
        .filter(|t| t.platforms.for_platform(platform).is_available())
        .collect()
}

pub fn all_categories() -> Vec<&'static str> {
    let mut seen = std::collections::HashSet::new();
    let mut cats = Vec::new();
    for tool in TOOL_REGISTRY {
        if seen.insert(tool.category) {
            cats.push(tool.category);
        }
    }
    cats
}

pub fn tools_by_category(category: &str) -> Vec<&'static ToolDescriptor> {
    TOOL_REGISTRY
        .iter()
        .filter(|t| t.category.eq_ignore_ascii_case(category.trim()))
        .collect()
}

pub fn search_tools(query: &str, locale: Locale) -> Vec<&'static ToolDescriptor> {
    let q = query.trim().to_lowercase();
    if q.is_empty() {
        return TOOL_REGISTRY.iter().collect();
    }
    TOOL_REGISTRY
        .iter()
        .filter(|t| {
            t.id.to_lowercase().contains(&q)
                || t.category.to_lowercase().contains(&q)
                || t.title(locale).to_lowercase().contains(&q)
                || t.instructions(locale).to_lowercase().contains(&q)
        })
        .collect()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn registry_has_unique_ids_and_bilingual_labels() {
        let mut ids = std::collections::HashSet::new();
        for tool in TOOL_REGISTRY {
            assert!(ids.insert(tool.id), "duplicate tool id: {}", tool.id);
            assert!(!tool.title_en.is_empty());
            assert!(!tool.title_te.is_empty());
            assert!(!tool.instructions_en.is_empty());
            assert!(!tool.instructions_te.is_empty());
            assert_eq!(tool.family, AppFamily::Tools);
        }
    }

    #[test]
    fn categories_are_consolidated_and_searchable() {
        let cats = all_categories();
        assert!(!cats.contains(&"Converters"));
        assert!(cats.contains(&"UnitConverters"));
        let converters = tools_by_category("UnitConverters");
        assert!(converters.iter().any(|t| t.id == "roman_numerals"));
        assert!(converters.iter().any(|t| t.id == "unit_converter"));
        let matches = search_tools("subnet", Locale::En);
        assert!(matches.iter().any(|t| t.id == "subnet_calculator"));
        assert_eq!(search_tools("   ", Locale::En).len(), TOOL_REGISTRY.len());
    }

    #[test]
    fn web_excludes_native_only_and_hardware_tools() {
        let web_tools = tools_for_platform(Platform::Web);
        assert!(web_tools.iter().any(|t| t.id == "multi_pattern_search"));
        assert!(web_tools.iter().any(|t| t.id == "subnet_calculator"));
        assert!(!web_tools.iter().any(|t| t.id == "storage_analyzer"));
        assert!(!web_tools.iter().any(|t| t.id == "flashlight"));
    }
}
