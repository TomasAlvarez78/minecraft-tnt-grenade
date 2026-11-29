# TNT Grenade (Minecraft 26.3 + Fabric)

A lightweight, KISS Fabric mod for **Minecraft Java Edition 26.3** that lets you throw vanilla **TNT** like a grenade — with live, zero-restart in-game settings.

## Features
- **3 Ways to Throw Vanilla TNT** (each independently toggleable):
  1. **Right-click in open air** / when TNT is not placeable
  2. **Sneak + Right-click** on any block
  3. **Press `R`** (configurable keybind) while holding TNT in main hand or offhand
- **Live In-Game Configuration (No Restart Required):**
  - Press **`K`** in-game to open **TNT Grenade Settings** (validated `[min..max]` text input boxes + ON/OFF toggles)
  - Optional **Mod Menu** integration (**Mods → TNT Grenade → Configure** when Mod Menu is installed)
  - **`/tntgrenade`** commands (`show`, `set <option> <value>`, `reload`, `reset`)
  - Persisted automatically to `config/tnt_grenade.json`
- **Zero Extra Required Mods:** Only **Fabric API** is required at runtime.

## Prerequisites
- **JDK 25** (managed via SDKMAN — see `.sdkmanrc`)
- **Gradle Wrapper** (`./gradlew` included, Gradle 9.8.2)

## Common Commands
```zsh
# Build mod jar, run JUnit 5 unit tests, and run headless Server GameTests
./gradlew build

# Run fast JUnit 5 unit tests only
./gradlew test

# Run headless Minecraft 26.3 Server GameTests
./gradlew runGameTest

# Run automated Client GameTests (with live throw & UI screenshots)
./gradlew runClientGameTest

# Launch a dev Minecraft 26.3 client
./gradlew runClient

# Copy built jar into Prism Launcher's Fabric 26.3 instance
./gradlew deployToPrism
```

## Documentation
- [docs/PLAN.md](docs/PLAN.md) — Overall research & project roadmap
- [docs/DESIGN.md](docs/DESIGN.md) — Gameplay & live configuration specification
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — Code layout & Minecraft 26.3 conventions
- [docs/TESTING.md](docs/TESTING.md) — Multi-layer automated & manual testing guide
- [docs/GIT_CONVENTIONS.md](docs/GIT_CONVENTIONS.md) — Conventional Commits standard
