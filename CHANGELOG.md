# Changelog

All notable changes to **TNT Grenade** will be documented in this file.
This project follows [Conventional Commits](docs/GIT_CONVENTIONS.md) and [Semantic Versioning](https://semver.org/).

## [0.2.0] - 2026-11-29

### Added
- **Live In-Game Configuration (`config/tnt_grenade.json`)**: Zero-restart JSON persistence with automatic min/max sanitization.
- **Native Settings Screen (`K` keybind)**: 2×2 ON/OFF toggles (`Air Throw`, `Sneak Throw`, `Keybind (R)`, `Consume TNT`) and validated `[min..max]` text input boxes (`Fuse Ticks`, `Cooldown Ticks`, `Throw Speed`, `Upward Arc`, `Momentum Transfer`) with live seconds/percentage hints and `Reset Defaults` / `Cancel` / `Save & Done`.
- **Optional Mod Menu Integration**: Registers a standard `modmenu` entrypoint (`compileOnly`) so TNT Grenade appears with a Configure button alongside other mods when Mod Menu is installed, without requiring Mod Menu at runtime.
- **`R` Throw Keybind + C2S Networking**: Press `R` while holding TNT in main hand or offhand to throw a grenade immediately in Singleplayer or Multiplayer (`ThrowTntPayload`).
- **`/tntgrenade` Commands**: Live `/tntgrenade show`, `/tntgrenade set <option> <value>`, `/tntgrenade reload`, and `/tntgrenade reset`.
- **Expanded Test Suite**: 10 JUnit 5 unit tests, 11 headless Minecraft 26.3 Server GameTests, and automated Client GameTests capturing both `R`-throw and Settings UI screenshots.

## [0.1.0] - 2026-11-29

### Added
- Initial **Minecraft Java 26.3 + Fabric** mod scaffold (JDK 25, unobfuscated Fabric Loom, split `main`/`client` source sets).
- Throwable vanilla **TNT** grenade via open-air right-click and sneak + right-click (60-tick fuse, 1.25 blocks/tick snowball-like arc, 10-tick cooldown, Survival consumption, Creative infinite throws, vanilla placement & chest interaction preserved).
- Automated JUnit 5, headless Minecraft 26.3 Server GameTest, and Client GameTest screenshot pipeline.
