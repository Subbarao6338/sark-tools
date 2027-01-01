# Task runner for Sark Tools & Sark System Tools

default: parity test

parity:
    python3 scripts/check_parity.py

test:
    cargo test --manifest-path rust/Cargo.toml --workspace
    cargo clippy --manifest-path rust/Cargo.toml --workspace --all-targets -- -D warnings

helper:
    cargo build --manifest-path rust/Cargo.toml -p sark_sys_helper --release

android-sys:
    ./gradlew :sys:assembleDebug :sys:lintDebug :sys:testDebugUnitTest
